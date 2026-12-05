package elite.intel.ui.theme;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * No class keeps a {@link HudPalette} colour in a static of its own. A colour theme applies without a restart
 * ({@link ActiveTheme#switchTo}): the palette's roles change and the window is rebuilt, so a role copied into a static
 * field or an enum constant keeps the colour of the theme the app started in. Read the role where it is used, or keep
 * a supplier of it ({@code StatusBadge.State}).
 */
class PaletteCopiesTest {

    /** A static field whose initializer names a palette role: everything up to the field's semicolon. */
    private static final Pattern STATIC_FIELD =
            Pattern.compile("\\bstatic\\b[^;{(]*=[^;]*\\bHUD_COLOR_ROLE_\\w+");
    /** An enum constant with arguments, on one line. */
    private static final Pattern ENUM_CONSTANT = Pattern.compile("(?m)^\\s*[A-Z][A-Z0-9_]*\\s*\\((.*)\\)\\s*[,;]?\\s*$");
    private static final Pattern ROLE = Pattern.compile("\\bHUD_COLOR_ROLE_\\w+");

    @Test
    void noStaticFieldOrEnumConstantCopiesAPaletteRole() throws IOException {
        List<String> offenders = new ArrayList<>();
        try (Stream<Path> files = Files.walk(mainSources())) {
            files.filter(file -> file.toString().endsWith(".java"))
                    .filter(file -> !file.getFileName().toString().equals("HudPalette.java"))
                    .sorted()
                    .forEach(file -> offenders.addAll(copiesIn(file)));
        }

        assertEquals(List.of(), offenders, "read the palette role where it is used: a theme applies live");
    }

    @Test
    void theCheckFindsAStaticCopyAndAnEnumConstantButNotASupplier() {
        assertEquals(1, copies("private static final Color TINT = HudPalette.HUD_COLOR_ROLE_BUTTON_TEXT;").size());
        assertEquals(1, copies("    OK(HudPalette.HUD_COLOR_ROLE_SUCCESS),").size());
        assertEquals(0, copies("    OK(() -> HudPalette.HUD_COLOR_ROLE_SUCCESS),").size());
        assertEquals(0, copies("private static Color tint() {\n    return HudPalette.HUD_COLOR_ROLE_BUTTON_TEXT;\n}").size());
    }

    private static List<String> copiesIn(Path file) {
        try {
            return copies(Files.readString(file)).stream().map(found -> file + ": " + found).toList();
        } catch (IOException e) {
            throw new IllegalStateException("could not read " + file, e);
        }
    }

    private static List<String> copies(String source) {
        List<String> found = new ArrayList<>();
        Matcher field = STATIC_FIELD.matcher(source);
        while (field.find()) found.add(field.group().strip());
        Matcher constant = ENUM_CONSTANT.matcher(source);
        while (constant.find()) {
            if (givesRoleAsValue(constant.group(1))) found.add(constant.group().strip());
        }
        return found;
    }

    /** Whether {@code arguments} pass a palette role as a value, rather than read it in a lambda ({@code () -> ...}). */
    private static boolean givesRoleAsValue(String arguments) {
        Matcher role = ROLE.matcher(arguments);
        while (role.find()) {
            String before = arguments.substring(0, role.start());
            if (before.endsWith("HudPalette.")) before = before.substring(0, before.length() - "HudPalette.".length());
            if (!before.stripTrailing().endsWith("->")) return true;
        }
        return false;
    }

    /** Tests run from either the module directory or the repository root. */
    private static Path mainSources() {
        String relative = "src/main/java";
        Path fromModule = Path.of(relative);
        return Files.exists(fromModule) ? fromModule : Path.of("app").resolve(relative);
    }
}
