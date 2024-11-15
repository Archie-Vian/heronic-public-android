package ru.axas.heronic.base.compose_items.utils

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalUriHandler

@Composable
fun rememberOpenIntentUrl(onError: (String) -> Unit = {}): (String?, String) -> Boolean {
    val uriHandler = LocalUriHandler.current
    return { intentName, uri ->
        try {
            uriHandler.openUri(intentName.orEmpty() + uri)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            onError.invoke(uri)
            false
        }
    }
}