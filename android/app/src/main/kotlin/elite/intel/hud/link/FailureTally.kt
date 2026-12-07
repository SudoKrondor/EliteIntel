package elite.intel.hud.link

/**
 * The attempts that failed since the phone last got through, by reason, and since when: told to the PC the next time
 * it does (see `PhoneDiagnostics`), then forgotten. Kept on the link's coroutine only.
 */
class FailureTally {

    private val counts = linkedMapOf<LostReason, Int>()
    private var since: Long? = null

    fun record(reason: LostReason, now: Long) {
        counts[reason] = (counts[reason] ?: 0) + 1
        if (since == null) since = now
    }

    /** The PC has the counts: start again. */
    fun clear() {
        counts.clear()
        since = null
    }

    fun counts(): Map<String, Int> = counts.mapKeys { it.key.name }

    fun seconds(now: Long): Long = since?.let { (now - it).coerceAtLeast(0) / 1_000 } ?: 0
}
