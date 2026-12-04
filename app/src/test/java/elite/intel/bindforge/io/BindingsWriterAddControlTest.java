package elite.intel.bindforge.io;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

/** {@link BindingsWriter#addEmptyButton}: a control Frontier's stock file leaves out, added empty in the game's shape. */
class BindingsWriterAddControlTest {

    private final BindingsWriter writer = new BindingsWriter();

    private static final String FILE = "﻿<?xml version=\"1.0\" encoding=\"UTF-8\" ?>\r\n<Root PresetName=\"Custom\">\r\n"
            + "\t<Pause>\r\n\t\t<Primary Device=\"Keyboard\" Key=\"Key_P\" />\r\n"
            + "\t\t<Secondary Device=\"{NoDevice}\" Key=\"\" />\r\n\t</Pause>\r\n</Root>\r\n";

    @Test
    void addsTheControlEmptyBeforeTheRootClosesAndKeepsEveryOtherByte() {
        EditedBinds edited = writer.addEmptyButton(FILE.getBytes(StandardCharsets.UTF_8), "NightVisionToggle");

        assertEquals(BindingSaveResult.SAVED, edited.result());
        String expected = FILE.replace("</Root>", "\t<NightVisionToggle>\r\n"
                + "\t\t<Primary Device=\"{NoDevice}\" Key=\"\" />\r\n"
                + "\t\t<Secondary Device=\"{NoDevice}\" Key=\"\" />\r\n"
                + "\t</NightVisionToggle>\r\n</Root>");
        assertEquals(expected, new String(edited.content(), StandardCharsets.UTF_8));
    }

    @Test
    void aControlAlreadyThereIsNoChange() {
        assertEquals(BindingSaveResult.NO_CHANGE,
                writer.addEmptyButton(FILE.getBytes(StandardCharsets.UTF_8), "Pause").result());
    }

    @Test
    void aNameThatIsNotATagIsRefused() {
        assertEquals(BindingSaveResult.UNKNOWN_KEY,
                writer.addEmptyButton(FILE.getBytes(StandardCharsets.UTF_8), "a\"><b").result());
    }
}
