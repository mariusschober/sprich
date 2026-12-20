package com.sprich.app.ui

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.compose.*
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.sprich.app.storage.Preferences
import com.sprich.app.api.ApiUse
import com.sprich.app.ui.settings.ApiSettingsScreen
import com.sprich.app.ui.settings.NoticesScreen
import com.sprich.app.ui.benchmark.BenchmarkScreen
import com.sprich.app.ui.home.HomeScreen
import com.sprich.app.ui.onboarding.OnboardingScreen
import com.sprich.app.ui.settings.SettingsScreen
import com.sprich.app.ui.theme.SprichTheme
import com.sprich.app.ui.setup.openKeyboardSettings
import kotlinx.coroutines.CancellationException
import com.sprich.app.ui.vocab.VocabScreen
import com.sprich.app.ui.vocab.WordLearningScreen

class MainActivity : ComponentActivity() {
    private var requestedScreen by mutableStateOf<String?>(null)

    companion object {
        const val ACTION_OPEN_SETTINGS = "com.sprich.app.OPEN_SETTINGS"
        const val ACTION_OPEN_SETUP = "com.sprich.app.OPEN_SETUP"
        const val ACTION_OPEN_VOICE = "com.sprich.app.OPEN_VOICE"
    }

    private fun consumeRequest(intent: Intent) {
        requestedScreen = when (intent.action) {
            ACTION_OPEN_SETTINGS -> "settings"
            ACTION_OPEN_SETUP -> "home"
            ACTION_OPEN_VOICE -> "voice-api"
            else -> return
        }
        intent.action = Intent.ACTION_MAIN
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        consumeRequest(intent)
        setIntent(intent)
    }

    @SuppressLint("WrongStartDestinationType")
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        consumeRequest(intent)
        enableEdgeToEdge()
        val prefs = Preferences(this)
        setContent {
            SprichTheme {
                val nav = rememberNavController()
                var startDest by rememberSaveable { mutableStateOf<String?>(null) }
                LaunchedEffect(Unit) {
                    if (startDest == null) {
                        val done = try {
                            prefs.initializeFirstRun()
                        } catch (e: CancellationException) {
                            throw e
                        } catch (_: java.io.IOException) {
                            false
                        }
                        startDest = if (done) "home" else "onboarding"
                    }
                }
                LaunchedEffect(startDest, requestedScreen) {
                    val destination = requestedScreen ?: return@LaunchedEffect
                    if (startDest == null) return@LaunchedEffect
                    nav.navigate(destination) {
                        if (destination == "home") popUpTo("home")
                        launchSingleTop = true
                    }
                    requestedScreen = null
                }
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    contentWindowInsets = WindowInsets.safeDrawing,
                    containerColor = MaterialTheme.colorScheme.surface
                ) { innerPadding ->
                    if (startDest == null) {
                        Box(
                            Modifier.fillMaxSize().padding(innerPadding).consumeWindowInsets(innerPadding),
                            contentAlignment = androidx.compose.ui.Alignment.Center
                        ) {
                            CircularProgressIndicator(strokeWidth = 1.5.dp, modifier = Modifier.size(24.dp))
                        }
                    } else {
                        NavHost(
                            navController = nav,
                            startDestination = startDest!!,
                            modifier = Modifier.fillMaxSize().padding(innerPadding).consumeWindowInsets(innerPadding)
                        ) {
                            composable("onboarding") {
                                OnboardingScreen(
                                    onDone = {
                                        nav.navigate("home") { popUpTo("onboarding") { inclusive = true } }
                                    },
                                    onOpenImeSettings = { openKeyboardSettings(this@MainActivity) }
                                )
                            }
                            composable("home") {
                                HomeScreen(
                                    onSettings = { nav.navigate("settings") },
                                    onBenchmarkTap = { if (com.sprich.app.BuildConfig.ENABLE_BENCHMARK) nav.navigate("benchmark") },
                                    onVoiceApi = { nav.navigate("voice-api") },
                                )
                            }
                            composable("settings") { SettingsScreen(onBack = { nav.popBackStack() }, onBenchmark = { if (com.sprich.app.BuildConfig.ENABLE_BENCHMARK) nav.navigate("benchmark") }, onVocab = { nav.navigate("vocab") }, onApi = { nav.navigate(if (it == ApiUse.VOICE) "voice-api" else "writing-api") }, onLicenses = { nav.navigate("notices") }) }
                            for ((route, use, otherRoute) in listOf(Triple("voice-api", ApiUse.VOICE, "writing-api"), Triple("writing-api", ApiUse.WRITING, "voice-api"))) {
                                composable("$route?provider={provider}", arguments = listOf(navArgument("provider") { type = NavType.StringType; nullable = true; defaultValue = null })) { entry ->
                                    ApiSettingsScreen(use, onBack = { nav.popBackStack() }, initialProviderId = entry.arguments?.getString("provider"),
                                        onSetUpOther = { provider -> nav.navigate("$otherRoute?provider=${android.net.Uri.encode(provider)}") { launchSingleTop = true } })
                                }
                            }
                            composable("notices") { NoticesScreen(onBack = { nav.popBackStack() }) }
                            composable("vocab") { VocabScreen(onBack = { nav.popBackStack() }, onLearn = { nav.navigate("learn-word") }) }
                            composable("learn-word") { WordLearningScreen(onBack = { nav.popBackStack() }) }
                            // Benchmark only in debug source set — in release this destination is not reachable (no route)
                            if (com.sprich.app.BuildConfig.ENABLE_BENCHMARK) {
                                composable("benchmark") { BenchmarkScreen(onBack = { nav.popBackStack() }) }
                            }
                        }
                    }
                }
            }
        }
    }

}
