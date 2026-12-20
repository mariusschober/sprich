package com.sprich.app.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sprich.app.BuildConfig
import com.sprich.app.R
import com.sprich.app.SprichApp
import com.sprich.app.speech.TranscriptionMode
import com.sprich.app.speech.api.SpeechLanguage
import com.sprich.app.speech.refinement.RefinementMode
import com.sprich.app.storage.ApiSecretStore
import com.sprich.app.storage.Preferences
import com.sprich.app.ui.setup.*
import com.sprich.app.ui.theme.VoiceMark

@Composable fun HomeScreen(onSettings: () -> Unit, onBenchmarkTap: () -> Unit, onVoiceApi: () -> Unit = onSettings) {
    val context = LocalContext.current
    val app = context.applicationContext as SprichApp
    val prefs = remember(app) { Preferences(app) }
    val config by prefs.runtimeConfigSnapshot.collectAsStateWithLifecycle(initialValue = null)
    val language = config?.speechLanguage
    val api = config?.transcriptionMode == TranscriptionMode.API_PRIMARY
    val files = if (config != null && !api) rememberSpeechFiles(language !is SpeechLanguage.Fixed) else null
    val keyAvailable = if (api) {
        val provider = config!!.sttProviderId
        val endpoint = config!!.sttBaseUrl
        val ref = config!!.sttCredentialRef
        // Reset availability synchronously when the credential changes. Bound loads run on IO.
        key(provider, endpoint, ref) {
            produceState<Boolean?>(initialValue = null) {
                value = !ApiSecretStore(app).loadBoundSecret(ref, provider, endpoint).isNullOrBlank()
            }.value
        }
    } else null
    val keyboard = rememberKeyboardMonitor()
    val step = nextHomeStep(config != null, keyboard.state, files?.ready == true, api, keyAvailable)
    val cleanup = config?.refinementMode?.let { it != RefinementMode.OFF } == true
    val colors = MaterialTheme.colorScheme
    // Practice text stays in memory and keeps its cursor position during recovery insertion.
    var trial by remember { mutableStateOf(TextFieldValue("")) }
    val recoveryRev by app.recoveryRevision.collectAsStateWithLifecycle()
    val recoveryDraft = remember(recoveryRev) { app.recoveryDrafts.peek() }

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier.widthIn(max = 480.dp).fillMaxHeight().fillMaxWidth()
                .imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                VoiceMark(Modifier.size(36.dp))
                Text(
                    stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f).padding(start = 4.dp),
                )
                IconButton(onClick = onSettings) {
                    Icon(Icons.Rounded.Settings, contentDescription = stringResource(R.string.settings))
                }
            }

            val title = when (step) {
                HomeStep.Loading -> R.string.setup_loading
                HomeStep.Microphone -> R.string.microphone_title
                HomeStep.Files -> R.string.setup_offline
                HomeStep.ApiKey -> R.string.api_check_key
                HomeStep.EnableKeyboard -> R.string.enable_keyboard
                HomeStep.SelectKeyboard -> R.string.choose_keyboard
                HomeStep.Ready -> R.string.home_ready
            }
            val description = when (step) {
                HomeStep.Microphone -> R.string.microphone_description
                HomeStep.Files -> if (files?.automatic == true) R.string.offline_files_description else null
                HomeStep.EnableKeyboard -> R.string.keyboard_description
                HomeStep.SelectKeyboard -> R.string.select_keyboard_description
                else -> null
            }
            FlowHeading(stringResource(title), description?.let { stringResource(it) })

            when (step) {
                HomeStep.Loading -> LinearProgressIndicator(Modifier.fillMaxWidth())
                HomeStep.Microphone -> MicrophoneAccess(keyboard::refresh)
                HomeStep.Files -> checkNotNull(files).let { ModelSetup(it, showDescription = !it.automatic) }
                HomeStep.ApiKey -> Button(onClick = onVoiceApi, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.open_voice_settings))
                }
                HomeStep.EnableKeyboard -> {
                    Text(stringResource(R.string.keyboard_warning), style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                    Button(onClick = { openKeyboardSettings(context) }, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.open_keyboard_settings))
                    }
                }
                HomeStep.SelectKeyboard -> Button(onClick = { showKeyboardPicker(context) }, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.switch_keyboard))
                }
                HomeStep.Ready -> {
                    val path = when {
                        api && cleanup -> R.string.path_api_cleanup
                        api -> R.string.path_api
                        cleanup -> R.string.path_local_cleanup
                        else -> R.string.path_local
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(stringResource(path), style = MaterialTheme.typography.labelLarge, color = colors.onSurfaceVariant)
                        if (!api && language is SpeechLanguage.Auto) {
                            Text(stringResource(R.string.automatic_languages), style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                        } else if (language is SpeechLanguage.Fixed) {
                            val label = when (language.tag) {
                                "de" -> stringResource(R.string.ime_subtype_de)
                                "en" -> stringResource(R.string.ime_subtype_en)
                                "es" -> stringResource(R.string.ime_subtype_es)
                                "fr" -> stringResource(R.string.ime_subtype_fr)
                                else -> language.tag
                            }
                            Text(label, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                        }
                    }
                    PracticeCard(trial, onChange = { trial = it }, instant = config?.instantMode == true)
                }
            }

            recoveryDraft?.let { draft ->
                RecoveryCard(
                    draft,
                    canInsert = step == HomeStep.Ready,
                    onInsert = {
                        // This callback exists only alongside the enabled non-password practice field.
                        if (step == HomeStep.Ready) {
                            app.recoveryDrafts.consume()?.let { trial = insertRecoveryDraft(trial, it) }
                            app.noteRecoveryChanged()
                        }
                    },
                    onDiscard = {
                        app.recoveryDrafts.discard()
                        app.noteRecoveryChanged()
                    },
                )
            }
            if (step == HomeStep.Ready) {
                var showGestures by rememberSaveable { mutableStateOf(false) }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = { showGestures = !showGestures }, modifier = Modifier.weight(1f)) {
                        Text(stringResource(if (showGestures) R.string.hide_gesture_help else R.string.bar_gestures))
                    }
                    TextButton(onClick = { showKeyboardPicker(context) }, modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.switch_keyboard))
                    }
                }
                if (showGestures) Text(stringResource(R.string.gesture_help), style = MaterialTheme.typography.bodyMedium)
            }
            if (BuildConfig.ENABLE_BENCHMARK) TextButton(onClick = onBenchmarkTap) { Text(stringResource(R.string.debug_tools)) }
        }
    }
}

@Composable private fun PracticeCard(value: TextFieldValue, onChange: (TextFieldValue) -> Unit, instant: Boolean) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = colors.surfaceContainerHigh,
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                stringResource(R.string.try_dictation),
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                stringResource(if (instant) R.string.dictation_help_instant else R.string.dictation_help_manual),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
            )
            OutlinedTextField(
                value = value,
                onValueChange = onChange,
                label = { Text(stringResource(R.string.practice_field)) },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                maxLines = 6,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = colors.surfaceContainerLowest,
                    unfocusedContainerColor = colors.surfaceContainerLowest,
                ),
            )
        }
    }
}

@Composable private fun RecoveryCard(draft: String, canInsert: Boolean, onInsert: () -> Unit, onDiscard: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                stringResource(R.string.recovery_title),
                modifier = Modifier.semantics {
                    heading()
                    liveRegion = LiveRegionMode.Polite
                 },
                style = MaterialTheme.typography.titleMedium,
            )
            Text(draft, style = MaterialTheme.typography.bodyMedium, maxLines = 4, overflow = TextOverflow.Ellipsis)
            if (!canInsert) Text(
                stringResource(R.string.recovery_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
            )
            if (canInsert) Button(onClick = onInsert, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.recovery_insert)) }
            TextButton(onClick = onDiscard) { Text(stringResource(R.string.recovery_discard)) }
        }
    }
}
