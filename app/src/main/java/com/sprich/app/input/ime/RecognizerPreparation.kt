package com.sprich.app.input.ime

import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

/** One native constructor at a time bounds peak memory. A retired session cannot start another. */
internal suspend fun prepareRecognizers(
    automatic: Boolean,
    loadLid: suspend () -> Result<Unit>,
    loadCanary: suspend () -> Result<Unit>,
): Result<Unit> {
    currentCoroutineContext().ensureActive()
    if (automatic) {
        val result = loadLid()
        currentCoroutineContext().ensureActive()
        if (result.isFailure) return result
    }
    return loadCanary()
}
