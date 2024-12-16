package ru.axas.heronic.base.compose_items.utils

import androidx.activity.OnBackPressedCallback
import androidx.activity.OnBackPressedDispatcher
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import ru.axas.heronic.R
import ru.axas.heronic.base.compose_items.DialogExitOrNo
import ru.axas.heronic.base.extensions.asString
import ru.axas.heronic.base.extensions.rememberState

@Composable
fun BackPressHandler(
    backPressedDispatcher: OnBackPressedDispatcher? = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher,
    onBackPressed: () -> Unit
) {
    var countRestart by rememberState { 0 }
    val currentOnBackPressed by rememberUpdatedState(onBackPressed)
    val backCallback = remember {
        object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                currentOnBackPressed()
            }
        }
    }
    LifeScreen(onResume = { countRestart++ })
    DisposableEffect(
        key1 = backPressedDispatcher,
        key2 = countRestart,
        effect = {
            backPressedDispatcher?.addCallback(backCallback)
            onDispose {
                backCallback.remove()
            }
        }
    )
}

@Composable
fun BackPressExit() {
    val exitCheck = remember { mutableStateOf(false) }
    BackPressHandler { exitCheck.value = true }
    if (exitCheck.value) {
        DialogExitOrNo(title = R.string.common_text_exit.asString()) {
            exitCheck.value = false
        }
    }
}

