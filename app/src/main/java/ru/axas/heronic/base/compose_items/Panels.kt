package ru.axas.heronic.base.compose_items

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import ru.axas.heronic.R
import ru.axas.heronic.base.extensions.clickableNoRipple
import ru.axas.heronic.base.extensions.clickableRipple
import ru.axas.heronic.ui.theme.AppTheme

@Composable
fun TopPanelBack(
    modifier: Modifier = Modifier,
    text: String = "",
    onBackClick: () -> Unit = { },
    contentColor: Color = AppTheme.colors.textPrimary,
    containerColor: Color = AppTheme.colors.backgroundPrimary,
    textStyle: TextStyle = AppTheme.typography.titleSmall,
    textAlign: TextAlign = TextAlign.Start
) {
    Row(
        modifier = modifier
            .statusBarsPadding()
            .fillMaxWidth()
            .height(dimensionResource(R.dimen.top_panel_height))
            .background(containerColor)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            modifier = Modifier
                .clip(CircleShape)
                .background(AppTheme.colors.topIconBackground)
                .rotate(180f)
                .clickableRipple(onClick = onBackClick)
                .padding(8.dp),
            painter = painterResource(R.drawable.ic_arrow),
            contentDescription = "Click back",
            tint = AppTheme.colors.topIconTint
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
    resetText: String = stringResource(R.string.common_reset),
    onBackClick: () -> Unit = {},
    onResetClick: () -> Unit = {},
    contentColor: Color = AppTheme.colors.textPrimary,
    containerColor: Color = AppTheme.colors.backgroundPrimary,
    textStyle: TextStyle = AppTheme.typography.titleSmall,
    textAlign: TextAlign = TextAlign.Start
) {
    Row(
        modifier = modifier
            .statusBarsPadding()
            .fillMaxWidth()
            .height(dimensionResource(R.dimen.top_panel_height))
            .background(containerColor),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(AppTheme.colors.topIconBackground)
                    .rotate(180f)
                    .clickableRipple(onClick = onBackClick)
                    .padding(8.dp),
                painter = painterResource(R.drawable.ic_arrow),
                contentDescription = "Click back",
                tint = AppTheme.colors.topIconTint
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
                .clip(CircleShape)
                .clickableRipple(onClick = onResetClick)
                .padding(4.dp),
            text = resetText,
            color = AppTheme.colors.pink100,
            style = AppTheme.typography.titleSmall
        )
    }
}

//@Composable
//fun TopPanelWithDrop(
//    modifier: Modifier = Modifier,
//    containerColor: Color = ThemeHeronic.colors.backgroundPrimary,
//    onBackClick: () -> Unit = {},
//    content: @Composable() (RowScope.() -> Unit),
//) {
//    val interactionSource = remember { MutableInteractionSource() }
//
//    Row(
//        modifier = modifier
//            .fillMaxWidth()
//            .height(dimensionResource(R.dimen.top_panel_height))
//            .clickable(
//                interactionSource = interactionSource,
//                indication = null,
//                onClick = onBackClick
//            )
//            .background(containerColor)
//            .padding(horizontal = 16.dp),
//        verticalAlignment = Alignment.CenterVertically,
//        horizontalArrangement = Arrangement.SpaceBetween
//    ) {
//        Box(
//            modifier = Modifier
//                .size(dimensionResource(R.dimen.profile_top_panel_button_size))
//                .clip(CircleShape)
//                .background(ThemeHeronic.colors.textPrimary.copy(alpha = .05f))
//        ) {
//            Icon(
//                modifier = Modifier
//                    .background(
//                        color = ThemeHeronic.colors.topIconBackground,
//                        shape = CircleShape
//                    )
//                    .padding(8.dp)
//                    .rotate(180f),
//                painter = painterResource(R.drawable.ic_arrow),
//                contentDescription = "Click back",
//                tint = ThemeHeronic.colors.textPrimary
//            )
//        }
//
//        content.invoke(this)
//    }
//}

@Stable
class CustomScrollBehavior(
    private val maxHeightPx: Float
) : NestedScrollConnection {

    var offsetPx by mutableStateOf(0f)
        private set

    override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
        if (source == NestedScrollSource.Drag) {
            val delta = available.y
            val newOffset = offsetPx - delta
            offsetPx = newOffset.coerceIn(0f, maxHeightPx)
            val consumed = offsetPx - newOffset
            return Offset(0f, -consumed)
        }
        return Offset.Zero
    }

    override fun onPostScroll(
        consumed: Offset,
        available: Offset,
        source: NestedScrollSource
    ) = Offset.Zero
}


@Composable
fun CommonTopBar(
    modifier: Modifier = Modifier,
    textTitle: String = "",
    textStyle: TextStyle = AppTheme.typography.titleSmall,
    textAlign: TextAlign = TextAlign.Start,
    @DrawableRes leftIconId: Int? = null,
    @DrawableRes rightIconId: Int? = null,
    onLeftClick: () -> Unit = {},
    onRightClick: () -> Unit = {},
    leftIconBackground: Color = AppTheme.colors.topIconBackground,
    rightIconBackground: Color = AppTheme.colors.topIconBackground,
    leftIconTint: Color = AppTheme.colors.topIconTint,
    rightIconTint: Color = AppTheme.colors.topIconTint,
    leftIconModifier: Modifier = Modifier,
    rightIconModifier: Modifier = Modifier,
    contentColor: Color = AppTheme.colors.textPrimary,
    containerColor: Color = AppTheme.colors.backgroundPrimary
) {
    Row(
        modifier = modifier
            .statusBarsPadding()
            .fillMaxWidth()
            .height(dimensionResource(R.dimen.top_panel_height))
            .background(containerColor)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        leftIconId?.let {
            Icon(
                modifier = leftIconModifier
                    .clip(shape = CircleShape)
                    .background(color = leftIconBackground)
                    .clickableRipple(onClick = onLeftClick)
                    .padding(8.dp)
                    .size(24.dp),
                painter = painterResource(it),
                contentDescription = "Left icon click",
                tint = leftIconTint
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
                modifier = rightIconModifier
                    .clip(shape = CircleShape)
                    .background(color = rightIconBackground)
                    .clickableRipple(onClick = onRightClick)
                    .padding(8.dp)
                    .size(24.dp),
                painter = painterResource(it),
                contentDescription = "Right icon click",
                tint = rightIconTint
            )
        }
    }
}

@Composable
fun CommonTopBar(
    modifier: Modifier = Modifier,
    textTitle: String = "",
    textStyle: TextStyle = AppTheme.typography.titleSmall,
    textAlign: TextAlign = TextAlign.Start,
    onTextClick: (() -> Unit)? = null,
    nearTextContent: (@Composable () -> Unit)? = null,
    leftContent: (@Composable () -> Unit)? = null,
    rightContent: (@Composable () -> Unit)? = null,
    contentColor: Color = AppTheme.colors.textPrimary,
    containerColor: Color = AppTheme.colors.backgroundPrimary,
) {
    Row(
        modifier = modifier
            .statusBarsPadding()
            .fillMaxWidth()
            .height(dimensionResource(R.dimen.top_panel_height))
            .background(containerColor)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        leftContent?.invoke()

        Row(
            modifier = Modifier
                .weight(1f)
                .then(
                    if (onTextClick == null) Modifier else Modifier.clickableNoRipple(
                        onTextClick
                    )
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                textAlign = textAlign,
                color = contentColor,
                style = textStyle,
                text = textTitle
            )
            nearTextContent?.invoke()
        }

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