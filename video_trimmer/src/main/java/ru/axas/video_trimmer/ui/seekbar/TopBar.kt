package ru.axas.video_trimmer.ui.seekbar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.axas.video_trimmer.R
import ru.axas.video_trimmer.ui.theme.ThemeHeronic

fun Modifier.clickableRipple(onClick: () -> Unit) = composed {
    this.clickable(
        onClick = onClick,
        interactionSource = remember { MutableInteractionSource() },
        indication = rememberRipple()
    )
}

@Preview
@Composable
fun TopPanelBackWithDone(
    modifier: Modifier = Modifier,
    titleText: String = "",
    onClickBack: () -> Unit = {},
    onClickDone: () -> Unit = {},
    contentColor: Color = ThemeHeronic.colors.onPrimary,
    containerColor: Color = ThemeHeronic.colors.primary,
    textStyle: TextStyle = ThemeHeronic.typography.titleSmall,
    textAlign: TextAlign = TextAlign.Start
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(dimensionResource(R.dimen.top_panel_height))
            .background(containerColor)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                modifier = Modifier
                    .background(
                        color = ThemeHeronic.colors.arrowIconBackground,
                        shape = CircleShape
                    )
                    .clip(CircleShape)
                    .rotate(180f)
                    .clickableRipple(onClickBack)
                    .padding(8.dp),
                painter = painterResource(R.drawable.ic_arrow),
                contentDescription = "Click back",
                tint = ThemeHeronic.colors.onPrimary
            )

            Text(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = dimensionResource(R.dimen.default_padding)),
                textAlign = textAlign,
                color = contentColor,
                style = textStyle,
                text = titleText
            )

            Icon(
                modifier = Modifier
                    .background(
                        color = ThemeHeronic.colors.arrowIconBackground,
                        shape = CircleShape
                    )
                    .clip(CircleShape)
                    .clickableRipple(onClickDone)
                    .padding(8.dp),
                painter = painterResource(R.drawable.ic_done),
                contentDescription = "Click done",
                tint = ThemeHeronic.colors.onPrimary
            )
        }
    }
}

fun setTopBar(
    composeView: ComposeView,
    title: String,
    onClickBack: () -> Unit,
    onClickDone: () -> Unit
): ComposeView {
    return composeView.apply {
        setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        setContent {
            TopPanelBackWithDone(
                titleText = title,
                onClickBack = onClickBack,
                onClickDone = onClickDone
            )
        }
    }
}