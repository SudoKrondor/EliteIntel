package elite.intel.hud.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element
import java.io.File
import java.util.Properties
import javax.xml.parsers.DocumentBuilderFactory

/**
 * The app's words in Elite Intel's languages: every one complete, and the desktop's labels it tells the commander
 * to look for spelled exactly as the desktop shows them in that language.
 */
class AppStringsTest {

    /** Android's resource folder, and the desktop bundle with the same language. */
    private val languages = mapOf(
        "values" to "gui", "values-de" to "gui_de", "values-fr" to "gui_fr", "values-es" to "gui_es",
        "values-it" to "gui_it", "values-pt" to "gui_pt", "values-pt-rBR" to "gui_ptbz", "values-ru" to "gui_ru",
        "values-uk" to "gui_uk", "values-pl" to "gui_pl",
    )

    @Test
    fun everyLanguageHasEveryString() {
        val english = strings("values").filterKeys { it !in UNTRANSLATED }.keys
        for (folder in languages.keys - "values") {
            assertEquals(folder, english, strings(folder).keys)
        }
    }

    @Test
    fun theDesktopLabelsQuotedAreTheDesktopsOwn() {
        for ((folder, bundle) in languages) {
            val app = strings(folder)
            val desktop = desktop(bundle)
            fun quotes(key: String, vararg labels: String) = labels.forEach { label ->
                val text = desktop.getProperty(label) ?: error("$bundle has no $label")
                assertTrue("$folder $key should quote $label \"$text\"", text in app.getValue(key))
            }
            quotes("scan_instructions", "tab.ai", "ai.hudOverlay.settings", "overlay.settings.mobile",
                "overlay.settings.mobile.pair")
            quotes("lost_pairing_expired_body", "overlay.settings.mobile.pair")
            quotes("lost_not_listening_body", "overlay.settings.mobile.enable")
            quotes("lost_turned_off_body", "overlay.settings.mobile.enable")
            // The voice button says what the AI tab says.
            quotes("voice_sleep", "ai.action.sleep")
            quotes("voice_wake", "ai.action.wake")
            quotes("voice_sleeping", "hud.state.sleeping")
            quotes("voice_push_to_talk", "hud.state.pushToTalk")
        }
    }

    @Test
    fun eachOfEliteIntelsLanguagesHasItsLocale() {
        val tags = listOf("EN", "DE", "FR", "ES", "IT", "PT", "PTBZ", "RU", "UK", "PL").map {
            assertNotNull(it, AppLanguage.localeOf(it))
            AppLanguage.localeOf(it)!!.toLanguageTag()
        }
        assertEquals(listOf("en", "de", "fr", "es", "it", "pt-PT", "pt-BR", "ru", "uk", "pl"), tags)
        assertEquals("pt-BR", AppLanguage.localeOf("ptbz")?.toLanguageTag())
        // A newer PC's language this app does not have leaves the phone's own.
        assertNull(AppLanguage.localeOf("JA"))
        assertNull(AppLanguage.localeOf(null))
    }

    private fun strings(folder: String): Map<String, String> {
        val root = System.getProperty("elite.intel.hud.res") ?: error("the test task names the res folder")
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(File(root, "$folder/strings.xml"))
        val nodes = document.getElementsByTagName("string")
        return (0 until nodes.length).map { nodes.item(it) as Element }
            .associate { it.getAttribute("name") to it.textContent.replace("\\'", "'").replace("\\\"", "\"") }
    }

    private fun desktop(bundle: String): Properties {
        val root = System.getProperty("elite.intel.desktop.i18n") ?: error("the test task names the desktop bundles")
        return File(root, "$bundle.properties").reader(Charsets.UTF_8).use { reader -> Properties().apply { load(reader) } }
    }

    private companion object {
        val UNTRANSLATED = setOf("app_name", "boot_title")
    }
}
