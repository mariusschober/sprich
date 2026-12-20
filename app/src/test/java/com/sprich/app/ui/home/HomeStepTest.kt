package com.sprich.app.ui.home

import com.sprich.app.ui.setup.KeyboardState
import org.junit.Assert.assertEquals
import org.junit.Test

class HomeStepTest {
    private val selected = KeyboardState(enabled = true, selected = true, microphone = true)

    @Test fun installedSpeechFilesAreRequiredBeforeSuggestingKeyboardSelection() {
        val microphoneOnly = KeyboardState(microphone = true)
        assertEquals(HomeStep.Files, nextHomeStep(true, microphoneOnly, false, false, null))
        assertEquals(HomeStep.EnableKeyboard, nextHomeStep(true, microphoneOnly, true, false, null))
        val enabled = microphoneOnly.copy(enabled = true)
        assertEquals(HomeStep.SelectKeyboard, nextHomeStep(true, enabled, true, false, null))
        assertEquals(HomeStep.Ready, nextHomeStep(true, selected, true, false, null))
    }

    @Test fun aSelectedKeyboardDoesNotBypassARequiredPermissionOrModel() {
        assertEquals(HomeStep.Loading, nextHomeStep(false, selected, true, false, null))
        assertEquals(HomeStep.Microphone, nextHomeStep(true, selected.copy(microphone = false), true, false, null))
        assertEquals(HomeStep.Files, nextHomeStep(true, selected, false, false, null))
    }

    @Test fun theApiPathWaitsForItsOwnCredentialRatherThanSpeechFiles() {
        assertEquals(HomeStep.Loading, nextHomeStep(true, selected, true, true, null))
        assertEquals(HomeStep.ApiKey, nextHomeStep(true, selected, true, true, false))
        assertEquals(HomeStep.Ready, nextHomeStep(true, selected, false, true, true))
    }
}
