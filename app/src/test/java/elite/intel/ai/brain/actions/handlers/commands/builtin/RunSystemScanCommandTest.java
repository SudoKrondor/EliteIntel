package elite.intel.ai.brain.actions.handlers.commands.builtin;

import elite.intel.bindforge.rules.KeyAccess;
import elite.intel.i18n.Language;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Asked to honk with a trigger VEGA cannot press, the commander hears why - a line for each reason, in every language
 * (Krondor, 2026-12-19). A new {@link KeyAccess} value fails the build in {@code refusalKey}'s switch, and its line
 * missing from a bundle fails here.
 */
class RunSystemScanCommandTest {

    @Test
    void aHonkThatFiredSaysNothing() {
        assertNull(RunSystemScanCommand.refusalKey(KeyAccess.PRESSABLE));
    }

    @ParameterizedTest
    @EnumSource(value = KeyAccess.class, names = "PRESSABLE", mode = EnumSource.Mode.EXCLUDE)
    void eachRefusalHasItsLineInEveryLanguage(KeyAccess refused) {
        String key = RunSystemScanCommand.refusalKey(refused);
        assertNotNull(key, refused::name);
        for (Language language : Language.values()) {
            String suffix = language == Language.EN ? "" : "_" + language.name().toLowerCase(Locale.ROOT);
            String line = bundle("/i18n/responses" + suffix + ".properties").getProperty(key);
            assertTrue(line != null && !line.isBlank(), () -> key + " missing for " + language);
        }
    }

    private static Properties bundle(String path) {
        Properties props = new Properties();
        try (InputStream in = RunSystemScanCommandTest.class.getResourceAsStream(path)) {
            assertNotNull(in, "missing bundle on classpath: " + path);
            props.load(new InputStreamReader(in, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new AssertionError("could not read " + path, e);
        }
        return props;
    }
}
