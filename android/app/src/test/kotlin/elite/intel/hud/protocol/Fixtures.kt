package elite.intel.hud.protocol

import java.io.File

/** The protocol's example messages, the same files the desktop's tests read (docs/integration/mobile-hud-fixtures). */
object Fixtures {
    fun read(name: String): String {
        val folder = System.getProperty("elite.intel.mobilehud.fixtures")
            ?: error("the test task names the fixture folder")
        return File(folder, name).readText()
    }
}
