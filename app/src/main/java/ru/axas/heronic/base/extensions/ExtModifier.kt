package ru.axas.heronic.base.extensions

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFontFamilyResolver
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.Paragraph
import androidx.compose.ui.text.ParagraphIntrinsics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.resolveDefaults
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import ru.axas.heronic.ui.theme.AppTheme
import kotlin.math.ceil
import kotlin.math.roundToInt

fun Modifier.clickableRipple(onClick: () -> Unit) = composed {
    this.clickable(
        onClick = onClick,
        interactionSource = remember { MutableInteractionSource() },
        indication = ripple(),
    )
}

fun Modifier.clickableNoRipple(onClick: () -> Unit): Modifier = composed {
    this.clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = null,
        onClick = onClick
    )
}

fun Modifier.ignoreHorizontalParentPadding(horizontal: Dp): Modifier =
    this.layout { measurable, constraints ->
        val overridenWidth = constraints.maxWidth + 2 * horizontal.roundToPx()
        val placeable = measurable.measure(constraints.copy(maxWidth = overridenWidth))
        layout(placeable.width, placeable.height) {
            placeable.place(0, 0)
        }
    }

fun Modifier.ignoreParentPaddingValues(paddingValues: PaddingValues) = composed {
    val direction = LocalLayoutDirection.current
    layout { measurable, constraints ->
        val overridenWidth = constraints.maxWidth +
                paddingValues.calculateStartPadding(direction).roundToPx() +
                paddingValues.calculateEndPadding(direction).roundToPx()
        val overridenHeight = constraints.maxHeight +
                paddingValues.calculateTopPadding().roundToPx() +
                paddingValues.calculateBottomPadding().roundToPx()
        val placeable = measurable.measure(
            constraints.copy(
                maxWidth = overridenWidth,
                maxHeight = overridenHeight
            )
        )
        layout(placeable.width, placeable.height) {
            placeable.place(0, 0)
        }
    }
}

internal const val DefaultWidthCharCount = 5
internal val EmptyTextReplacement = "H".repeat(DefaultWidthCharCount)

fun Modifier.minLinesHeight(
    minLines: Int,
    textStyle: TextStyle
) = composed {
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current

    val resolvedStyle = remember(textStyle, layoutDirection) {
        resolveDefaults(textStyle, layoutDirection)
    }
    val resourceLoader = LocalFontFamilyResolver.current

    val heightOfTextLines = remember(
        density,
        textStyle,
        layoutDirection
    ) {
        val lines = (EmptyTextReplacement + "\n").repeat(minLines - 1)
        computeSizeForDefaultText(
            style = resolvedStyle,
            density = density,
            text = lines,
            maxLines = minLines,
            resourceLoader
        ).height
    }
    val heightInDp: Dp = with(density) { heightOfTextLines.toDp() }
    this.defaultMinSize(minHeight = heightInDp)
}

fun computeSizeForDefaultText(
    style: TextStyle,
    density: Density,
    text: String = EmptyTextReplacement,
    maxLines: Int = 1,
    fontFamilyResolver: FontFamily.Resolver
): IntSize {
    val paragraph = Paragraph(
        paragraphIntrinsics = ParagraphIntrinsics(
            text = text,
            style = style,
            density = density,
            fontFamilyResolver = fontFamilyResolver
        ),
        maxLines = maxLines,
        constraints = Constraints(maxWidth = ceil(Float.POSITIVE_INFINITY).toInt()),
    )

    return IntSize(paragraph.minIntrinsicWidth.ceilToIntPx(), paragraph.height.ceilToIntPx())
}

internal fun Float.ceilToIntPx(): Int = ceil(this).roundToInt()

@SuppressLint("ModifierFactoryUnreferencedReceiver")
@Composable
fun Modifier.addSystemBars(color: Color = AppTheme.colors.backgroundPrimary) = this
    .background(color)
    .systemBarsPadding()