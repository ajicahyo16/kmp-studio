package studio.starter.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import studio.shared.App
import studio.shared.environment.DevicePlatform

class MainActivity : ComponentActivity() {
    private var appInForeground by mutableStateOf(false)

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        appInForeground = hasFocus
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val googleIdentityProvider = GoogleIdentityProvider(applicationContext)
        val identityRepository = AndroidIdentityRepository(
            context = applicationContext,
            googleIdentityProvider = googleIdentityProvider
        )
        val socialRepository = AndroidSocialRepository(applicationContext)
        setContent {
            val darkTheme = isSystemInDarkTheme()

            SideEffect {
                window.statusBarColor = Color.Transparent.toArgb()
                window.navigationBarColor = Color.Transparent.toArgb()
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }

            App(
                platform = DevicePlatform.Android,
                modifier = Modifier.fillMaxSize(),
                darkTheme = darkTheme,
                identityRepository = identityRepository,
                socialRepository = socialRepository,
                isAppInForeground = appInForeground,
                googleIdTokenProvider = {
                    googleIdentityProvider.requestIdToken(this@MainActivity)
                }
            )
        }
    }
}
