package ru.axas.heronic.screens.authorization

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import ru.axas.heronic.R
import ru.axas.heronic.base.compose_items.AnnotatedClickableTextAgree
import ru.axas.heronic.base.compose_items.ButtonApp
import ru.axas.heronic.base.compose_items.CheckerApp
import ru.axas.heronic.base.compose_items.InputTextField
import ru.axas.heronic.base.compose_items.PasswordInputTextField
import ru.axas.heronic.base.compose_items.PhoneTextField
import ru.axas.heronic.base.extensions.getFormattedNumberRu
import ru.axas.heronic.base.extensions.onlyDigit
import ru.axas.heronic.ui.theme.ThemeHeronic


@Preview
@Composable
fun InterPhoneScreen(
    phoneSuccessOld: String = "",
    onClickSignUp: (String) -> Unit = {},
    onClickSignIn: (String, String) -> Unit = { _, _ -> },
    isChooseTerms: Boolean = false,
    checkTerms: () -> Unit = {}
) {
    val focusManager = LocalFocusManager.current

    var phoneValue by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(
            TextFieldValue(text = phoneSuccessOld)
        )
    }

    var loginValue by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(
            TextFieldValue()
        )
    }
    var passwordValue by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(
            TextFieldValue()
        )
    }

    //Отключение кнопки
//    val enabled = remember(phoneValue, isChooseTerms) {
//        phoneValue.text.isNotBlank() && phoneValue.text.onlyDigit().length == 11 && isChooseTerms
//    }

    var isSignUp by remember { mutableStateOf(false) }

    val onClickButtonEnter = remember(
        phoneValue,
        loginValue,
        passwordValue
    ) {
        {
            if (isSignUp) {
                onClickSignUp(phoneValue.text.onlyDigit())
            } else {
                onClickSignIn(loginValue.text, passwordValue.text)
            }
        }
    }

    val interactionSource = remember { MutableInteractionSource() }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ThemeHeronic.colors.secondary)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            Icon(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(dimensionResource(R.dimen.reg_logo_size)),
                painter = painterResource(R.drawable.ic_heronic_logo),
                contentDescription = "heronic logo",
                tint = ThemeHeronic.colors.primary
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(2f)
                .clip(ThemeHeronic.shape.mediumTop)
                .background(ThemeHeronic.colors.primary),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.default_padding))
                    .align(Alignment.TopCenter),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    modifier = Modifier
                        .padding(vertical = dimensionResource(R.dimen.default_padding)),
                    text = if (isSignUp) stringResource(R.string.text_signUp_title) else stringResource(
                        R.string.text_signIn_title
                    ),
                    color = ThemeHeronic.colors.onPrimary,
                    style = ThemeHeronic.typography.titleMedium
                )

                if (isSignUp) {
                    PhoneTextField(
                        modifier = Modifier
                            .padding(top = dimensionResource(R.dimen.small_def_padding)),
                        phoneNumber = phoneValue,
                        phoneNumberChange = {
                            if (it.text.onlyDigit().length < 12) phoneValue =
                                it.getFormattedNumberRu()
                        },
                        onClickNext = onClickButtonEnter
                    )

                    Row(
                        modifier = Modifier
                            .padding(top = dimensionResource(R.dimen.default_padding))
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Start
                    ) {
                        CheckerApp(
                            modifier = Modifier,
                            checked = isChooseTerms,
                            onCheckedChange = {
                                checkTerms()
                                focusManager.clearFocus()
                            }
                        )

                        AnnotatedClickableTextAgree(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = dimensionResource(R.dimen.small_def_padding))
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .padding(top = dimensionResource(R.dimen.small_def_padding))
                    ) {
                        InputTextField(
                            value = loginValue,
                            onValueChange = { loginValue = it },
                            placeholder = stringResource(R.string.placeholder_login),
                            keyboardType = KeyboardType.Text
                        )
                        PasswordInputTextField(
                            modifier = Modifier
                                .padding(top = dimensionResource(R.dimen.small_def_padding)),
                            value = passwordValue,
                            onValueChange = { passwordValue = it },
                            placeholder = stringResource(R.string.placeholder_password),
                            keyboardType = KeyboardType.Password
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.default_padding))
                    .align(Alignment.BottomCenter),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Row(
                    modifier = Modifier
                        .padding(dimensionResource(R.dimen.default_padding))
                ) {
                    Text(
                        text = if (isSignUp) stringResource(R.string.text_signUp_check) else stringResource(
                            R.string.text_signIn_check
                        ),
                        color = ThemeHeronic.colors.onPrimaryVariant,
                        style = ThemeHeronic.typography.bodyMedium
                    )

                    Text(
                        modifier = Modifier
                            .padding(start = dimensionResource(R.dimen.small_def_padding) / 2)
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null,
                                onClick = { isSignUp = !isSignUp }
                            ),
                        text = if (isSignUp) stringResource(R.string.text_signUp_login) else stringResource(
                            R.string.text_signIn_signUp
                        ),
                        color = ThemeHeronic.colors.secondary,
                        style = ThemeHeronic.typography.button
                    )
                }

                ButtonApp(
                    modifier = Modifier
                        .padding(vertical = dimensionResource(R.dimen.default_padding))
                        .fillMaxWidth(),
                    text = if (isSignUp) stringResource(R.string.button_get_code) else stringResource(
                        R.string.button_enter
                    ),
                    enabled = true,
                    backgroundColor = ThemeHeronic.colors.secondary,
                    contentColor = ThemeHeronic.colors.primary,
                    onClick = onClickButtonEnter
                )
            }
        }
    }
}