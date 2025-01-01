package ru.axas.heronic.screens.authorization

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.text.isDigitsOnly
import ru.axas.heronic.R
import ru.axas.heronic.base.compose_items.AnnotatedClickableTextAgree
import ru.axas.heronic.base.compose_items.ButtonApp
import ru.axas.heronic.base.compose_items.CheckerApp
import ru.axas.heronic.base.compose_items.CommonTopBar
import ru.axas.heronic.base.compose_items.DropMenuLangSelect
import ru.axas.heronic.base.compose_items.InputTextField
import ru.axas.heronic.base.compose_items.PasswordInputTextField
import ru.axas.heronic.base.compose_items.PhoneTextField
import ru.axas.heronic.base.extensions.asString
import ru.axas.heronic.base.extensions.onlyDigit
import ru.axas.heronic.base.extensions.rememberState
import ru.axas.heronic.main.LocaleHelper
import ru.axas.heronic.ui.theme.AppTheme

@Preview
@Composable
fun InterPhoneScreen(
    phoneSuccessOld: String = "",
    onClickSignUp: (String) -> Unit = {},
    onClickSignIn: (String, String) -> Unit = { _, _ -> },
    onChangeLanguage: () -> Unit = {},
    isChooseTerms: Boolean = false,
    checkTerms: () -> Unit = {}
) {
    val focusManager = LocalFocusManager.current
    val context = LocalContext.current as? Activity

    var phoneValue by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(text = phoneSuccessOld))
    }

    var isExpandLangSelectDropMenu by rememberState { false }

    var loginValue by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue())
    }
    var passwordValue by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue())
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
            .background(AppTheme.colors.pink100)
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
                tint = AppTheme.colors.onPink100
            )
            CommonTopBar(
                containerColor = Color.Transparent,
                rightContent = {
                    DropMenuLangSelect(
                        modifier = Modifier.clip(AppTheme.shape.mediumAll),
                        expanded = isExpandLangSelectDropMenu,
                        onDismiss = { isExpandLangSelectDropMenu = false },
                        onSelect = {
                            onChangeLanguage.invoke()
                        },
                        languages = LocaleHelper.languages,
                        content = {
                            FilledTonalIconButton(
                                modifier = Modifier.clip(AppTheme.shape.mediumAll),
                                colors = IconButtonDefaults.iconButtonColors(
                                    containerColor = AppTheme.colors.transparentTopIconBackground,
                                    contentColor = AppTheme.colors.transparentTopIconTint
                                ),
                                onClick = { isExpandLangSelectDropMenu = true }
                            ) {
                                Icon(
                                    modifier = Modifier,
                                    painter = painterResource(R.drawable.ic_globe),
                                    contentDescription = "Language select"
                                )
                            }
                        }
                    )
                }
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(2f)
                .clip(AppTheme.shape.mediumTop)
                .background(AppTheme.colors.backgroundPrimary),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.default_padding)),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    modifier = Modifier.padding(vertical = dimensionResource(R.dimen.default_padding)),
                    text = if (isSignUp) R.string.phone_inter_screen_title_registration.asString()
                    else R.string.phone_inter_screen_title_login.asString(),
                    color = AppTheme.colors.textPrimary,
                    style = AppTheme.typography.titleMedium
                )

                if (isSignUp) {
                    PhoneTextField(
                        modifier = Modifier.padding(top = dimensionResource(R.dimen.small_def_padding)),
                        phoneNumber = phoneValue,
                        phoneNumberChange = {
                            if (it.text.isDigitsOnly() && it.text.length <= 10) {
                                phoneValue = it
                            }
//                            if (it.text.onlyDigit().length <= 11) {
//                                phoneValue = it.getFormattedNumberRu()
//                            }
                        },
                        onNextClick = onClickButtonEnter
                    )

                    Row(
                        modifier = Modifier
                            .padding(top = dimensionResource(R.dimen.default_padding))
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CheckerApp(
                            checked = isChooseTerms,
                            onCheckedChange = {
                                checkTerms()
                                focusManager.clearFocus()
                            }
                        )

                        AnnotatedClickableTextAgree(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = dimensionResource(R.dimen.small_def_padding)),
                            text1 = R.string.phone_inter_screen_agree_1.asString(),
                            text2 = R.string.phone_inter_screen_agree_2.asString(),
                            text3 = R.string.phone_inter_screen_agree_3.asString(),
                        )
                    }
                } else {
                    Column(modifier = Modifier.padding(top = dimensionResource(R.dimen.small_def_padding))) {
                        InputTextField(
                            value = loginValue,
                            onValueChange = { loginValue = it },
                            placeholder = R.string.phone_inter_screen_login_field.asString(),
                            keyboardType = KeyboardType.Text,
                            containerColor = AppTheme.colors.backgroundSecondary
                        )
                        PasswordInputTextField(
                            modifier = Modifier.padding(top = dimensionResource(R.dimen.small_def_padding)),
                            value = passwordValue,
                            onValueChange = { passwordValue = it },
                            placeholder = R.string.phone_inter_screen_password.asString(),
                            keyboardType = KeyboardType.Password,
                            containerColor = AppTheme.colors.backgroundSecondary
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

                Row(modifier = Modifier.padding(dimensionResource(R.dimen.default_padding))) {
                    Text(
                        text = if (isSignUp) R.string.phone_inter_screen_have_account.asString()
                        else R.string.phone_inter_screen_have_not_account.asString(),
                        color = AppTheme.colors.textSecondary,
                        style = AppTheme.typography.bodyMedium
                    )

                    Text(
                        modifier = Modifier
                            .padding(start = dimensionResource(R.dimen.small_def_padding) / 2)
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null,
                                onClick = { isSignUp = !isSignUp }
                            ),
                        text = if (isSignUp) R.string.phone_inter_screen_login_link.asString()
                        else R.string.phone_inter_screen_register.asString(),
                        color = AppTheme.colors.pink100,
                        style = AppTheme.typography.button
                    )
                }

                ButtonApp(
                    modifier = Modifier
                        .padding(vertical = dimensionResource(R.dimen.default_padding))
                        .fillMaxWidth(),
                    text = if (isSignUp) R.string.phone_inter_screen_get_code.asString()
                    else R.string.phone_inter_screen_login_button.asString(),
                    enabled = true,
                    backgroundColor = AppTheme.colors.pink100,
                    contentColor = AppTheme.colors.onPink100,
                    onClick = onClickButtonEnter
                )
            }
        }
    }
}