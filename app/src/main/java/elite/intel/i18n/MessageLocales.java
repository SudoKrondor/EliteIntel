package elite.intel.i18n;

import java.util.Locale;

/**
 * The locale to write a text bundle's numbers in, and sort its words by.
 * <p>
 * WHY not the bundle's own locale: Brazilian Portuguese bundles go by {@code ptbz}, this app's own tag. The JDK has no
 * rules for it and falls back to "1,234" and "1.5", the wrong way round for Brazil, and the voice then read 1234
 * as "one point two three four". Every other bundle tag is a real language.
 */
public final class MessageLocales {

    private static final String BRAZILIAN_BUNDLE_TAG = "ptbz";
    private static final Locale BRAZIL = Locale.forLanguageTag("pt-BR");

    private MessageLocales() {
    }

    /** The real locale behind {@code bundleLocale}: itself, except for the Brazilian bundles' tag. */
    public static Locale formatting(Locale bundleLocale) {
        return BRAZILIAN_BUNDLE_TAG.equals(bundleLocale.getLanguage()) ? BRAZIL : bundleLocale;
    }
}
