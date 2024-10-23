package ru.axas.heronic.base.compose_items

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ripple
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import ru.axas.heronic.R
import ru.axas.heronic.base.extensions.minLinesHeight
import ru.axas.heronic.ui.theme.ThemeHeronic

@Composable
fun OtpTextField(
    modifier: Modifier = Modifier,
    otpText: String,
    otpCount: Int,
    onOtpTextChange: (String) -> Unit,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    background: Color = ThemeHeronic.colors.primary,
    contentColor: Color = ThemeHeronic.colors.onPrimary,
    border: Dp = 0.dp,
    shape: Shape = RoundedCornerShape(8.dp),
    indicatorUnFocusedColor: Color = ThemeHeronic.colors.secondary.copy(.8f),
    indicatorFocusedColor: Color = ThemeHeronic.colors.secondary,
) {
    LaunchedEffect(Unit) {
        if (otpText.length > otpCount) {
            throw IllegalArgumentException("Otp text value must not have more than otpCount: $otpCount characters")
        }
    }

    BasicTextField(
        modifier = modifier,
        value = TextFieldValue(otpText, selection = TextRange(otpText.length)),
        onValueChange = {
            if (it.text.length <= otpCount) {
                onOtpTextChange.invoke(it.text)
            }
        },
        keyboardActions = keyboardActions,
        keyboardOptions = KeyboardOptions(
            imeAction = ImeAction.Send,
            keyboardType = KeyboardType.NumberPassword
        ),
        decorationBox = {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                repeat(otpCount) { index ->
                    CodeFieldBoxChar(
                        modifier = Modifier.clip(ThemeHeronic.shape.smallAll),
                        index = index,
                        text = otpText,
                        background = background,
                        border = border,
                        shape = shape,
                        contentColor = contentColor,
                        indicatorUnFocusedColor = indicatorUnFocusedColor,
                        indicatorFocusedColor = indicatorFocusedColor,
                    )
                    Box(modifier = Modifier.width(10.dp))
                }
            }
        }
    )
}

@Composable
private fun CodeFieldBoxChar(
    modifier: Modifier = Modifier,
    text: String,
    index: Int,
    background: Color = ThemeHeronic.colors.primary,
    indicatorUnFocusedColor: Color = ThemeHeronic.colors.secondary.copy(.8f),
    indicatorFocusedColor: Color = ThemeHeronic.colors.secondary,
    contentColor: Color = ThemeHeronic.colors.onPrimary,
    style: TextStyle = ThemeHeronic.typography.titleLarge,
    shape: Shape = RoundedCornerShape(8.dp),
    sizeBoxHeight: Dp = dimensionResource(R.dimen.aut_code_height),
    sizeBoxWidth: Dp = dimensionResource(R.dimen.aut_code_width),
    border: Dp = dimensionResource(R.dimen.line_height),
) {
    val isFocused = text.length == index
    val char = when {
        index == text.length -> "|"
        index > text.length -> ""
        else -> text.getOrNull(index).toString()
    }
    var alpha by remember { mutableStateOf(0.5f) }

    LaunchedEffect(key1 = Unit, block = {
        while (true) {
            delay(500)
            alpha = if (alpha > 0.1f) 0f else 0.5f
        }
    })

    Box(
        modifier = modifier
            .width(sizeBoxHeight)
//            .size(
//                width = sizeBoxHeight,
//                height = sizeBoxWidth
//            )
            .clip(shape)
            .border(
                border = BorderStroke(border, ThemeHeronic.colors.primary)
            )
            .background(background)
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = char,
            style = style,
            color = contentColor,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun OutlinedTextFieldApp(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    textStyle: TextStyle = ThemeHeronic.typography.bodyLarge,
    placeholder: @Composable (() -> Unit)? = null,
    isPlaceholderCollapse: Boolean = true,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    supportingText: @Composable (() -> Unit)? = null,
    onClickContainer: (() -> Unit)? = null,
    isError: Boolean = false,
    isEnabledBorder: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions(
        capitalization = KeyboardCapitalization.Sentences
    ),
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = false,
    maxLines: Int = Int.MAX_VALUE,
    minLinesForeHeight: Int = 3,
    alignmentPlaceholder: Alignment = Alignment.TopStart,
    alignmentTrailingIcon: Alignment = Alignment.CenterEnd,
    alignmentLeadingIcon: Alignment = Alignment.CenterStart,
    alignmentText: Alignment.Vertical = Alignment.Top,
    paddingVerticalForeText: Dp = 12.dp,
    paddingHorizontalForeText: Dp = 16.dp,
    textColor: Color = ThemeHeronic.colors.onPrimary,
    borderColor: Color = ThemeHeronic.colors.onPrimary,
    noActiveColor: Color = ThemeHeronic.colors.onPrimaryVariant,
    noActiveBorderColor: Color = ThemeHeronic.colors.onPrimaryVariant,
    disabledColor: Color = ThemeHeronic.colors.onPrimaryVariant,
    placeholderContainerColor: Color = ThemeHeronic.colors.primary,
    attentionColor: Color = ThemeHeronic.colors.attentionContent,
    shape: CornerBasedShape = ThemeHeronic.shape.smallAll,
    containerColor: Color = ThemeHeronic.colors.textFieldColor,
    containerColorCommon: Color = containerColor.copy(0F),
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    paddingForePlaceholderTextInput: Dp = 20.dp,
    paddingForeTopTextPlaceHolder: Dp = 8.dp,
    sizeStrokeWidthLoaderHomeScreen: Dp = 1.dp,
) {
    val focused by interactionSource.collectIsFocusedAsState()
    val indicatorColorFinal = animateColorAsState(
        targetValue = if (isError) {
            attentionColor
        } else if (enabled && focused) {
            borderColor
        } else if (enabled) {
            noActiveBorderColor
        } else {
            disabledColor
        },
        animationSpec = tween(200),
        label = ""
    )

    val indicatorLineSize = if (focused || !enabled) {
        sizeStrokeWidthLoaderHomeScreen
    } else {
        dimensionResource(R.dimen.line_height)
    }

    BasicTextField(
        value = value,
        modifier = modifier,
        onValueChange = onValueChange,
        enabled = enabled,
        readOnly = readOnly,
        textStyle = textStyle.merge(TextStyle(color = if (enabled) textColor else noActiveColor)),
        cursorBrush = SolidColor(if (isError) attentionColor else textColor),
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        interactionSource = interactionSource,
        singleLine = singleLine,
        maxLines = maxLines,
        decorationBox = @Composable { innerTextField ->
            val localDensity = LocalDensity.current
            val leadingIconHeightDp = remember { mutableStateOf(0.dp) }
            val leadingIconWidthDp = remember { mutableStateOf(0.dp) }

            val trailingIconHeightDp = remember { mutableStateOf(0.dp) }
            val trailingIconWidthDp = remember { mutableStateOf(0.dp) }
            val clickModifier = if (onClickContainer != null) {
                Modifier
                    .clickable(
                        onClick = onClickContainer,
                        role = Role.Button,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(
                            bounded = true,
                        )
                    )
            } else {
                Modifier
            }

            val borderModifier = if (isEnabledBorder) {
                Modifier.border(
                    width = indicatorLineSize,
                    color = indicatorColorFinal.value,
                    shape = shape
                )
            } else {
                Modifier
            }

            Box(modifier = Modifier.background(containerColorCommon)) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .padding(top = paddingForeTopTextPlaceHolder)
                                .fillMaxWidth()
                                .background(containerColor, shape)
                                .then(borderModifier)
                                .clip(shape)
                                .minLinesHeight(
                                    minLines = minLinesForeHeight,
                                    textStyle = textStyle
                                )
                                .then(clickModifier)
                                .padding(
                                    start = leadingIconWidthDp.value,
                                    end = trailingIconWidthDp.value
                                )
                                .padding(
                                    vertical = paddingVerticalForeText,
                                    horizontal = paddingHorizontalForeText
                                ),
                            verticalAlignment = alignmentText,
                        ) {
                            innerTextField()
                        }

                        if (leadingIcon != null) {
                            Box(
                                modifier = Modifier
                                    .padding(
                                        top = paddingForeTopTextPlaceHolder,
                                        start = paddingForeTopTextPlaceHolder
                                    )
                                    .align(alignmentLeadingIcon)
                                    .onGloballyPositioned { coordinates ->
                                        leadingIconHeightDp.value =
                                            with(localDensity) { coordinates.size.height.toDp() }
                                        leadingIconWidthDp.value =
                                            with(localDensity) { coordinates.size.width.toDp() }
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                leadingIcon()
                            }
                        }
                        if (trailingIcon != null && enabled) {
                            Box(
                                modifier = Modifier
                                    .padding(
                                        top = paddingForeTopTextPlaceHolder,
                                        end = paddingForeTopTextPlaceHolder
                                    )
                                    .align(alignmentTrailingIcon)
                                    .onGloballyPositioned { coordinates ->
                                        trailingIconHeightDp.value =
                                            with(localDensity) { coordinates.size.height.toDp() }
                                        trailingIconWidthDp.value =
                                            with(localDensity) { coordinates.size.width.toDp() }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                trailingIcon()
                            }
                        }

                        if (placeholder != null) {
                            if (value.text.isBlank()) {
                                val colorText = if (enabled) noActiveColor else disabledColor
                                Box(
                                    modifier = Modifier
                                        .align(alignmentPlaceholder)
                                        .padding(
                                            top = paddingForeTopTextPlaceHolder,
                                            start = leadingIconWidthDp.value,
                                            end = trailingIconWidthDp.value
                                        )
                                        .padding(
                                            vertical = paddingVerticalForeText,
                                            horizontal = paddingHorizontalForeText
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CompositionLocalProvider(
                                        LocalTextStyle provides textStyle.copy(
                                            color = colorText
                                        )
                                    ) {
                                        placeholder()
                                    }
                                }
                            } else if (isPlaceholderCollapse && focused) {
                                val colorText = indicatorColorFinal.value
                                Box(
                                    modifier = Modifier
                                        .padding(horizontal = paddingForePlaceholderTextInput)
                                        .background(placeholderContainerColor)
                                        .align(Alignment.TopStart),
                                    contentAlignment = Alignment.TopStart
                                ) {
                                    CompositionLocalProvider(
                                        LocalTextStyle provides textStyle.copy(
                                            fontSize = 10.sp,
                                            color = colorText
                                        )
                                    ) {
                                        placeholder()
                                    }
                                }
                            }
                        }
                    }

                    if (supportingText != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = paddingHorizontalForeText),
                            verticalAlignment = alignmentText,
                        ) {
                            CompositionLocalProvider(
                                LocalTextStyle provides textStyle.copy(
                                    fontSize = 12.sp,
                                    color = indicatorColorFinal.value
                                ),
                            ) {
                                supportingText()
                            }
                        }
                    }
                }
            }
        }
    )
}

@Composable
fun NewMeetingOutlinedTextFieldApp(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    textStyle: TextStyle = ThemeHeronic.typography.bodyLarge,
    placeholder: @Composable (() -> Unit)? = null,
    isPlaceholderCollapse: Boolean = true,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    supportingText: @Composable (() -> Unit)? = null,
    onClickContainer: (() -> Unit)? = null,
    isError: Boolean = false,
    isEnabledBorder: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions(
        capitalization = KeyboardCapitalization.Sentences
    ),
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = false,
    maxLines: Int = Int.MAX_VALUE,
    minLinesForeHeight: Int = 3,
    alignmentPlaceholder: Alignment = Alignment.TopStart,
    alignmentTrailingIcon: Alignment = Alignment.CenterEnd,
    alignmentLeadingIcon: Alignment = Alignment.CenterStart,
    alignmentText: Alignment.Vertical = Alignment.Top,
    paddingVerticalForeText: Dp = 12.dp,
    paddingHorizontalForeText: Dp = 16.dp,
    textColor: Color = ThemeHeronic.colors.onPrimary,
    borderColor: Color = ThemeHeronic.colors.onPrimary,
    noActiveColor: Color = ThemeHeronic.colors.onPrimaryVariant,
    noActiveBorderColor: Color = ThemeHeronic.colors.onPrimaryVariant,
    disabledColor: Color = ThemeHeronic.colors.onPrimaryVariant,
    placeholderContainerColor: Color = ThemeHeronic.colors.primary,
    attentionColor: Color = ThemeHeronic.colors.attentionContent,
    shape: CornerBasedShape = ThemeHeronic.shape.smallAll,
    containerColor: Color = ThemeHeronic.colors.textFieldColor,
    containerColorCommon: Color = containerColor.copy(0F),
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    paddingForePlaceholderTextInput: Dp = 20.dp,
    paddingForeTopTextPlaceHolder: Dp = 8.dp,
    sizeStrokeWidthLoaderHomeScreen: Dp = 1.dp,
) {
    val focused by interactionSource.collectIsFocusedAsState()
    val indicatorColorFinal = animateColorAsState(
        targetValue = if (isError) {
            attentionColor
        } else if (enabled && focused) {
            borderColor
        } else if (enabled) {
            noActiveBorderColor
        } else {
            disabledColor
        },
        animationSpec = tween(200),
        label = ""
    )

    val indicatorLineSize = if (focused || !enabled) {
        sizeStrokeWidthLoaderHomeScreen
    } else {
        dimensionResource(R.dimen.line_height)
    }

    BasicTextField(
        value = value,
        modifier = modifier,
        onValueChange = onValueChange,
        enabled = enabled,
        readOnly = readOnly,
        textStyle = textStyle.merge(TextStyle(color = if (enabled) textColor else noActiveColor)),
        cursorBrush = SolidColor(if (isError) attentionColor else textColor),
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        interactionSource = interactionSource,
        singleLine = singleLine,
        maxLines = maxLines,
        decorationBox = @Composable { innerTextField ->
            val localDensity = LocalDensity.current
            val leadingIconHeightDp = remember { mutableStateOf(0.dp) }
            val leadingIconWidthDp = remember { mutableStateOf(0.dp) }

            val trailingIconHeightDp = remember { mutableStateOf(0.dp) }
            val trailingIconWidthDp = remember { mutableStateOf(0.dp) }
            val clickModifier = if (onClickContainer != null) {
                Modifier
                    .clickable(
                        onClick = onClickContainer,
                        role = Role.Button,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(
                            bounded = true,
                        )
                    )
            } else {
                Modifier
            }

            val borderModifier = if (isEnabledBorder) {
                Modifier.border(
                    width = indicatorLineSize,
                    color = indicatorColorFinal.value,
                    shape = shape
                )
            } else {
                Modifier
            }

            Box(modifier = Modifier.background(containerColorCommon)) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .padding(top = paddingForeTopTextPlaceHolder)
                                .fillMaxWidth()
                                .background(containerColor, shape)
                                .then(borderModifier)
                                .clip(shape)
                                .minLinesHeight(
                                    minLines = minLinesForeHeight,
                                    textStyle = textStyle
                                )
                                .then(clickModifier)
                                .padding(
                                    start = leadingIconWidthDp.value,
                                    end = trailingIconWidthDp.value
                                )
                                .padding(
                                    vertical = paddingVerticalForeText,
                                    horizontal = paddingHorizontalForeText
                                ),
                            verticalAlignment = alignmentText,
                        ) {
                            innerTextField()
                        }

                        if (leadingIcon != null) {
                            Box(
                                modifier = Modifier
                                    .padding(
                                        top = paddingForeTopTextPlaceHolder,
                                        start = paddingForeTopTextPlaceHolder
                                    )
                                    .align(alignmentLeadingIcon)
                                    .onGloballyPositioned { coordinates ->
                                        leadingIconHeightDp.value =
                                            with(localDensity) { coordinates.size.height.toDp() }
                                        leadingIconWidthDp.value =
                                            with(localDensity) { coordinates.size.width.toDp() }
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                leadingIcon()
                            }
                        }
                        if (trailingIcon != null && enabled) {
                            Box(
                                modifier = Modifier
                                    .padding(
                                        top = paddingForeTopTextPlaceHolder,
                                        end = paddingForeTopTextPlaceHolder
                                    )
                                    .align(alignmentTrailingIcon)
                                    .onGloballyPositioned { coordinates ->
                                        trailingIconHeightDp.value =
                                            with(localDensity) { coordinates.size.height.toDp() }
                                        trailingIconWidthDp.value =
                                            with(localDensity) { coordinates.size.width.toDp() }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                trailingIcon()
                            }
                        }

                        if (placeholder != null) {
                            if (value.isBlank()) {
                                val colorText = if (enabled) noActiveColor else disabledColor
                                Box(
                                    modifier = Modifier
                                        .align(alignmentPlaceholder)
                                        .padding(
                                            top = paddingForeTopTextPlaceHolder,
                                            start = leadingIconWidthDp.value,
                                            end = trailingIconWidthDp.value
                                        )
                                        .padding(
                                            vertical = paddingVerticalForeText,
                                            horizontal = paddingHorizontalForeText
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CompositionLocalProvider(
                                        LocalTextStyle provides textStyle.copy(
                                            color = colorText
                                        )
                                    ) {
                                        placeholder()
                                    }
                                }
                            } else if (isPlaceholderCollapse && focused) {
                                val colorText = indicatorColorFinal.value
                                Box(
                                    modifier = Modifier
                                        .padding(horizontal = paddingForePlaceholderTextInput)
                                        .background(placeholderContainerColor)
                                        .align(Alignment.TopStart),
                                    contentAlignment = Alignment.TopStart
                                ) {
                                    CompositionLocalProvider(
                                        LocalTextStyle provides textStyle.copy(
                                            fontSize = 10.sp,
                                            color = colorText
                                        )
                                    ) {
                                        placeholder()
                                    }
                                }
                            }
                        }
                    }

                    if (supportingText != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = paddingHorizontalForeText),
                            verticalAlignment = alignmentText,
                        ) {
                            CompositionLocalProvider(
                                LocalTextStyle provides textStyle.copy(
                                    fontSize = 12.sp,
                                    color = indicatorColorFinal.value
                                ),
                            ) {
                                supportingText()
                            }
                        }
                    }
                }
            }
        }
    )
}