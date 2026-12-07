package elite.intel.hud.link

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RediscoveryTest {

    @Test
    fun thePhoneLooksOnlyWhenThePcMayHaveMoved() {
        // Silence, a port with nothing on it, another network, another PC at the old address: it may have moved.
        listOf(LostReason.BLOCKED, LostReason.NOT_LISTENING, LostReason.DIFFERENT_NETWORK, LostReason.PC_CHANGED,
            LostReason.UNKNOWN).forEach { assertTrue(it.name, Rediscovery.worthLooking(it)) }
        // The phone's own problem, or the PC answered and said no: looking finds nothing new.
        listOf(LostReason.NO_WIFI, LostReason.LOCAL_NETWORK_PERMISSION, LostReason.FORGOTTEN, LostReason.TURNED_OFF,
            LostReason.UPDATE_APP, LostReason.UPDATE_PC, LostReason.PAIRING_EXPIRED)
            .forEach { assertFalse(it.name, Rediscovery.worthLooking(it)) }
    }

    @Test
    fun lookingIsSpacedOut() {
        assertTrue(Rediscovery.due(1_000, null))
        assertFalse(Rediscovery.due(1_000 + Rediscovery.LOOK_EVERY_MS - 1, 1_000))
        assertTrue(Rediscovery.due(1_000 + Rediscovery.LOOK_EVERY_MS, 1_000))
    }

    @Test
    fun whereThePcIsNowComesFirstAndTheOldAddressesStay() {
        assertEquals(listOf("10.1.1.7", "10.1.1.2", "10.1.1.3"),
            Rediscovery.merge(listOf("10.1.1.7"), listOf("10.1.1.2", "10.1.1.3")))
        assertEquals(listOf("10.1.1.3", "10.1.1.2"), Rediscovery.merge(listOf("10.1.1.3"), listOf("10.1.1.2", "10.1.1.3")))
        assertEquals(Rediscovery.KEPT_ADDRESSES,
            Rediscovery.merge((1..4).map { "10.0.0.$it" }, (5..9).map { "10.0.0.$it" }).size)
    }

    @Test
    fun aDroppedLinkHoldsTheCockpitOnlyBriefly() {
        assertTrue(Reconnect.holdsCockpit(5_000, 0, LostReason.NOT_LISTENING))
        assertFalse(Reconnect.holdsCockpit(Reconnect.HOLD_MS, 0, LostReason.LINK_LOST))
        // A reason the commander must act on shows at once.
        assertFalse(Reconnect.holdsCockpit(1_000, 0, LostReason.FORGOTTEN))
    }
}
