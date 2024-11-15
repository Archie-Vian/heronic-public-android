package ru.axas.heronic.base.compose_items

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import ru.axas.heronic.R
import ru.axas.heronic.base.extensions.asString
import ru.axas.heronic.ui.theme.ThemeHeronic

@Composable
fun DialogYesOrNo(
    title: String,
    onYesClick: () -> Unit,
    onNoClick: () -> Unit,
) {
    Dialog(onDismissRequest = onNoClick) {
        Column(
            modifier = Modifier
                .clip(ThemeHeronic.shape.mediumAll)
                .background(ThemeHeronic.colors.backgroundSecondary)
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

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ButtonApp(
                    modifier = Modifier.weight(1f),
                    text = R.string.common_no.asString(),
                    onClick = onNoClick,
                    backgroundColor = ThemeHeronic.colors.pink20,
                    contentColor = ThemeHeronic.colors.onPink20
                )
                ButtonApp(
                    modifier = Modifier.weight(1f),
                    text = R.string.common_yes.asString(),
                    onClick = onYesClick,
                    backgroundColor = ThemeHeronic.colors.pink100,
                    contentColor = ThemeHeronic.colors.onPink100
                )
            }
        }
    }
}
