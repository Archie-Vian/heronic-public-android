package ru.axas.heronic.base.compose_items

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.window.Dialog
import ru.axas.heronic.R
import ru.axas.heronic.ui.theme.ThemeHeronic

@Preview
@Composable
fun DialogExitOrNo(
    title: String = "",
    anotherWay: (() -> Unit)? = null,
    onDismiss: () -> Unit = {},
) {
    val activity = (LocalContext.current as? Activity)
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .clip(ThemeHeronic.shape.mediumAll)
                .background(ThemeHeronic.colors.backgroundPrimary)
                .padding(dimensionResource(R.dimen.default_padding))
        ) {
            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = dimensionResource(R.dimen.default_padding)),
                textAlign = TextAlign.Center,
                text = title,
                style = ThemeHeronic.typography.titleLarge,
                color = ThemeHeronic.colors.textPrimary
            )

            Row(modifier = Modifier.fillMaxWidth()) {
                TextButton(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    onClick = onDismiss
                ) {
                    Text(text = "Нет")
                }

                Box(modifier = Modifier.size(dimensionResource(R.dimen.default_padding)))

                TextButton(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    onClick = { anotherWay?.invoke() ?: run { activity?.finish() } }
                ) {
                    Text(text = "Да")
                }
            }
        }
    }
}
