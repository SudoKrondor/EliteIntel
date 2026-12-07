package elite.intel.hud.store

import android.content.Context

/**
 * The PC this phone is paired with: what the QR code said, and the token the PC gave.
 *
 * The token is a secret between this phone and that PC. It stays in the app's private storage and is left out of
 * backups (res/xml/data_extraction_rules.xml): restored onto another phone, it would make two phones one in the
 * PC's list of paired devices.
 */
data class StoredPairing(
    val addresses: List<String>,
    val port: Int,
    val fingerprint: String,
    val pcName: String,
    val token: String,
)

class PairingStore(context: Context) {

    private val prefs = context.getSharedPreferences("pairing", Context.MODE_PRIVATE)

    fun load(): StoredPairing? {
        val token = prefs.getString(TOKEN, null) ?: return null
        val addresses = prefs.getString(ADDRESSES, null)?.split(',')?.filter(String::isNotEmpty).orEmpty()
        val fingerprint = prefs.getString(FINGERPRINT, null) ?: return null
        if (addresses.isEmpty()) return null
        return StoredPairing(addresses, prefs.getInt(PORT, 0), fingerprint, prefs.getString(PC, "").orEmpty(), token)
    }

    fun save(pairing: StoredPairing) {
        prefs.edit()
            .putString(ADDRESSES, pairing.addresses.joinToString(","))
            .putInt(PORT, pairing.port)
            .putString(FINGERPRINT, pairing.fingerprint)
            .putString(PC, pairing.pcName)
            .putString(TOKEN, pairing.token)
            .apply()
    }

    fun clear() {
        prefs.edit().clear().apply()
    }

    private companion object {
        const val ADDRESSES = "addresses"
        const val PORT = "port"
        const val FINGERPRINT = "fingerprint"
        const val PC = "pc"
        const val TOKEN = "token"
    }
}
