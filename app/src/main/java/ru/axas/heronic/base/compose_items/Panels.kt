package ru.axas.heronic.base.compose_items

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ru.axas.heronic.R
import ru.axas.heronic.ui.theme.ThemeHeronic


@Composable
fun TopPanelBack(
    modifier: Modifier = Modifier,
    text: String = "",
    onClick: () -> Unit = { },
    contentColor: Color = ThemeHeronic.colors.onPrimary,
    containerColor: Color = ThemeHeronic.colors.primary,
    textStyle: TextStyle = ThemeHeronic.typography.titleSmall,
    textAlign: TextAlign = TextAlign.Start
) {
    val interactionSource = remember { MutableInteractionSource() }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(dimensionResource(R.dimen.top_panel_height))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .background(containerColor)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            modifier = Modifier
                .background(
                    color = ThemeHeronic.colors.arrowIconBackground,
                    shape = CircleShape
                )
                .padding(8.dp)
                .rotate(180f),
            painter = painterResource(R.drawable.ic_arrow),
            contentDescription = "Click back",
            tint = ThemeHeronic.colors.onPrimary
        )

        Text(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.CenterVertically)
                .padding(horizontal = dimensionResource(R.dimen.default_padding)),
            textAlign = textAlign,
            color = contentColor,
            style = textStyle,
            text = text
        )
    }
}

@Composable
fun TopPanelBackWithReset(
    modifier: Modifier = Modifier,
    titleText: String = "",
    resetText: String = stringResource(R.string.button_filters_reset),
    onClickBack: () -> Unit = {},
    onClickReset: () -> Unit = {},
    contentColor: Color = ThemeHeronic.colors.onPrimary,
    containerColor: Color = ThemeHeronic.colors.primary,
    textStyle: TextStyle = ThemeHeronic.typography.titleSmall,
    textAlign: TextAlign = TextAlign.Start
) {
    val interactionSource = remember { MutableInteractionSource() }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(dimensionResource(R.dimen.top_panel_height))
            .background(containerColor),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClickBack
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                modifier = Modifier
                    .background(
                        color = ThemeHeronic.colors.arrowIconBackground,
                        shape = CircleShape
                    )
                    .padding(8.dp)
                    .rotate(180f),
                painter = painterResource(R.drawable.ic_arrow),
                contentDescription = "Click back",
                tint = ThemeHeronic.colors.onPrimary
            )

            Text(
                modifier = Modifier
                    .align(Alignment.CenterVertically)
                    .padding(horizontal = dimensionResource(R.dimen.default_padding)),
                textAlign = textAlign,
                color = contentColor,
                style = textStyle,
                text = titleText
            )
        }

        Text(
            modifier = Modifier
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClickReset
                ),
            text = resetText,
            color = ThemeHeronic.colors.secondary,
            style = ThemeHeronic.typography.titleSmall
        )
    }
}


@Composable
fun TopPanelWithDrop(
    modifier: Modifier = Modifier,
    containerColor: Color = ThemeHeronic.colors.primary,
    onClickBack: () -> Unit = {},
    content: @Composable() (RowScope.() -> Unit),
) {
    val interactionSource = remember { MutableInteractionSource() }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(dimensionResource(R.dimen.top_panel_height))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClickBack
            )
            .background(containerColor)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            modifier = Modifier
                .size(dimensionResource(R.dimen.profile_top_panel_button_size))
                .clip(CircleShape)
                .background(ThemeHeronic.colors.onPrimary.copy(alpha = .05f))
        ) {
            Icon(
                modifier = Modifier
                    .background(
                        color = ThemeHeronic.colors.arrowIconBackground,
                        shape = CircleShape
                    )
                    .padding(8.dp)
                    .rotate(180f),
                painter = painterResource(R.drawable.ic_arrow),
                contentDescription = "Click back",
                tint = ThemeHeronic.colors.onPrimary
            )
        }

        content.invoke(this)
    }
}