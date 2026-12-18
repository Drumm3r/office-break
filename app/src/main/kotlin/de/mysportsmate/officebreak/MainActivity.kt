package de.mysportsmate.officebreak

import android.Manifest
import android.app.Activity
import android.app.KeyguardManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.graphics.Color
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toDrawable
import androidx.lifecycle.viewmodel.compose.viewModel
import de.mysportsmate.officebreak.data.SettingsRepository
import de.mysportsmate.officebreak.locale.LocaleHelper
import de.mysportsmate.officebreak.ui.TimerViewModel
import de.mysportsmate.officebreak.ui.screen.OnboardingScreen
import de.mysportsmate.officebreak.ui.screen.TimerScreen
import de.mysportsmate.officebreak.ui.theme.OfficeBreakTheme

class MainActivity : ComponentActivity() {

    private var currentLanguage: String? = null

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { /* No action needed */ }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLocaleToContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setupLockScreenDisplay()
        requestNotificationPermissionIfNeeded()

        setContent {
            val viewModel: TimerViewModel = viewModel()
            val language by viewModel.language.collectAsState()
            val themeMode by viewModel.themeMode.collectAsState()
            val onboardingCompleted by viewModel.onboardingCompleted.collectAsState()

            LaunchedEffect(language) {
                if (currentLanguage != null && currentLanguage != language) {
                    (this@MainActivity as? Activity)?.recreate()
                }
                currentLanguage = language
            }

            val darkTheme = when (themeMode) {
                SettingsRepository.THEME_DARK -> true
                SettingsRepository.THEME_LIGHT -> false
                else -> isSystemInDarkTheme()
            }

            OfficeBreakTheme(darkTheme = darkTheme) {
                val windowBackground = MaterialTheme.colorScheme.background.toArgb()

                // The parameterless enableEdgeToEdge() follows the system night mode, and the
                // platform window background follows the system night mode too. Both have to follow the in-app
                // theme, otherwise a forced dark theme shows light system bar areas.
                DisposableEffect(darkTheme, windowBackground) {
                    val barStyle = if (darkTheme) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    }
                    enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
                    window.setBackgroundDrawable(windowBackground.toDrawable())
                    onDispose {}
                }

                when (onboardingCompleted) {
                    null -> Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator()
                    }
                    true -> TimerScreen(viewModel = viewModel)
                    false -> OnboardingScreen(
                        onComplete = viewModel::completeOnboarding,
                        onWorkScheduleConfigured = { enabled, autoMode, schedule ->
                            viewModel.applyWorkSchedule(enabled, autoMode, schedule)
                        },
                    )
                }
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun setupLockScreenDisplay() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
            val keyguardManager = getSystemService(KEYGUARD_SERVICE) as KeyguardManager
            keyguardManager.requestDismissKeyguard(this, null)
        } else {
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD,
            )
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS,
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}
