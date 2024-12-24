package ru.axas.heronic.screens.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import ru.axas.heronic.R
import ru.axas.heronic.base.compose_items.utils.LifeScreen
import ru.axas.heronic.base.extensions.hiltViewModelApp
import ru.axas.heronic.base.extensions.ignoreParentPaddingValues
import ru.axas.heronic.base.utils.router.ScreenCompanionRouter
import ru.axas.heronic.base.utils.ui.BaseScreen
import ru.axas.heronic.ui.theme.AppTheme

class SplashScreen(
    navBuilder: NavGraphBuilder,
    navController: NavHostController
) : BaseScreen(navBuilder, navController) {

    companion object : ScreenCompanionRouter() {
        override fun route(host: NavHostController?) = host?.navigate(route)
    }

    fun addScreen() = addScreenWithAnimation(route) { entry ->
        val viewModel = hiltViewModelApp<SplashViewModel>()

        LifeScreen(onStart = { viewModel.nextStepScreen(navController) })
        SplashScreen()
    }
}

@Preview
@Composable
private fun SplashScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppTheme.colors.backgroundPrimary)
            .statusBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(dimensionResource(R.dimen.reg_logo_size))
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_heronic_logo),
                contentDescription = null,
                tint = AppTheme.colors.pink100
            )
        }
    }
}