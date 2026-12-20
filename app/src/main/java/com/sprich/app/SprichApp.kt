package com.sprich.app

import android.app.Application
import android.os.StrictMode
import com.sprich.app.models.manager.ModelManager
import com.sprich.app.speech.canary.CanaryEngine
import com.sprich.app.diagnostics.Diagnostics
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.update
import com.sprich.app.storage.RecoveryDraftStore

class SprichApp : Application() {
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    // Benchmark-only owner. Production IMEs own and retire their own recognizers.
    val fastEngine: CanaryEngine by lazy { CanaryEngine(this, ModelManager(this)) }
    /**
     * U03: process-wide recovery draft (in-memory, 16,384 chars, 120 s TTL —
     * see RecoveryDraftStore). Owned here so the IME (saves on failed commit)
     * and Home (review/discard card) share it; cleared on screen lock.
     * [recoveryRevision] bumps on every save/consume/discard for Compose.
     */
    val recoveryDrafts = RecoveryDraftStore(clockMs = android.os.SystemClock::elapsedRealtime)
    val recoveryRevision = kotlinx.coroutines.flow.MutableStateFlow(0L)
    private var expiry: Job? = null
    fun noteRecoveryChanged() { recoveryRevision.update { it + 1 } }

    @Synchronized fun saveRecovery(text: String) {
        if (!getSystemService(android.os.PowerManager::class.java).isInteractive ||
            getSystemService(android.app.KeyguardManager::class.java).isDeviceLocked) return
        if (!recoveryDrafts.save(text)) return
        noteRecoveryChanged()
        expiry?.cancel()
        expiry = applicationScope.launch {
            delay(RecoveryDraftStore.TTL_MS)
            // Peek checks the current draft's timestamp, even if a newer save raced this job.
            if (recoveryDrafts.peek() == null) noteRecoveryChanged()
        }
    }

    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) {
            StrictMode.setThreadPolicy(StrictMode.ThreadPolicy.Builder().detectAll().penaltyLog().build())
            StrictMode.setVmPolicy(StrictMode.VmPolicy.Builder().detectLeakedClosableObjects().penaltyLog().build())
        }
        // Drafts can outlive an IME instance, so lock handling belongs to the application.
        androidx.core.content.ContextCompat.registerReceiver(this, object : android.content.BroadcastReceiver() {
            override fun onReceive(context: android.content.Context?, intent: android.content.Intent?) {
                recoveryDrafts.onLock()
                noteRecoveryChanged()
            }
        }, android.content.IntentFilter(android.content.Intent.ACTION_SCREEN_OFF),
            androidx.core.content.ContextCompat.RECEIVER_NOT_EXPORTED)
        ModelManager(this) // One process-wide asynchronous install verification.
        applicationScope.launch {
            try {
                com.sprich.app.storage.LegacyApiCredentialMigrator.migrateIfNeeded(
                    com.sprich.app.storage.Preferences(this@SprichApp),
                    com.sprich.app.storage.ApiSecretStore(this@SprichApp),
                )
            } catch (e: Exception) {
                android.util.Log.w("SprichApp", "legacy credential cleanup failed", e)
            }
        }
        applicationScope.launch { Diagnostics.capturePreviousExit(this@SprichApp) }
        // Global crash breadcrumb — local only, no network
        val prev = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { t, e ->
            try {
                val f = java.io.File(filesDir, "diagnostics/crash.log")
                f.parentFile?.mkdirs()
                f.writeText("crash ${System.currentTimeMillis()} thread=${t.name} ${e.javaClass.name}\n${e.stackTrace.take(24).joinToString("\n")}")
            } catch (_: Exception) {}
            prev?.uncaughtException(t, e)
        }
    }

    override fun onTerminate() {
        applicationScope.cancel()
        super.onTerminate()
    }
}
