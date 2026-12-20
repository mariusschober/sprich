package com.sprich.app

import com.sprich.app.input.ime.prepareRecognizers
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test

class RecognizerPreparationTest {
    @Test fun automaticLoadsInOrderAndFixedSkipsLanguageDetection() = runBlocking {
        for (auto in listOf(false, true)) {
            val calls = mutableListOf<String>()
            val result = prepareRecognizers(auto, { calls.add("lid"); Result.success(Unit) },
                { calls.add("canary"); Result.success(Unit) })
            assertTrue(result.isSuccess)
            assertEquals(if (auto) listOf("lid", "canary") else listOf("canary"), calls)
        }
    }

    @Test fun failureDoesNotStartSecondModel() = runBlocking {
        val failed = prepareRecognizers(true, { Result.failure(IllegalStateException()) }, { error("unexpected load") })
        assertTrue(failed.isFailure)
    }

    @Test fun retiredSessionDoesNotResumeWarmupAfterNativeCall() = runBlocking {
        var started = false
        var attempted = false
        val job = launch {
            prepareRecognizers(true, { started = true; cancel(); Result.success(Unit) },
                { attempted = true; Result.success(Unit) })
        }
        job.join()
        assertTrue(started && job.isCancelled)
        assertFalse(attempted)
    }
}
