package elite.intel.hud.link

import elite.intel.hud.hud.HudSnapshot
import elite.intel.hud.protocol.BadMessage
import elite.intel.hud.protocol.HudMessages
import elite.intel.hud.protocol.PairingOffer
import elite.intel.hud.protocol.ServerMessage
import elite.intel.hud.store.StoredPairing
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import javax.net.ssl.SSLContext

/** Who to connect to: a PC this phone is paired with, or one whose QR code was just scanned. */
sealed interface LinkTarget {
    val addresses: List<String>
    val port: Int
    val fingerprint: String
    val pcName: String

    data class Saved(val pairing: StoredPairing) : LinkTarget {
        override val addresses get() = pairing.addresses
        override val port get() = pairing.port
        override val fingerprint get() = pairing.fingerprint
        override val pcName get() = pairing.pcName
    }

    data class Pairing(val offer: PairingOffer) : LinkTarget {
        override val addresses get() = offer.addresses
        override val port get() = offer.port
        override val fingerprint get() = offer.fingerprint
        override val pcName get() = offer.pcName
    }
}

sealed interface LinkState {
    data object Idle : LinkState

    data class Connecting(val pc: String, val pairing: Boolean) : LinkState

    data class Connected(val hud: HudSnapshot) : LinkState

    /**
     * @param retrying the phone keeps trying by itself; otherwise the commander has to act first
     */
    data class Lost(val reason: LostReason, val pc: String, val retrying: Boolean) : LinkState
}

/**
 * The phone's link to the PC: connects, says hello (or pairs), keeps the [HudSnapshot] current, and when the link
 * drops, works out why and tries again while trying can help.
 *
 * One session at a time, on one coroutine, so [state] is only ever written from there.
 */
class HudLink(
    private val scope: CoroutineScope,
    private val baseClient: OkHttpClient,
    private val clientVersion: String,
    private val deviceName: String,
    private val networkFacts: () -> NetworkFacts,
    private val onPaired: (StoredPairing) -> Unit,
) {

    private val mutableState = MutableStateFlow<LinkState>(LinkState.Idle)
    val state: StateFlow<LinkState> = mutableState.asStateFlow()

    private var job: Job? = null
    private var target: LinkTarget? = null

    /** What the last session knew, so a reconnect starts from it rather than from a blank screen. */
    private var lastHud: HudSnapshot? = null

    fun connect(to: LinkTarget) {
        job?.cancel()
        target = to
        job = scope.launch { run(to) }
    }

    /** Tries again at once, without waiting out the pause between attempts. */
    fun retryNow() {
        target?.let(::connect)
    }

    fun stop() {
        job?.cancel()
        job = null
        mutableState.value = LinkState.Idle
    }

    private suspend fun run(first: LinkTarget) {
        var current = first
        var failures = 0
        while (currentCoroutineContext().isActive) {
            mutableState.value = LinkState.Connecting(current.pcName, current is LinkTarget.Pairing)
            val end = session(current) { paired ->
                // From now on this PC is a saved one: a retry says hello rather than pairing again.
                current = LinkTarget.Saved(paired)
                target = current
            }
            mutableState.value = LinkState.Lost(end.reason, current.pcName, end.reason.retry)
            if (!end.reason.retry) return
            failures = if (end.wasConnected) 1 else failures + 1
            delay(backoffMs(failures))
        }
    }

    private class SessionEnd(val reason: LostReason, val wasConnected: Boolean)

    /** Tries the PC's addresses in order, and talks to the first that answers until the link ends. */
    private suspend fun session(target: LinkTarget, paired: (StoredPairing) -> Unit): SessionEnd {
        val pin = PinnedCertificate(target.fingerprint)
        val tls = SSLContext.getInstance("TLS").apply { init(null, arrayOf(pin), null) }
        val client = baseClient.newBuilder()
            .sslSocketFactory(tls.socketFactory, pin)
            .hostnameVerifier(pin.hostnameVerifier())
            .build()
        val failures = mutableListOf<AttemptFailure>()
        for (address in target.addresses) {
            val events = Channel<SocketEvent>(Channel.UNLIMITED)
            val request = Request.Builder().url("wss://$address:${target.port}/").build()
            val socket = client.newWebSocket(request, Forwarder(events))
            try {
                when (val first = withTimeoutOrNull(OPEN_TIMEOUT_MS) { events.receive() }) {
                    is SocketEvent.Opened -> return converse(target, socket, events, paired)
                    is SocketEvent.Failure ->
                        failures += SignalDiagnosis.classify(first.error, first.gotHttpResponse)

                    null -> failures += AttemptFailure.TIMEOUT
                    else -> failures += AttemptFailure.OTHER
                }
            } finally {
                if (!socket.close(GOING_AWAY, null)) socket.cancel()
            }
        }
        return SessionEnd(SignalDiagnosis.diagnose(networkFacts(), failures, target.addresses), wasConnected = false)
    }

    private suspend fun converse(
        target: LinkTarget,
        socket: WebSocket,
        events: Channel<SocketEvent>,
        paired: (StoredPairing) -> Unit,
    ): SessionEnd {
        socket.send(
            when (target) {
                is LinkTarget.Saved -> HudMessages.hello(target.pairing.token, clientVersion)
                is LinkTarget.Pairing -> HudMessages.pair(target.offer.code, deviceName, clientVersion)
            }
        )
        var hud = lastHud?.takeIf { it.pc == target.pcName } ?: HudSnapshot(pc = target.pcName)
        var welcomed = false
        while (true) {
            // The PC pings every 5 seconds, so 15 seconds of silence means the link is gone even if the socket
            // has not noticed yet.
            val event = withTimeoutOrNull(SILENCE_LIMIT_MS) { events.receive() }
                ?: return SessionEnd(LostReason.LINK_LOST, welcomed)
            when (event) {
                is SocketEvent.Message -> {
                    val message = try {
                        HudMessages.parse(event.text)
                    } catch (e: BadMessage) {
                        // One message this app cannot read is no reason to drop a working link.
                        continue
                    }
                    when (message) {
                        is ServerMessage.Paired -> paired(saved(target, message.token).also(onPaired))
                        is ServerMessage.Ping -> socket.send(HudMessages.pong(message.t))
                        is ServerMessage.Welcome -> welcomed = true
                        else -> Unit
                    }
                    hud = hud.apply(message)
                    lastHud = hud
                    if (welcomed) mutableState.value = LinkState.Connected(hud)
                }

                is SocketEvent.Closing -> {
                    socket.close(event.code, null)
                    return SessionEnd(SignalDiagnosis.closeReason(event.code, event.reason), welcomed)
                }

                is SocketEvent.Closed -> return SessionEnd(SignalDiagnosis.closeReason(event.code, event.reason), welcomed)
                is SocketEvent.Failure -> return SessionEnd(LostReason.LINK_LOST, welcomed)
                is SocketEvent.Opened -> Unit
            }
        }
    }

    private fun saved(target: LinkTarget, token: String) =
        StoredPairing(target.addresses, target.port, target.fingerprint, target.pcName, token)

    private sealed interface SocketEvent {
        data object Opened : SocketEvent
        data class Message(val text: String) : SocketEvent
        data class Closing(val code: Int, val reason: String) : SocketEvent
        data class Closed(val code: Int, val reason: String) : SocketEvent
        data class Failure(val error: Throwable, val gotHttpResponse: Boolean) : SocketEvent
    }

    /** OkHttp calls back on its own threads; the session reads the events in order from one channel. */
    private class Forwarder(private val events: Channel<SocketEvent>) : WebSocketListener() {
        override fun onOpen(webSocket: WebSocket, response: Response) {
            events.trySend(SocketEvent.Opened)
        }

        override fun onMessage(webSocket: WebSocket, text: String) {
            events.trySend(SocketEvent.Message(text))
        }

        override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
            events.trySend(SocketEvent.Closing(code, reason))
        }

        override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
            events.trySend(SocketEvent.Closed(code, reason))
        }

        override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
            events.trySend(SocketEvent.Failure(t, response != null))
        }
    }

    private companion object {
        /** Connect, TLS and the WebSocket upgrade, per address. */
        const val OPEN_TIMEOUT_MS = 6_000L
        const val SILENCE_LIMIT_MS = 15_000L
        const val GOING_AWAY = 1001

        /** 1, 2, 4, 8 seconds, then every 10: soon enough to notice the PC coming back, gentle on the battery. */
        fun backoffMs(failures: Int): Long = minOf(10_000L, 1_000L shl (failures - 1).coerceIn(0, 4))
    }
}
