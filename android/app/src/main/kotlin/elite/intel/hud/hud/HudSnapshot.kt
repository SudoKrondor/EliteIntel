package elite.intel.hud.hud

import elite.intel.hud.protocol.HudCard
import elite.intel.hud.protocol.HudLine
import elite.intel.hud.protocol.RowState
import elite.intel.hud.protocol.ServerMessage
import elite.intel.hud.protocol.VoiceState

/**
 * The overlay's colour roles and the colours they ship with (the desktop's `HudOverlayColor`), used until the PC
 * sends its own.
 */
enum class PaletteRole(val wire: String, val default: Int) {
    PRIMARY("primary", 0xFFFF7100.toInt()),
    SUCCESS("success", 0xFF4FC56B.toInt()),
    WARNING("warning", 0xFFFFB000.toInt()),
    DANGER("danger", 0xFFD94F4F.toInt()),
    DISABLED("disabled", 0xFF6E4A28.toInt()),
    USER("user", 0xFF4FC56B.toInt()),
    AI("ai", 0xFF72A2B4.toInt()),
}

data class HudPalette(val colors: Map<PaletteRole, Int> = PaletteRole.entries.associateWith { it.default }) {

    operator fun get(role: PaletteRole): Int = colors[role] ?: role.default

    /** The roles a palette message carried replace theirs; a missing role keeps its last colour. */
    fun merge(wire: Map<String, Int>): HudPalette =
        HudPalette(PaletteRole.entries.associateWith { role -> wire[role.wire] ?: get(role) })

    fun of(state: RowState): Int = when (state) {
        RowState.NORMAL -> get(PaletteRole.PRIMARY)
        RowState.GOOD -> get(PaletteRole.SUCCESS)
        RowState.WARN -> get(PaletteRole.WARNING)
        RowState.CRITICAL -> get(PaletteRole.DANGER)
        // Fixed colours outside the palette, as on the overlay.
        RowState.BLUE -> 0xFF3D8BFF.toInt()
        RowState.WHITE -> 0xFFFFFFFF.toInt()
    }
}

/**
 * Everything the PC has told this phone, as one value: what the screens draw.
 *
 * @param inGame null until the PC has said, so the phone shows neither the cards nor standby before it knows
 * @param voice null until the PC has said, and from a PC too old to say: then there is no button
 */
data class HudSnapshot(
    val pc: String = "",
    val language: String = "EN",
    val serverVersion: String = "",
    val palette: HudPalette = HudPalette(),
    val inGame: Boolean? = null,
    val cards: List<HudCard> = emptyList(),
    val live: String? = null,
    val lines: List<HudLine> = emptyList(),
    val voice: VoiceState? = null,
) {

    fun apply(message: ServerMessage): HudSnapshot = when (message) {
        is ServerMessage.Welcome -> copy(pc = message.pc.ifEmpty { pc }, language = message.language,
            serverVersion = message.serverVersion)

        is ServerMessage.Palette -> copy(palette = palette.merge(message.colors))
        is ServerMessage.GameState -> copy(inGame = message.inGame)
        is ServerMessage.Cards -> copy(cards = message.cards, live = message.live)
        is ServerMessage.Line -> copy(lines = withLine(message.line))
        is ServerMessage.Voice -> copy(voice = message.state)
        is ServerMessage.Paired, is ServerMessage.Ping, is ServerMessage.Unknown -> this
    }

    /**
     * WHY id and text: the PC replays its last lines to a phone that reconnects, and those must not show twice. The
     * id alone is not enough, because it starts again from 1 when Elite Intel restarts.
     */
    private fun withLine(line: HudLine): List<HudLine> {
        if (lines.any { it.id == line.id && it.text == line.text }) return lines
        return (lines + line).takeLast(KEPT_LINES)
    }

    companion object {
        const val KEPT_LINES = 6
    }
}
