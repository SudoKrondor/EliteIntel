package elite.intel.ui.overlay;

import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MobileHudPairingDialogTest {

    private static final String URI = "eliteintel-hud://pair?v=1&a=192.168.1.20,10.0.0.5,[2001:db8:0:0:0:0:0:20]"
            + "&p=7498&c=K7Q2-9XFM&f=" + "3A:".repeat(31) + "C1&n=Battlestation";

    @Test
    void theCodeIsSquareBigEnoughToScanAndHasItsQuietZone() {
        BufferedImage image = MobileHudPairingDialog.render(URI);

        assertEquals(image.getWidth(), image.getHeight());
        assertTrue(image.getWidth() >= 200, "readable by a phone at arm's length: " + image.getWidth());
        assertEquals(Color.WHITE.getRGB(), image.getRGB(0, 0), "the margin a scanner needs is blank");
        assertEquals(Color.WHITE.getRGB(), image.getRGB(image.getWidth() - 1, image.getHeight() - 1));
        boolean anyDark = false;
        for (int x = 0; x < image.getWidth() && !anyDark; x++) {
            anyDark = image.getRGB(x, image.getHeight() / 2) == Color.BLACK.getRGB();
        }
        assertTrue(anyDark, "the code itself is drawn");
    }
}
