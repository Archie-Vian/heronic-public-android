package ru.axas.heronic.screens.authorization

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import ru.axas.heronic.base.extensions.hiltViewModelApp
import ru.axas.heronic.base.utils.router.ScreenCompanionRouter
import ru.axas.heronic.base.utils.ui.BaseScreen
import ru.axas.heronic.models.local.StatusCode
import ru.axas.heronic.screens.splash.SplashScreen

class AuthorizationScreen(
    navBuilder: NavGraphBuilder,
    navController: NavHostController
) : BaseScreen(navBuilder, navController) {

    companion object : ScreenCompanionRouter() {
        override fun route(host: NavHostController?) = host?.navigate(route) {
            popUpTo(host.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun addScreen() = addScreenWithAnimation(route) { entry ->
        val viewModel = hiltViewModelApp<AuthorizationViewModel>()

        val phoneSuccessForeSend by viewModel.phoneSuccessForeSend.collectAsState()
        val codeSuccessForeSend by viewModel.codeSuccessForeSend.collectAsState()
        val phoneSuccessOld by viewModel.phoneSuccessOld.collectAsState()
        val resetCounterValue by viewModel.resetCounterValue.collectAsState()
        val isTermsChoose by viewModel.isCheekedTerms.collectAsState()

        AuthorizationContent(
            phoneSuccessForeSend = phoneSuccessForeSend,
            codeSuccessForeSend = codeSuccessForeSend,
            phoneSuccessOld = phoneSuccessOld,
            resetCounterValue = resetCounterValue,
            onSendPhoneClick = viewModel::sendPhone,
            onSendLogAndPassClick = { log, pass -> viewModel.login(log, pass, navController) },
            onSendCodeClick = { code, status -> viewModel.sendCode(code, status, navController) },
            onBackClick = viewModel::clearPhoneAndCode,
            isTermsChoose = isTermsChoose,
            checkTerms = viewModel::changeChecked,
            navController = navController
        )
    }
}

@Composable
private fun AuthorizationContent(
    phoneSuccessForeSend: String = "",
    codeSuccessForeSend: Boolean = false,
    phoneSuccessOld: String = "",
    resetCounterValue: String = "",
    onSendPhoneClick: (String) -> Unit = {},
    onSendLogAndPassClick: (String, String) -> Unit = { _, _ -> },
    onSendCodeClick: (String, StatusCode) -> Unit = { _, _ -> },
    onBackClick: () -> Unit = {},
    isTermsChoose: Boolean,
    checkTerms: () -> Unit,
    navController: NavHostController
) {
    AnimatedVisibility(
        modifier = Modifier.fillMaxSize(),
        visible = phoneSuccessForeSend.isEmpty(),
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        InterPhoneScreen(
            phoneSuccessOld = phoneSuccessOld,
            onClickSignIn = onSendLogAndPassClick,
            onClickSignUp = onSendPhoneClick,
            isChooseTerms = isTermsChoose,
            checkTerms = checkTerms,
            onChangeLanguage = { navController.popBackStack(SplashScreen.route, false) },
        )
    }

    AnimatedVisibility(
        modifier = Modifier.fillMaxSize(),
        visible = phoneSuccessForeSend.isNotEmpty() && codeSuccessForeSend,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        CodeInterScreen(
            onButtonClick = onSendCodeClick,
            onBackClick = onBackClick,
            counterValue = resetCounterValue,
            phoneNumber = phoneSuccessForeSend,
        )
    }
}