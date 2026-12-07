package elite.intel.hud.protocol

import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject

/**
 * What a phone tells its PC about itself and about its way there, in `hud.hello` and `hud.pair`, for the PC's support
 * bundle. The PC keeps it and never acts on it. Nothing in it names the commander or the phone's owner: the phone's
 * own name travels apart, in `hud.pair`, and stays out of the bundle.
 *
 * WHY: a phone that cannot connect cannot report anything, so a commander's "the phone app does not work" arrives with
 * nothing to go on. The phone counts what went wrong and tells the PC the next time it gets through.
 *
 * @param model        maker and model, as Android names them
 * @param android      the Android release, e.g. `17`
 * @param sdk          its API level
 * @param tier         the effects tier this run draws with
 * @param shader       the shader pass built (false when it failed on this phone and the bloom carries on without it)
 * @param screen       pixels and density, e.g. `1080x2340 420dpi`
 * @param network      the kinds of network the phone is on now: `wifi`, `ethernet`, `cellular`, `vpn`
 * @param localNetwork Android 17's local network permission is held (always true before Android 17)
 * @param address      the PC address this connection reached
 * @param addressIndex its place in the phone's list, from 0: a high number means the first ones are dead
 * @param foundBy      where that list came from: `code` (just scanned), `saved` or `rediscovered` (over mDNS)
 * @param failures     since the last good connection, how many attempts ended for each reason (`LostReason` names)
 * @param failingForS  for how many seconds they went on; 0 with no failures
 */
data class PhoneDiagnostics(
    val model: String,
    val android: String,
    val sdk: Int,
    val tier: String,
    val shader: Boolean,
    val screen: String,
    val network: List<String>,
    val localNetwork: Boolean,
    val address: String,
    val addressIndex: Int,
    val foundBy: String,
    val failures: Map<String, Int>,
    val failingForS: Long,
) {

    fun toJson(): JsonObject = buildJsonObject {
        put("model", model)
        put("android", android)
        put("sdk", sdk)
        put("tier", tier)
        put("shader", shader)
        put("screen", screen)
        putJsonArray("network") { network.forEach { add(kotlinx.serialization.json.JsonPrimitive(it)) } }
        put("localNetwork", localNetwork)
        put("address", address)
        put("addressIndex", addressIndex)
        put("foundBy", foundBy)
        putJsonObject("failures") { failures.forEach { (reason, count) -> put(reason, count) } }
        put("failingForS", failingForS)
    }
}
