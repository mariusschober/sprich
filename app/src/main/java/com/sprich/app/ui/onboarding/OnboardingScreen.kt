package com.sprich.app.ui.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sprich.app.R
import com.sprich.app.storage.Preferences
import com.sprich.app.ui.persistPreference
import com.sprich.app.ui.settings.SettingsToggle
import com.sprich.app.ui.setup.*
import com.sprich.app.ui.theme.VoiceMark
import kotlinx.coroutines.launch

private enum class SetupStep { Welcome, Microphone, Files, Enable, Select }

@OptIn(ExperimentalLayoutApi::class)
@Composable fun OnboardingScreen(onDone: () -> Unit, onOpenImeSettings: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember(context) { Preferences(context) }
    val monitor = rememberKeyboardMonitor()
    val keyboard = monitor.state
    val instantStart by prefs.instantMode.collectAsStateWithLifecycle(initialValue = null)
    val scope = rememberCoroutineScope()
    // Keep progress across activity recreation, including Android settings and IME picker trips.
    var stepIndex by rememberSaveable { mutableIntStateOf(0) }
    val step = SetupStep.entries[stepIndex]
    val files = if (step >= SetupStep.Files) rememberSpeechFiles(automatic = true) else null
    var finishing by remember { mutableStateOf(false) }
    var finishFailed by remember { mutableStateOf(false) }
    var preferenceFailed by remember { mutableStateOf(false) }
    fun done() {
        if (finishing) return
        finishing = true
        finishFailed = false
        scope.launch {
            try {
                prefs.setOnboardingDone(true)
                onDone()
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (_: java.io.IOException) {
                finishFailed = true
            } finally {
                finishing = false
            }
        }
    }
    fun next() { stepIndex = (step.ordinal + 1).coerceAtMost(SetupStep.Select.ordinal) }
    fun previous() { stepIndex = (step.ordinal - 1).coerceAtLeast(0) }
    val back = step != SetupStep.Welcome && !finishing
    val scroll = key(step) { rememberScrollState() }
    BackHandler(enabled = back, onBack = ::previous)

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier.widthIn(max = 480.dp).fillMaxHeight().fillMaxWidth()
                .verticalScroll(scroll).padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (step != SetupStep.Welcome) VoiceMark(Modifier.size(36.dp))
                Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleLarge)
            }
            if (step != SetupStep.Welcome) {
                Text(
                    stringResource(R.string.setup_step, stepIndex, SetupStep.entries.size - 1),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                LinearProgressIndicator(
                    progress = { stepIndex.toFloat() / (SetupStep.entries.size - 1) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            key(step) {
                when (step) {
                    SetupStep.Welcome -> {
                        VoiceMark(Modifier.align(Alignment.CenterHorizontally).size(116.dp))
                        FlowHeading(stringResource(R.string.onboard_title), stringResource(R.string.onboard_description))
                        Text(stringResource(R.string.onboard_privacy), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        SetupButton(R.string.get_started, ::next)
                    }
                    SetupStep.Microphone -> {
                        FlowHeading(stringResource(R.string.microphone_title), stringResource(R.string.microphone_description))
                        instantStart?.let { checked ->
                            Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh) {
                                Box(Modifier.padding(16.dp)) {
                                    SettingsToggle(stringResource(R.string.instant_dictation), stringResource(R.string.instant_description), checked) {
                                        scope.launch {
                                            preferenceFailed = !persistPreference({}) { prefs.setInstantMode(it) }
                                        }
                                    }
                                }
                            }
                        }
                        if (preferenceFailed) Text(stringResource(R.string.pref_save_failed), color = MaterialTheme.colorScheme.error)
                        if (keyboard.microphone) SetupButton(R.string.continue_action, ::next)
                        else MicrophoneAccess {
                            monitor.refresh()
                            next()
                        }
                    }
                    SetupStep.Files -> {
                        FlowHeading(stringResource(R.string.setup_offline), stringResource(R.string.offline_files_description))
                        ModelSetup(checkNotNull(files), showDescription = false)
                        if (files?.ready == true) SetupButton(R.string.continue_action, ::next)
                    }
                    SetupStep.Enable -> {
                        FlowHeading(stringResource(R.string.enable_keyboard), stringResource(R.string.keyboard_description))
                        if (keyboard.enabled) {
                            Text(stringResource(R.string.keyboard_enabled), style = MaterialTheme.typography.labelLarge)
                            SetupButton(R.string.continue_action, ::next)
                        } else {
                            Text(stringResource(R.string.keyboard_warning), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            SetupButton(R.string.open_keyboard_settings, onOpenImeSettings)
                        }
                    }
                    SetupStep.Select -> {
                        FlowHeading(stringResource(R.string.choose_keyboard), stringResource(R.string.select_keyboard_description))
                        when {
                            !keyboard.microphone -> MicrophoneAccess(monitor::refresh)
                            files?.ready != true -> ModelSetup(checkNotNull(files))
                            !keyboard.enabled -> SetupButton(R.string.open_keyboard_settings, onOpenImeSettings)
                            !keyboard.selected -> SetupButton(R.string.choose_keyboard, { showKeyboardPicker(context) })
                            else -> SetupButton(R.string.try_dictation, ::done, enabled = !finishing)
                        }
                    }
                }
            }
            if (finishFailed) Text(stringResource(R.string.setup_save_failed), color = MaterialTheme.colorScheme.error)
            FlowRow(
                Modifier.fillMaxWidth(),
                horizontalArrangement = if (back) Arrangement.SpaceBetween else Arrangement.End,
            ) {
                if (back) TextButton(onClick = ::previous) { Text(stringResource(R.string.back)) }
                TextButton(onClick = ::done, enabled = !finishing) { Text(stringResource(R.string.finish_later)) }
            }
        }
    }
}

@Composable private fun SetupButton(label: Int, onClick: () -> Unit, enabled: Boolean = true) {
    Button(onClick = onClick, enabled = enabled, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
        Text(stringResource(label))
    }
}
