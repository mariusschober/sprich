package com.sprich.app.ui.setup

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.database.ContentObserver
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.sprich.app.R
import com.sprich.app.models.download.DownloadManager
import com.sprich.app.models.manager.ModelManager
import com.sprich.app.models.manager.ModelStatus
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

internal data class KeyboardState(val enabled: Boolean = false, val selected: Boolean = false, val microphone: Boolean = false)

internal class KeyboardMonitor(private val context: Context) {
    var state by mutableStateOf(read())
        private set

    private fun read(): KeyboardState {
        val imm = context.getSystemService(InputMethodManager::class.java)
        val selected = ComponentName.unflattenFromString(
            Settings.Secure.getString(context.contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD).orEmpty(),
        )
        return KeyboardState(
            enabled = imm.enabledInputMethodList.any { it.packageName == context.packageName },
            selected = selected?.packageName == context.packageName,
            microphone = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED,
        )
    }

    fun refresh() { state = read() }
}

/** Android settings and permission state can change while the activity stays alive. */
@Composable internal fun rememberKeyboardMonitor(): KeyboardMonitor {
    val context = LocalContext.current.applicationContext
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val monitor = remember(context) { KeyboardMonitor(context) }
    DisposableEffect(context, lifecycle, monitor) {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) { monitor.refresh() }
        }
        val listener = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) monitor.refresh()
        }
        lifecycle.addObserver(listener)
        listOf(Settings.Secure.DEFAULT_INPUT_METHOD, Settings.Secure.ENABLED_INPUT_METHODS).forEach {
            context.contentResolver.registerContentObserver(Settings.Secure.getUriFor(it), false, observer)
        }
        onDispose {
            lifecycle.removeObserver(listener)
            context.contentResolver.unregisterContentObserver(observer)
        }
    }
    return monitor
}

internal fun showKeyboardPicker(context: Context) = context.getSystemService(InputMethodManager::class.java).showInputMethodPicker()
internal fun openKeyboardSettings(context: Context) {
    try {
        context.startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
    } catch (_: android.content.ActivityNotFoundException) {
        showKeyboardPicker(context)
    }
}
internal fun openAppSettings(context: Context) { context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))) }

@Composable internal fun MicrophoneAccess(onGranted: () -> Unit = {}) {
    val context = LocalContext.current
    var denied by rememberSaveable { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        denied = !granted
        if (granted) onGranted()
    }
    Button(onClick = { launcher.launch(Manifest.permission.RECORD_AUDIO) }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.allow_microphone)) }
    if (denied) {
        Text(stringResource(R.string.microphone_help), style = MaterialTheme.typography.bodyMedium)
        TextButton(onClick = { openAppSettings(context) }) { Text(stringResource(R.string.open_app_settings)) }
    }
}

internal class SpeechFiles(
    val manager: ModelManager,
    val automatic: Boolean,
    accurate: ModelStatus,
    languageDetection: ModelStatus,
    val checking: Boolean,
) {
    val states = if (automatic) listOf(languageDetection, accurate) else listOf(accurate)
    val ids = if (automatic) listOf("lid", "accurate") else listOf("accurate")
    val ready = states.all { it is ModelStatus.Ready }
}

@Composable internal fun rememberSpeechFiles(automatic: Boolean): SpeechFiles {
    val context = LocalContext.current.applicationContext
    val manager = remember(context) { ModelManager(context) }
    val accurate by manager.canaryStatus.collectAsStateWithLifecycle()
    val lid = if (automatic) manager.lidStatus.collectAsStateWithLifecycle().value else ModelStatus.NotDownloaded
    val initialCheckComplete by produceState(false, manager) {
        manager.awaitInitialRefresh()
        value = true
    }
    val checking = !initialCheckComplete && (accurate !is ModelStatus.Ready || (automatic && lid !is ModelStatus.Ready))
    return remember(manager, automatic, accurate, lid, checking) { SpeechFiles(manager, automatic, accurate, lid, checking) }
}

@Composable internal fun ModelSetup(automatic: Boolean) = ModelSetup(rememberSpeechFiles(automatic))

@Composable internal fun ModelSetup(files: SpeechFiles, showDescription: Boolean = true) {
    val context = LocalContext.current
    val downloader = remember(files.manager) { DownloadManager(context, files.manager) }
    val scope = rememberCoroutineScope()
    val automatic = files.automatic
    val states = files.states
    val ids = files.ids
    val ready = files.ready
    val busy = states.any { it is ModelStatus.Downloading || it is ModelStatus.Verifying }
    val failed = states.filterIsInstance<ModelStatus.Failed>().firstOrNull()
    val missingIds = ids.filterIndexed { index, _ -> states[index] !is ModelStatus.Ready }
    val total = remember(files.manager, missingIds) {
        files.manager.getManifest().models.filter { it.id in missingIds }.sumOf { it.sizeBytes }
    }
    Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (showDescription) {
                Text(stringResource(if (automatic) R.string.automatic else R.string.accurate), style = MaterialTheme.typography.titleMedium)
                if (!ready) Text(stringResource(if (automatic) R.string.automatic_description else R.string.accurate_description), style = MaterialTheme.typography.bodyMedium)
            }
            when {
                ready -> Text(stringResource(R.string.ready_offline), style = MaterialTheme.typography.labelLarge)
                files.checking && states.none { it is ModelStatus.Downloading } -> {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    Text(stringResource(R.string.checking_speech_files))
                }
                busy -> {
                    val downloading = states.filterIsInstance<ModelStatus.Downloading>().firstOrNull()
                    if (downloading != null) {
                        val index = states.indexOf(downloading)
                        Text(stringResource(R.string.download_part, index + 1, states.size))
                        LinearProgressIndicator(progress = { downloading.progress }, modifier = Modifier.fillMaxWidth())
                        Text(stringResource(R.string.download_bytes,
                            android.text.format.Formatter.formatShortFileSize(context, downloading.bytes),
                            android.text.format.Formatter.formatShortFileSize(context, downloading.total)), style = MaterialTheme.typography.bodySmall)
                    } else {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        Text(stringResource(R.string.checking_download))
                    }
                    TextButton(onClick = { if (automatic) downloader.cancelModel("automatic")
                        ids.forEach(downloader::cancelModel) }) { Text(stringResource(R.string.cancel_download)) }
                }
                else -> {
                    if (failed != null) Text(failed.error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                    Text(stringResource(R.string.download_size, android.text.format.Formatter.formatShortFileSize(context, total)), style = MaterialTheme.typography.bodySmall)
                    Button(onClick = {
                        scope.launch {
                            try { if (automatic) downloader.downloadAutomatic() else downloader.downloadCanary() }
                            catch (cancelled: CancellationException) { throw cancelled }
                            catch (_: Exception) { /* ModelStatus carries the actionable error. */ }
                        }
                    }, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(if (failed != null) R.string.retry_download else if (automatic) R.string.setup_automatic else R.string.setup_accurate))
                    }
                }
            }
        }
    }
}

@Composable internal fun FlowHeading(title: String, description: String? = null) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, modifier = Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineMedium)
        if (description != null) {
            Text(description, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
