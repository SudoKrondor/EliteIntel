package elite.intel.i18n;

import java.util.Locale;

public enum Language {
    EN("English", "English"),
    RU("Russian", "Русский"),
    UK("Ukrainian", "Українська"),
    DE("German", "Deutsch"),
    FR("French", "Français"),
    ES("Spanish", "Español"),
    PT("Portuguese", "Português"),
    PTBZ("Brazilian Portuguese", "Português (Brasil)"),
    IT("Italian", "Italiano"),
    PL("Polish", "Polski");

    private final String displayName;
    private final String nativeName;

    Language(String displayName, String nativeName) {
        this.displayName = displayName;
        this.nativeName = nativeName;
    }

    /**
     * The language named in itself, e.g. {@code "Deutsch"}: what a commander who reads only that language looks for.
     * Never translated.
     */
    public String nativeName() {
        return nativeName;
    }

    /**
     * The language of {@code locale}, or {@link #EN} for one the app does not speak. Brazil's Portuguese is
     * {@link #PTBZ}, every other Portuguese is {@link #PT}.
     */
    public static Language of(Locale locale) {
        return switch (locale.getLanguage()) {
            case "ru" -> RU;
            case "uk" -> UK;
            case "de" -> DE;
            case "fr" -> FR;
            case "es" -> ES;
            case "it" -> IT;
            case "pl" -> PL;
            case "pt" -> "BR".equals(locale.getCountry()) ? PTBZ : PT;
            default -> EN;
        };
    }

    /**
     * Full English display name, e.g. {@code "Russian"}, {@code "German"}. Injected into LLM prompts.
     */
    public String displayName() {
        return displayName;
    }

    /**
     * Whether Frontier ships a game client in this language. Only English, German, Spanish, French,
     * Russian and Brazilian Portuguese are officially localized.
     * <p>
     * This decides which name we speak back for in-game nouns such as materials. A commander running
     * one of these clients reads the localized string on screen, so we must say the same string or they
     * cannot find the item. Everyone else — Ukrainian, Italian, Polish, European Portuguese — is playing an
     * English client whatever language they speak to us in, so we name the item in English and they can
     * match it to their HUD.
     * <p>
     * Note this governs output only. Input is always matched in the commander's own language: the
     * {@code name_*} columns and {@code material_aliases} cover them all, so a Ukrainian speaker asks
     * for "Залізо" and hears "Iron".
     */
    public boolean isGameLocalized() {
        return this == EN || this == DE || this == ES || this == FR || this == RU || this == PTBZ;
    }
}
