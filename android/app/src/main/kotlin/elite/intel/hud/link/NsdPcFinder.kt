package elite.intel.hud.link

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.os.Build
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import java.net.Inet4Address
import java.net.Inet6Address
import java.net.InetAddress
import kotlin.coroutines.resume

/**
 * Finds the PC with Android's own DNS-SD (`NsdManager`): Elite Intel advertises `_eliteintel-hud._tcp` with its
 * certificate fingerprint in the TXT record `f`. Only a service with this phone's pinned fingerprint is taken, and the
 * connection still checks the certificate itself, so a stranger advertising the same name gets nowhere.
 */
class NsdPcFinder(context: Context) : PcFinder {

    private val nsd = context.getSystemService(NsdManager::class.java)

    override suspend fun find(fingerprint: String, timeoutMs: Long): PcFinder.Found? = try {
        withTimeoutOrNull(timeoutMs) {
            services()
                // One resolve at a time: before Android 14 a second one in flight fails at once.
                .mapNotNull { resolve(it) }
                .mapNotNull { matching(it, fingerprint) }
                .firstOrNull()
        }
    } catch (e: RuntimeException) {
        // Deliberate: discovery is a second chance, never a reason to stop trying the known addresses.
        null
    }

    private fun services() = callbackFlow {
        val listener = object : NsdManager.DiscoveryListener {
            override fun onServiceFound(info: NsdServiceInfo) {
                trySend(info)
            }

            override fun onStartDiscoveryFailed(type: String, code: Int) {
                close()
            }

            override fun onDiscoveryStarted(type: String) = Unit
            override fun onDiscoveryStopped(type: String) = Unit
            override fun onServiceLost(info: NsdServiceInfo) = Unit
            override fun onStopDiscoveryFailed(type: String, code: Int) = Unit
        }
        nsd.discoverServices(SERVICE_TYPE, NsdManager.PROTOCOL_DNS_SD, listener)
        awaitClose {
            try {
                nsd.stopServiceDiscovery(listener)
            } catch (e: IllegalArgumentException) {
                // Discovery never started, or already stopped: nothing to stop.
            }
        }
    }

    @Suppress("DEPRECATION")
    private suspend fun resolve(info: NsdServiceInfo): NsdServiceInfo? = suspendCancellableCoroutine { done ->
        nsd.resolveService(info, object : NsdManager.ResolveListener {
            override fun onServiceResolved(resolved: NsdServiceInfo) {
                if (done.isActive) done.resume(resolved)
            }

            override fun onResolveFailed(failed: NsdServiceInfo, code: Int) {
                if (done.isActive) done.resume(null)
            }
        })
    }

    private fun matching(info: NsdServiceInfo, fingerprint: String): PcFinder.Found? {
        val advertised = info.attributes["f"]?.toString(Charsets.UTF_8) ?: return null
        if (!advertised.equals(fingerprint, ignoreCase = true)) return null
        val addresses = hosts(info).mapNotNull(::urlHost)
        return if (addresses.isEmpty()) null else PcFinder.Found(addresses, info.port)
    }

    @Suppress("DEPRECATION")
    private fun hosts(info: NsdServiceInfo): List<InetAddress> =
        if (Build.VERSION.SDK_INT >= 34) info.hostAddresses else listOfNotNull(info.host)

    private companion object {
        const val SERVICE_TYPE = "_eliteintel-hud._tcp"

        /** IPv4 as is, global IPv6 in brackets; link-local IPv6 needs a zone a URL cannot carry. */
        fun urlHost(address: InetAddress): String? = when (address) {
            is Inet4Address -> address.hostAddress
            is Inet6Address -> if (address.isLinkLocalAddress) null else "[${address.hostAddress}]"
            else -> null
        }
    }
}
