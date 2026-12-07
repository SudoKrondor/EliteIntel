package elite.intel.hud.link

/**
 * Looks for the paired PC on the network by its certificate fingerprint, for when its address changed: a new DHCP
 * lease, a new router.
 */
fun interface PcFinder {
    /**
     * @return where the PC with [fingerprint] answers now, or null if it did not show up within [timeoutMs]
     */
    suspend fun find(fingerprint: String, timeoutMs: Long): Found?

    /** @param addresses as a URL takes them: IPv6 in brackets */
    data class Found(val addresses: List<String>, val port: Int)
}

/** When to look for the PC again, and what to do with what was found. */
object Rediscovery {
    /** Looking costs a few seconds of multicast, so not on every retry. */
    const val LOOK_EVERY_MS = 30_000L
    const val LOOK_FOR_MS = 4_000L

    /** Addresses kept, newest first, so a PC that moved back and forth is still found at once. */
    const val KEPT_ADDRESSES = 6

    /**
     * Worth looking when the PC did not answer where it used to, or something else answers there now. Not when the
     * phone itself cannot reach the network, or the PC answered and refused.
     */
    fun worthLooking(reason: LostReason): Boolean = reason in setOf(
        LostReason.NOT_LISTENING, LostReason.BLOCKED, LostReason.DIFFERENT_NETWORK, LostReason.UNKNOWN,
        // Another PC with Elite Intel took the old address: two PCs in one house can swap leases.
        LostReason.PC_CHANGED,
    )

    fun due(nowMs: Long, lastLookMs: Long?): Boolean = lastLookMs == null || nowMs - lastLookMs >= LOOK_EVERY_MS

    /** What was found first, then what was known, without repeats. */
    fun merge(found: List<String>, known: List<String>): List<String> =
        (found + known).distinct().take(KEPT_ADDRESSES)
}

/** How long a dropped link keeps the cockpit on screen before the signal-lost screen says why. */
object Reconnect {
    /** Long enough for Elite Intel restarting or Wi-Fi roaming between access points; short enough not to mislead. */
    const val HOLD_MS = 8_000L

    /**
     * @param droppedAt when a link that was up went quiet or failed
     * @param reason why the latest attempt failed: one the commander has to act on shows at once
     */
    fun holdsCockpit(nowMs: Long, droppedAt: Long, reason: LostReason): Boolean =
        reason.retry && nowMs - droppedAt < HOLD_MS
}
