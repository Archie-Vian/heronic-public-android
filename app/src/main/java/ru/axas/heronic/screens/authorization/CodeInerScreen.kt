package ru.axas.heronic.screens.authorization

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusModifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.axas.heronic.R
import ru.axas.heronic.base.compose_items.ButtonApp
import ru.axas.heronic.base.compose_items.ButtonCounter
import ru.axas.heronic.base.compose_items.OtpTextField
import ru.axas.heronic.base.compose_items.TopPanelBack
import ru.axas.heronic.base.compose_items.utils.BackPressHandler
import ru.axas.heronic.base.extensions.rememberState
import ru.axas.heronic.models.local.StatusCode
import ru.axas.heronic.ui.theme.ThemeHeronic

@Preview(showBackground = true)
@Composable()
fun CodeInterScreen(
    phoneNumber:String = "",
    counterValue: String = "",
    onClickBack: () -> Unit = {},
    onClickButton: (String, StatusCode) -> Unit = { _, _ ->},
    triggerLightText: Int = 4
){
    var imeVisible by rememberState { false }
    BackPressHandler(onBackPressed = {
        if (imeVisible) imeVisible = false else onClickBack()
    })

    var codeInter by rememberState { "" }
    var statusCode by rememberState { StatusCode.NO_READY }

    val enableButton = remember(statusCode) {
        when (statusCode) {
            StatusCode.NO_READY -> false
            StatusCode.GO_SEND_AGAIN -> false
            StatusCode.SEND -> true
        }
    }


    val enableCode = codeInter.length == triggerLightText
    val enableCounter = counterValue == "00"

    LaunchedEffect(key1 = enableCode, key2 = enableCounter, block = {
        statusCode = if (enableCode) {
            StatusCode.SEND
        } else if (enableCounter) {
            StatusCode.GO_SEND_AGAIN
        } else {
            StatusCode.NO_READY
        }
    })

    val sendCodeUnit = remember(statusCode, codeInter) {
        {
            onClickButton(codeInter, statusCode)
        }
    }

    Box {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = dimensionResource(R.dimen.top_panel_height))
                .background(color = ThemeHeronic.colors.primary)
                .verticalScroll(rememberScrollState())
        )
        {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .padding(top = dimensionResource(R.dimen.default_padding) * 7)
                    .weight(1f)
            ) {
                Text(
                    text = stringResource(R.string.text_code_from_sms),
                    style = ThemeHeronic.typography.titleMedium,
                    textAlign = TextAlign.Center
                )

                Text(
                    modifier = Modifier
                        .padding(dimensionResource(R.dimen.default_padding)),
                    text = stringResource(R.string.text_send_code_to, phoneNumber),
                    style = ThemeHeronic.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )

                FieldsForCode(
                    modifier = Modifier
                        .padding(dimensionResource(R.dimen.default_padding)),
                    codeInter = codeInter,
                    inputCodeInter = { codeInter = it },
                    onClickSend = { if (enableButton) sendCodeUnit.invoke() },
                    backgroundColor = ThemeHeronic.colors.primary)

                Row(
                    modifier = Modifier
                        .padding(dimensionResource(R.dimen.default_padding)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ButtonCounter(
                        textPrimary = stringResource(R.string.text_send_code_again),
                        textSecondary = if (counterValue == "00") "" else stringResource(R.string.text_after, counterValue),
                        backgroundColor = ThemeHeronic.colors.primary,
                        contentPrimaryColor = ThemeHeronic.colors.secondary,
                        enabled = enableCounter,
                        onClick = {onClickButton(codeInter,statusCode)}
                    )
                }

            }

            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )

            ButtonApp(
                modifier = Modifier
                    .padding(dimensionResource(R.dimen.default_padding))
                    .fillMaxWidth(),
                text = stringResource(R.string.button_code_continue),
                backgroundColor = ThemeHeronic.colors.secondaryVariant,
                contentColor = ThemeHeronic.colors.onPrimaryVariant,
                enabled = true,
                onClick = sendCodeUnit)
        }

        TopPanelBack(
            modifier = Modifier
                .padding(horizontal = dimensionResource(R.dimen.default_padding)),
            text = stringResource(R.string.text_title_code),
            onClick = onClickBack
        )
    }
    LaunchedEffect(Unit) { onClickButton("", StatusCode.NO_READY) }
}

@Composable
fun FieldsForCode(
    modifier: Modifier = Modifier,
    codeInter: String,
    inputCodeInter: (String) -> Unit,
    onClickSend: () -> Unit,
    backgroundColor: Color
){
    val imeHelp = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }

    Row(
        modifier = modifier
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        OtpTextField(
            Modifier
                .focusRequester(focusRequester)
                .width(dimensionResource(R.dimen.aut_code_frame_width))
                .height(dimensionResource(R.dimen.aut_code_height)),
            otpText = codeInter,
            background = backgroundColor,
            otpCount = 4,
            indicatorUnFocusedColor = Color.Transparent,
            indicatorFocusedColor = Color.Transparent,
            onOtpTextChange = {
                inputCodeInter(it)
            },
            keyboardActions = KeyboardActions(onSend = {
                onClickSend.invoke()
                imeHelp.clearFocus()
            })
        )
    }

    LaunchedEffect(key1 = Unit, block = {
        focusRequester.requestFocus()
    })
}