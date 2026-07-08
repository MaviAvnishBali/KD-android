package com.kiladarbar

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.kiladarbar.data.local.SessionManager
import com.kiladarbar.notifications.NotificationPermission
import com.kiladarbar.notifications.PushTokenManager
import com.kiladarbar.ui.navigation.KilaDarbarNavGraph
import com.kiladarbar.ui.theme.KilaDarbarTheme
import com.kiladarbar.ui.theme.ThemeMode
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var sessionManager: SessionManager

    @Inject
    lateinit var pushTokenManager: PushTokenManager

    private var navController: NavHostController? = null

    private val requestNotificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { /* result tracked via analytics later */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        // Dismiss the system splash the instant the first frame is ready, skipping
        // the OEM default exit animation (One UI adds a slow fade) so our own
        // splash appears as soon as possible.
        splashScreen.setOnExitAnimationListener { it.remove() }

        enableEdgeToEdge(
            statusBarStyle     = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )

        setContent {
            val nav = rememberNavController()
            SideEffect { navController = nav }

            val themeKey by sessionManager.themeMode.collectAsState(initial = "dark")
            val darkTheme = when (ThemeMode.fromKey(themeKey)) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT  -> false
                ThemeMode.DARK   -> true
            }
            KilaDarbarTheme(darkTheme = darkTheme) {
                KilaDarbarNavGraph(navController = nav, sessionManager = sessionManager)
            }
        }

        maybeRequestNotificationPermission()

        // Once the user is authenticated, register this device's FCM token so the
        // backend can send order & campaign pushes to it.
        lifecycleScope.launch {
            sessionManager.accessToken.filterNotNull().first()
            pushTokenManager.syncToken()
        }
    }

    /** Handle notification deep links delivered while the app is already running. */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        navController?.handleDeepLink(intent)
    }

    /**
     * Ask for POST_NOTIFICATIONS on Android 13+. A foundation-level ask; the
     * production flow should gate this behind a value moment (first order placed
     * / notification centre opened) with a short rationale — see the design doc.
     */
    private fun maybeRequestNotificationPermission() {
        if (NotificationPermission.shouldRequest(this)) {
            requestNotificationPermission.launch(NotificationPermission.permission)
        }
    }
}
