package elite.intel.hud.store

import android.content.Context
import elite.intel.hud.hud.HudPalette
import elite.intel.hud.hud.PaletteRole

/**
 * How the paired PC last looked: its language and its colours. Kept so the next start - the boot sequence, the
 * connecting and signal-lost screens - already speaks and looks like the commander's Elite Intel, before the PC
 * answers or when it never does.
 */
data class PcLook(val language: String?, val palette: HudPalette)

class PcLookStore(context: Context) {

    private val prefs = context.getSharedPreferences("pc_look", Context.MODE_PRIVATE)

    fun load(): PcLook = PcLook(
        language = prefs.getString(LANGUAGE, null),
        palette = HudPalette(PaletteRole.entries.associateWith { role ->
            if (prefs.contains(role.wire)) prefs.getInt(role.wire, role.default) else role.default
        }),
    )

    fun save(look: PcLook) {
        val edit = prefs.edit()
        if (look.language == null) edit.remove(LANGUAGE) else edit.putString(LANGUAGE, look.language)
        PaletteRole.entries.forEach { role -> edit.putInt(role.wire, look.palette[role]) }
        edit.apply()
    }

    /** A new pairing may be another PC, in another language: until it answers, the phone's own is the better guess. */
    fun clear() {
        prefs.edit().clear().apply()
    }

    private companion object {
        const val LANGUAGE = "language"
    }
}
