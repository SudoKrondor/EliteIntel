package elite.intel.hud.protocol

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.put

/**
 * The phone HUD protocol, as this app reads and writes it. The specification is
 * `docs/integration/MobileHudProtocol.md`; its example messages are the files this app's tests and the desktop's tests
 * both read, so the two ends cannot drift apart.
 */
const val PROTOCOL_VERSION = 1

/** What this program calls itself to the PC. */
const val CLIENT_NAME = "elite-intel-android"

enum class RowState {
    NORMAL, GOOD, WARN, CRITICAL, BLUE, WHITE;

    companion object {
        /** A state this app does not know is drawn as [NORMAL], as the protocol asks. */
        fun of(wire: String?): RowState = entries.firstOrNull { it.name.equals(wire, ignoreCase = true) } ?: NORMAL
    }
}

sealed interface HudRow {
    val label: String
    val state: RowState

    data class Value(override val label: String, val value: String, override val state: RowState) : HudRow

    data class Progress(override val label: String, val current: Int, val max: Int, override val state: RowState) :
        HudRow {
        val fraction: Float get() = if (max <= 0) 0f else (current.toFloat() / max).coerceIn(0f, 1f)
    }

    data class Track(
        override val label: String,
        val value: String,
        val stops: List<RowState>,
        override val state: RowState,
    ) : HudRow
}

/** The rows the overlay shows now of a card it pages: [size] rows from row [first]. */
data class HudPageWindow(val first: Int, val size: Int)

data class HudCard(
    val id: String,
    val title: String,
    val subtitle: String,
    val rows: List<HudRow>,
    val page: HudPageWindow?,
)

enum class Speaker { AI, USER }

data class HudLine(val id: Long, val speaker: Speaker, val name: String, val text: String)

/**
 * VEGA's ears, as the PC tells them: the commander's voice mode is the PC's setting, and the phone shows the button
 * that fits it.
 *
 * @param pushToTalk the button holds the microphone open; otherwise it is Sleep/Wake
 * @param asleep the Sleep/Wake gate is closed; means nothing under push-to-talk
 */
data class VoiceState(val pushToTalk: Boolean, val asleep: Boolean)

sealed interface ServerMessage {
    data class Welcome(val serverVersion: String, val language: String, val pc: String) : ServerMessage
    data class Paired(val token: String) : ServerMessage

    /** Colours by role name, as ARGB. Only the roles the message carried. */
    data class Palette(val colors: Map<String, Int>) : ServerMessage
    data class GameState(val inGame: Boolean) : ServerMessage
    data class Cards(val live: String?, val cards: List<HudCard>) : ServerMessage
    data class Line(val line: HudLine) : ServerMessage
    data class Ping(val t: Long) : ServerMessage

    /** Which button VEGA's ears give the phone, and how it looks. */
    data class Voice(val state: VoiceState) : ServerMessage

    /** A message this app does not know, from a newer PC. Ignored, as the protocol asks. */
    data class Unknown(val type: String) : ServerMessage
}

/** Text that is not a message this app can read. */
class BadMessage(why: String) : Exception(why)

object HudMessages {

    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    fun parse(text: String): ServerMessage {
        val message = try {
            json.parseToJsonElement(text) as? JsonObject
        } catch (e: IllegalArgumentException) {
            null
        } ?: throw BadMessage("not a JSON object")
        val type = (message["type"] as? JsonPrimitive)?.contentOrNull ?: throw BadMessage("no type")
        return try {
            when (type) {
                "hud.welcome" -> json.decodeFromJsonElement<WelcomeDto>(message)
                    .let { ServerMessage.Welcome(it.serverVersion, it.language, it.pc) }

                "hud.paired" -> ServerMessage.Paired(json.decodeFromJsonElement<PairedDto>(message).token)
                "hud.palette" -> ServerMessage.Palette(
                    json.decodeFromJsonElement<PaletteDto>(message).colors
                        .mapNotNull { (role, hex) -> argb(hex)?.let { role to it } }.toMap()
                )

                "hud.state" -> ServerMessage.GameState(json.decodeFromJsonElement<StateDto>(message).inGame)
                "hud.cards" -> json.decodeFromJsonElement<CardsDto>(message)
                    .let { dto -> ServerMessage.Cards(dto.live, dto.cards.map(::card)) }

                "hud.line" -> line(json.decodeFromJsonElement<LineDto>(message))
                "hud.ping" -> ServerMessage.Ping(json.decodeFromJsonElement<PingDto>(message).t)
                "hud.voice" -> voice(json.decodeFromJsonElement<VoiceDto>(message))
                else -> ServerMessage.Unknown(type)
            }
        } catch (e: IllegalArgumentException) {
            // kotlinx.serialization reports a missing or mistyped field this way.
            throw BadMessage("$type: ${e.message}")
        }
    }

    fun pair(code: String, device: String, clientVersion: String, diagnostics: PhoneDiagnostics? = null): String =
        buildJsonObject {
            put("version", PROTOCOL_VERSION)
            put("type", "hud.pair")
            put("code", code)
            put("device", device)
            put("client", CLIENT_NAME)
            put("clientVersion", clientVersion)
            if (diagnostics != null) put("diagnostics", diagnostics.toJson())
        }.toString()

    fun hello(token: String, clientVersion: String, diagnostics: PhoneDiagnostics? = null): String = buildJsonObject {
        put("version", PROTOCOL_VERSION)
        put("type", "hud.hello")
        put("token", token)
        put("client", CLIENT_NAME)
        put("clientVersion", clientVersion)
        if (diagnostics != null) put("diagnostics", diagnostics.toJson())
    }.toString()

    fun pong(t: Long): String = buildJsonObject {
        put("version", PROTOCOL_VERSION)
        put("type", "hud.pong")
        put("t", t)
    }.toString()

    /** Asks the PC to put VEGA to sleep ([asleep]) or wake her. */
    fun sleep(asleep: Boolean): String = buildJsonObject {
        put("version", PROTOCOL_VERSION)
        put("type", "hud.sleep")
        put("asleep", asleep)
    }.toString()

    /** The push-to-talk button is down ([held]), said again every second while it stays down, or up. */
    fun ptt(held: Boolean): String = buildJsonObject {
        put("version", PROTOCOL_VERSION)
        put("type", "hud.ptt")
        put("held", held)
    }.toString()

    private fun card(dto: CardDto) = HudCard(
        id = dto.id,
        title = dto.title,
        subtitle = dto.subtitle,
        // A row of a kind this app does not know is skipped, as the protocol asks.
        rows = dto.rows.mapNotNull(::row),
        page = dto.page?.let { HudPageWindow(it.first, it.size) },
    )

    private fun row(dto: RowDto): HudRow? {
        val state = RowState.of(dto.state)
        return when (dto.kind) {
            "value" -> HudRow.Value(dto.label, dto.value, state)
            "progress" -> HudRow.Progress(dto.label, dto.current, dto.max, state)
            "track" -> HudRow.Track(dto.label, dto.value, dto.track.map(RowState::of), state)
            else -> null
        }
    }

    private fun line(dto: LineDto): ServerMessage {
        val speaker = when (dto.speaker) {
            "ai" -> Speaker.AI
            "user" -> Speaker.USER
            else -> return ServerMessage.Unknown("hud.line")
        }
        return ServerMessage.Line(HudLine(dto.id, speaker, dto.name, dto.text))
    }

    /** A mode this app does not know shows no button at all, rather than one that would do the wrong thing. */
    private fun voice(dto: VoiceDto): ServerMessage = when (dto.mode) {
        "ptt" -> ServerMessage.Voice(VoiceState(pushToTalk = true, asleep = dto.asleep))
        "handsFree" -> ServerMessage.Voice(VoiceState(pushToTalk = false, asleep = dto.asleep))
        else -> ServerMessage.Unknown("hud.voice")
    }

    /** `RRGGBB` to opaque ARGB, or null for anything else. */
    internal fun argb(hex: String): Int? {
        if (hex.length != 6) return null
        val rgb = hex.toIntOrNull(16) ?: return null
        return (0xFF000000 or rgb.toLong()).toInt()
    }

    @Serializable
    private data class WelcomeDto(val serverVersion: String = "", val language: String = "EN", val pc: String = "")

    @Serializable
    private data class PairedDto(val token: String)

    @Serializable
    private data class PaletteDto(val colors: Map<String, String> = emptyMap())

    @Serializable
    private data class StateDto(val inGame: Boolean)

    @Serializable
    private data class CardsDto(val live: String? = null, val cards: List<CardDto> = emptyList())

    @Serializable
    private data class CardDto(
        val id: String,
        val title: String = "",
        val subtitle: String = "",
        val rows: List<RowDto> = emptyList(),
        val page: PageDto? = null,
    )

    @Serializable
    private data class RowDto(
        val kind: String = "",
        val label: String = "",
        val value: String = "",
        val current: Int = 0,
        val max: Int = 0,
        val state: String = "normal",
        val track: List<String> = emptyList(),
    )

    @Serializable
    private data class PageDto(val first: Int = 0, val size: Int = 0)

    @Serializable
    private data class LineDto(val id: Long, val speaker: String, val name: String = "", val text: String = "")

    @Serializable
    private data class PingDto(val t: Long = 0)

    @Serializable
    private data class VoiceDto(val mode: String, val asleep: Boolean = false)
}
