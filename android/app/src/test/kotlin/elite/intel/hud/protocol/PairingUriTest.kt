package elite.intel.hud.protocol

import org.junit.Assert.assertEquals
import org.junit.Test

class PairingUriTest {

    private val fingerprint = (1..32).joinToString(":") { "%02X".format(it) }

    @Test
    fun aCodeFromThePcGivesEverythingNeededToFindAndTrustIt() {
        val result = PairingUri.parse(
            "eliteintel-hud://pair?v=1&a=10.1.1.2,10.1.1.3,[2001:db8:0:0:0:0:0:20]&p=7498&c=K7Q2-9XFM" +
                "&f=${fingerprint.lowercase()}&n=Battle+station"
        )

        assertEquals(
            OfferResult.Ok(
                PairingOffer(listOf("10.1.1.2", "10.1.1.3", "[2001:db8:0:0:0:0:0:20]"), 7498, "K7Q2-9XFM", fingerprint,
                    "Battle station")
            ),
            result,
        )
    }

    @Test
    fun aCodeFromANewerPcAsksForAnUpdate() {
        assertEquals(OfferResult.NewerProtocol(2),
            PairingUri.parse("eliteintel-hud://pair?v=2&a=10.1.1.2&p=7498&c=X&f=$fingerprint&n=PC"))
    }

    @Test
    fun anythingElseIsNotOurs() {
        for (text in listOf(
            "https://example.com",
            "eliteintel-hud://pair?v=1&p=7498&c=X&f=$fingerprint",
            "eliteintel-hud://pair?v=1&a=10.1.1.2&p=99999&c=X&f=$fingerprint",
            "eliteintel-hud://pair?v=1&a=10.1.1.2&p=7498&f=$fingerprint",
            "eliteintel-hud://pair?v=1&a=10.1.1.2&p=7498&c=X&f=3A:5F",
        )) {
            assertEquals(text, OfferResult.NotOurs, PairingUri.parse(text))
        }
    }
}
