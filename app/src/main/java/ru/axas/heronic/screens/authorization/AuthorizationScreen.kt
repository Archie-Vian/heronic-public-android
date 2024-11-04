package ru.axas.heronic.screens.authorization

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import ru.axas.heronic.base.extensions.getQualifiedName
import ru.axas.heronic.base.extensions.hiltViewModelApp
import ru.axas.heronic.base.utils.navigation.setNameNavArguments
import ru.axas.heronic.models.local.StatusCode

class AuthorizationScreen(
    private val navBuilder: NavGraphBuilder,
    private val navController: NavHostController
) {
    companion object {
        private val keyName = object {}::class.getQualifiedName + "/"
        val route = keyName.setNameNavArguments()

        fun route(host: NavHostController?) = host?.navigate(route) {
            popUpTo(host.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        } ?: Unit
    }

    fun addRoute() = navBuilder.composable(route = route) { entry ->
        val viewModel = hiltViewModelApp<AuthorizationViewModel>(navController, entry)

        val phoneSuccessForeSend by viewModel.phoneSuccessForeSend.collectAsState()
        val codeSuccessForeSend by viewModel.codeSuccessForeSend.collectAsState()
        val phoneSuccessOld by viewModel.phoneSuccessOld.collectAsState()
        val resetCounterValue by viewModel.resetCounterValue.collectAsState()
        val isChooseTerms by viewModel.isCheekedTerms.collectAsState()

        AuthorizationContent(
            phoneSuccessForeSend = phoneSuccessForeSend,
            codeSuccessForeSend = codeSuccessForeSend,
            phoneSuccessOld = phoneSuccessOld,
            resetCounterValue = resetCounterValue,
            onClickSendPhone = viewModel::sendPhone,
            onClickSendLogAndPas = viewModel::login,
            onClickSendCode = viewModel::sendCode,
            onClickBack = viewModel::clearPhoneAndCode,
            isChooseTerms = isChooseTerms,
            checkTerms = viewModel::changeChecked
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AuthorizationContent(
    phoneSuccessForeSend: String = "",
    codeSuccessForeSend: Boolean = false,
    phoneSuccessOld: String = "",
    resetCounterValue: String = "",
    onClickSendPhone: (String) -> Unit = {},
    onClickSendLogAndPas: (String, String) -> Unit = { _, _ -> },
    onClickSendCode: (String, StatusCode) -> Unit = { _, _ -> },
    onClickBack: () -> Unit = {},
    isChooseTerms: Boolean,
    checkTerms: () -> Unit
) {
    AnimatedVisibility(
        modifier = Modifier.fillMaxSize(),
        visible = phoneSuccessForeSend.isEmpty(),
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        InterPhoneScreen(
            phoneSuccessOld = phoneSuccessOld,
            onClickSignIn = onClickSendLogAndPas,
            onClickSignUp = onClickSendPhone,
            isChooseTerms = isChooseTerms,
            checkTerms = checkTerms
        )
    }

    AnimatedVisibility(
        modifier = Modifier.fillMaxSize(),
        visible = phoneSuccessForeSend.isNotEmpty() && codeSuccessForeSend,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        CodeInterScreen(
            onButtonClick = onClickSendCode,
            onBackClick = onClickBack,
            counterValue = resetCounterValue,
            phoneNumber = phoneSuccessForeSend,
        )
    }
}