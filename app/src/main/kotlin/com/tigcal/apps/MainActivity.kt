package com.tigcal.apps

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.net.toUri
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.Firebase
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.analytics
import com.tigcal.apps.ui.AboutDialog
import com.tigcal.apps.ui.theme.TigcalAppsTheme
import kotlinx.serialization.Serializable

@Serializable
sealed interface Route : NavKey {
    @Serializable
    data object Main : Route

    @Serializable
    data object Settings : Route
}

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            val settingsViewModel: SettingsViewModel = viewModel(
                factory = SettingsViewModel.Factory
            )
            val themePreference by settingsViewModel.themeState.collectAsStateWithLifecycle()

            TigcalAppsTheme(themePreference = themePreference) {
                val backStack = rememberNavBackStack(Route.Main)

                NavDisplay(
                    backStack = backStack,
                    onBack = { backStack.removeLastOrNull() },
                    entryProvider = entryProvider {
                        entry<Route.Main> {
                            var showAboutDialog by remember { mutableStateOf(false) }

                            MainScreen(
                                onOpenClick = { app -> openApp(app) },
                                onShareClick = { app -> shareApp(app) },
                                onAboutClick = { showAboutDialog = true },
                                onSettingsClick = { backStack.add(Route.Settings) },
                                onFeedbackClick = { sendFeedback() },
                                onAppClick = { app -> openAppLink(app) }
                            )

                            if (showAboutDialog) {
                                AboutDialog(onDismiss = { showAboutDialog = false })
                            }
                        }
                        entry<Route.Settings> {
                            SettingsScreen(
                                onBackClick = { backStack.removeLastOrNull() }
                            )
                        }
                    }
                )
            }
        }
    }

    private fun openApp(app: App) {
        val intent = packageManager.getLaunchIntentForPackage(app.packageName)
        if (app.isInstalled && intent != null) {
            startActivity(intent)
        } else {
            openAppLink(app)
        }
    }

    private fun openAppLink(app: App) {
        if (app.link.isNotEmpty()) {
            startActivity(Intent(Intent.ACTION_VIEW, app.link.toUri()))
        } else {
            MaterialAlertDialogBuilder(this)
                .setTitle(app.name)
                .setMessage(app.description)
                .setPositiveButton(android.R.string.ok, null)
                .show()
        }
    }

    private fun shareApp(app: App) {
        val sendIntent: Intent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, app.name + ": " + app.link)
            type = "text/plain"
        }

        val shareIntent = Intent.createChooser(sendIntent, null)
        startActivity(shareIntent)

        Firebase.analytics.logEvent(FirebaseAnalytics.Event.SHARE, null)
    }

    private fun sendFeedback() {
        val deviceInfo = """

            --------------------
            Device Information:
            App Version: ${getPackageVersion()}
            OS Version: ${System.getProperty("os.version")} (${Build.VERSION.INCREMENTAL})
            OS API Level: ${Build.VERSION.SDK_INT}
            Manufacturer: ${Build.MANUFACTURER}
            Model (Product): ${Build.MODEL} (${Build.PRODUCT})
        """.trimIndent()

        val intent = Intent(Intent.ACTION_SENDTO)
        intent.data = "mailto:".toUri()
        intent.putExtra(Intent.EXTRA_EMAIL, arrayOf("dev@tigcal.com"))
        intent.putExtra(
            Intent.EXTRA_SUBJECT,
            getString(R.string.send_feedback_subject, getString(R.string.app_name))
        )
        intent.putExtra(Intent.EXTRA_TEXT, deviceInfo)
        startActivity(Intent.createChooser(intent, getString(R.string.send_feedback_header)))
    }

    private fun getPackageVersion(): String {
        return try {
            getPackageInfo().versionName.orEmpty()
        } catch (e: PackageManager.NameNotFoundException) {
            Log.e(TAG, "package name not found: ${e.message}")
            ""
        }
    }

    private fun getPackageInfo() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        packageManager.getPackageInfo(
            packageName, PackageManager.PackageInfoFlags.of(0)
        )
    } else {
        packageManager.getPackageInfo(packageName, 0)
    }

    companion object {
        private val TAG = MainActivity::class.java.name
    }
}
