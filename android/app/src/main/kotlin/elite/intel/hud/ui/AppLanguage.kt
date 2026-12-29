package elite.intel.hud.ui

import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import android.content.res.Resources
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import java.util.Locale

/**
 * The app's own words follow Elite Intel's language, which the PC names in its welcome, not the phone's: the
 * commander chose that language for the app, and the cards on the phone arrive in it. Before the first pairing,
 * Android picks the phone's language if the app has it, and English otherwise.
 */
object AppLanguage {

    /**
     * The locale for one of Elite Intel's language names, or null for a name this app does not know (a newer PC's),
     * which leaves the phone's own choice in place.
     */
    fun localeOf(language: String?): Locale? = when (language?.uppercase(Locale.ROOT)) {
        "EN" -> Locale.forLanguageTag("en")
        "DE" -> Locale.forLanguageTag("de")
        "FR" -> Locale.forLanguageTag("fr")
        "ES" -> Locale.forLanguageTag("es")
        "IT" -> Locale.forLanguageTag("it")
        "RU" -> Locale.forLanguageTag("ru")
        "UK" -> Locale.forLanguageTag("uk")
        "PL" -> Locale.forLanguageTag("pl")
        // WHY two: Elite Intel treats them as two languages, with their own words ("telemóvel", "celular").
        "PT" -> Locale.forLanguageTag("pt-PT")
        "PTBZ" -> Locale.forLanguageTag("pt-BR")
        else -> null
    }
}

/** Draws [content] with the app's strings in [language]; null or unknown keeps the phone's language. */
@Composable
fun InLanguage(language: String?, content: @Composable () -> Unit) {
    val localized = localizedContext(language)
    if (localized == null) {
        content()
        return
    }
    CompositionLocalProvider(
        LocalContext provides localized,
        LocalConfiguration provides localized.configuration,
        LocalResources provides localized.resources,
        content = content,
    )
}

/** The app's strings in [language], for what must read them outside [InLanguage]. */
@Composable
fun resourcesIn(language: String?): Resources = localizedContext(language)?.resources ?: LocalResources.current

@Composable
private fun localizedContext(language: String?): LocalizedContext? {
    val base = LocalContext.current
    val baseConfiguration = LocalConfiguration.current
    val locale = AppLanguage.localeOf(language) ?: return null
    return remember(base, baseConfiguration, locale) {
        val configuration = Configuration(baseConfiguration).apply { setLocale(locale) }
        LocalizedContext(base, base.createConfigurationContext(configuration).resources, configuration)
    }
}

/**
 * The activity, speaking another language. WHY a wrapper around the activity rather than the configuration context
 * itself: what looks for the activity behind a context (asking for a permission, opening its settings) still finds it.
 */
private class LocalizedContext(base: Context, private val localized: Resources, val configuration: Configuration) :
    ContextWrapper(base) {
    override fun getResources(): Resources = localized
}
