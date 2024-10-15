package ru.axas.heronic.base.compose_items

import androidx.annotation.DrawableRes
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.axas.heronic.R
import ru.axas.heronic.base.extensions.clickableRipple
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
                    color = ThemeHeronic.colors.topBarIconBackground,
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
                        color = ThemeHeronic.colors.topBarIconBackground,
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
    onBackClick: () -> Unit = {},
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
                onClick = onBackClick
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
                        color = ThemeHeronic.colors.topBarIconBackground,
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

@Composable
fun CommonTopBar(
    modifier: Modifier = Modifier,
    textTitle: String = "",
    textStyle: TextStyle = ThemeHeronic.typography.titleSmall,
    textAlign: TextAlign = TextAlign.Start,
    @DrawableRes leftIconId: Int? = null,
    @DrawableRes rightIconId: Int? = null,
    onLeftClick: () -> Unit = {},
    onRightClick: () -> Unit = {},
    leftIconBackground: Color = ThemeHeronic.colors.topBarIconBackground,
    rightIconBackground: Color = ThemeHeronic.colors.topBarIconBackground,
    contentColor: Color = ThemeHeronic.colors.onPrimary,
    containerColor: Color = ThemeHeronic.colors.primary,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(dimensionResource(R.dimen.top_panel_height))
            .background(containerColor)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        leftIconId?.let {
            Icon(
                modifier = Modifier
                    .clip(shape = CircleShape)
                    .background(color = leftIconBackground)
                    .clickableRipple(onClick = onLeftClick)
                    .padding(8.dp),
                painter = painterResource(it),
                contentDescription = "Left icon click",
                tint = ThemeHeronic.colors.onPrimary
            )
        }

        Text(
            modifier = Modifier.weight(1f),
            textAlign = textAlign,
            color = contentColor,
            style = textStyle,
            text = textTitle
        )

        rightIconId?.let {
            Icon(
                modifier = Modifier
                    .clip(shape = CircleShape)
                    .background(color = rightIconBackground)
                    .clickableRipple(onClick = onRightClick)
                    .padding(8.dp),
                painter = painterResource(it),
                contentDescription = "Right icon click",
                tint = ThemeHeronic.colors.onPrimary
            )
        }
    }
}

@Composable
fun CommonTopBar(
    modifier: Modifier = Modifier,
    textTitle: String = "",
    textStyle: TextStyle = ThemeHeronic.typography.titleSmall,
    textAlign: TextAlign = TextAlign.Start,
    leftContent: (@Composable () -> Unit)? = null,
    rightContent: (@Composable () -> Unit)? = null,
    contentColor: Color = ThemeHeronic.colors.onPrimary,
    containerColor: Color = ThemeHeronic.colors.primary,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(dimensionResource(R.dimen.top_panel_height))
            .background(containerColor)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        leftContent?.invoke()

        Text(
            modifier = Modifier.weight(1f),
            textAlign = textAlign,
            color = contentColor,
            style = textStyle,
            text = textTitle
        )

        rightContent?.invoke()
    }
}

@Preview
@Composable
private fun CommonTopBarPreview() {
    CommonTopBar(
        textTitle = "Title text",
        leftIconId = R.drawable.ic_cross,
        rightIconId = R.drawable.ic_share,
        onLeftClick = {},
        onRightClick = {}
    )
}