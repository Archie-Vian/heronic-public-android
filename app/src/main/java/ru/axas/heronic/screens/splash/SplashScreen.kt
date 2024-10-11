package ru.axas.heronic.screens.splash
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import ru.axas.heronic.R
import ru.axas.heronic.base.compose_items.utils.LifeScreen
import ru.axas.heronic.base.extensions.getQualifiedName
import ru.axas.heronic.base.extensions.hiltViewModelApp
import ru.axas.heronic.base.utils.navigation.setNameNavArguments
import ru.axas.heronic.ui.theme.ThemeHeronic

class Splash(
    private val navBuilder: NavGraphBuilder,
    private val navController: NavHostController
) {
    companion object {
        private val keyName = object {}::class.getQualifiedName + "/"
        val rote = keyName.setNameNavArguments()
        fun rote(host: NavHostController?) {
            host ?: return
            host.navigate(rote)
        }
    }

    fun addRoute() = navBuilder.composable(route = rote) { entry ->
        val model = hiltViewModelApp<SplashViewModel>(navController, entry)
        LifeScreen(onStart = {
            model.nextStepScreen()
        })
        SplashScreen()
    }
}

@Preview
@Composable
private fun SplashScreen() {

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ThemeHeronic.colors.primary)
    ){
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(dimensionResource(R.dimen.reg_logo_size))
        ){
            Icon(
                painter = painterResource(R.drawable.ic_heronic_logo),
                contentDescription = "splah",
                tint = ThemeHeronic.colors.secondary
            )
        }

    }

}