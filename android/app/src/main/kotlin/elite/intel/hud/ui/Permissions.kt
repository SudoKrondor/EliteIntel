package elite.intel.hud.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat

/**
 * One runtime permission: asks for it, and once Android has stopped asking, sends the commander to the app's settings
 * page instead of doing nothing.
 *
 * WHY a mark of its own: Android gives no direct way to tell "never asked" from "refused for good" - both say no and
 * offer no rationale. A permission this app asked for before, that Android no longer explains, is one it will never
 * show the prompt for again. The mark is kept on disk, so a refusal from an earlier run counts too.
 */
class PermissionAsker internal constructor(
    private val context: Context,
    private val permission: String,
    private val launcher: ManagedActivityResultLauncher<String, Boolean>,
) {

    /** Shows Android's prompt, if it still will. Never opens settings: for asking unprompted. */
    fun ask() {
        markAsked()
        launcher.launch(permission)
    }

    /** For a tap: the prompt while Android still shows it, the app's settings page after that. */
    fun askOrOpenSettings() {
        val activity = context.findActivity()
        val refusedForGood = askedBefore() && activity != null &&
            !ActivityCompat.shouldShowRequestPermissionRationale(activity, permission)
        if (refusedForGood) openAppSettings(context) else ask()
    }

    private fun prefs() = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    private fun askedBefore() = prefs().getBoolean(permission, false)
    private fun markAsked() = prefs().edit().putBoolean(permission, true).apply()

    private companion object {
        const val PREFS = "permissions_asked"
    }
}

@Composable
fun rememberPermissionAsker(permission: String, onResult: (Boolean) -> Unit): PermissionAsker {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission(), onResult)
    return remember(context, permission, launcher) { PermissionAsker(context, permission, launcher) }
}

fun openAppSettings(context: Context) {
    context.startActivity(
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    )
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
