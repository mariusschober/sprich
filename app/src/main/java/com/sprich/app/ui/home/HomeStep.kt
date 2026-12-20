package com.sprich.app.ui.home

import com.sprich.app.ui.setup.KeyboardState

internal enum class HomeStep { Loading, Microphone, Files, ApiKey, EnableKeyboard, SelectKeyboard, Ready }

internal fun nextHomeStep(
    configured: Boolean,
    keyboard: KeyboardState,
    modelsReady: Boolean,
    api: Boolean,
    keyAvailable: Boolean?,
): HomeStep = when {
    !configured -> HomeStep.Loading
    !keyboard.microphone -> HomeStep.Microphone
    api && keyAvailable == null -> HomeStep.Loading
    api && keyAvailable == false -> HomeStep.ApiKey
    !api && !modelsReady -> HomeStep.Files
    !keyboard.enabled -> HomeStep.EnableKeyboard
    !keyboard.selected -> HomeStep.SelectKeyboard
    else -> HomeStep.Ready
}
