package com.example.coloria

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.coloria.Screens.ColorMatchScreen
import com.example.coloria.Screens.ColorSpotScreen
import com.example.coloria.Screens.HomeScreen
import com.example.coloria.Screens.SettingsScreen
import com.example.coloria.Screens.WelcomeScreen
import com.example.coloria.ui.theme.ColoriaSpacing
import com.example.coloria.utils.COLOR_SPOT_RECORD_KEY
import com.example.coloria.utils.DataStoreOnboardingStorage
import com.example.coloria.utils.DataStoreStreakStorage
import com.example.coloria.utils.LocalAppSettings
import com.example.coloria.utils.LocalSettingsStorage
import com.example.coloria.utils.StreakState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

enum class Screen {
    Welcome,
    Home,
    Settings,
    ColorMatch,
    ColorSpot,
}

private const val ScreenTransitionMillis = 180

@Composable
fun AppNavigation() {
    val context = LocalContext.current.applicationContext
    val storage = remember { DataStoreOnboardingStorage(context) }
    val scope = rememberCoroutineScope()
    val settings = LocalAppSettings.current
    val settingsStorage = LocalSettingsStorage.current

    var isWelcomeShown by remember { mutableStateOf<Boolean?>(null) }
    var currentScreen by remember { mutableStateOf(Screen.Home) }

    LaunchedEffect(Unit) {
        storage.isWelcomeShownFlow.collect { isShown ->
            if (isWelcomeShown == null) {
                isWelcomeShown = isShown
                if (!isShown) currentScreen = Screen.Welcome
            }
        }
    }
    val streak = remember {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        StreakState(storage = DataStoreStreakStorage(context), scope = scope)
    }
    val spotStreak = remember {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        StreakState(
            storage = DataStoreStreakStorage(context, COLOR_SPOT_RECORD_KEY),
            scope = scope,
        )
    }

    if (isWelcomeShown == null) return

    val screenModifier = Modifier
        .fillMaxSize()
        .safeDrawingPadding()
        .padding(horizontal = ColoriaSpacing.screenHorizontal)

    Crossfade(
        targetState = currentScreen,
        animationSpec = tween(durationMillis = ScreenTransitionMillis),
    ) { screen ->
        when (screen) {
            Screen.Welcome -> Box(screenModifier) {
                WelcomeScreen(
                    onAcceptClick = {
                        currentScreen = Screen.Home
                        scope.launch { storage.markWelcomeShown() }
                    },
                )
            }

            Screen.Home -> Box(screenModifier) {
                HomeScreen(
                    onGameOneClick = { currentScreen = Screen.ColorMatch },
                    onGameTwoClick = { currentScreen = Screen.ColorSpot },
                    onSettingsClick = { currentScreen = Screen.Settings },
                )
            }

            Screen.Settings -> Box(screenModifier) {
                SettingsScreen(
                    settings = settings,
                    onHomeClick = { currentScreen = Screen.Home },
                    onTimerChange = { enabled ->
                        scope.launch { settingsStorage?.setPreparationTimerEnabled(enabled) }
                    },
                    onVibrationChange = { enabled ->
                        scope.launch { settingsStorage?.setVibrationEnabled(enabled) }
                    },
                )
            }

            Screen.ColorMatch -> Box(screenModifier) {
                ColorMatchScreen(
                    onHomeClick = { currentScreen = Screen.Home },
                    streak = streak,
                    preparationTimerEnabled = settings.preparationTimerEnabled,
                )
            }

            Screen.ColorSpot -> ColorSpotScreen(
                onHomeClick = { currentScreen = Screen.Home },
                streak = spotStreak,
                gameModifier = screenModifier,
            )
        }
    }
}
