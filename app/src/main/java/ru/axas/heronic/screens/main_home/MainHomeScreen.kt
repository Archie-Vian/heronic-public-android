package ru.axas.heronic.screens.main_home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import ru.axas.heronic.base.extensions.getQualifiedName
import ru.axas.heronic.base.extensions.hiltViewModelApp
import ru.axas.heronic.base.utils.navigation.setNameNavArguments
import ru.axas.heronic.screens.authorization.AuthorizationViewModel

class MainHomeScreen(
    private val navBuilder: NavGraphBuilder,
    private val navController: NavHostController
) {
    companion object {
        private val keyName = object {}::class.getQualifiedName + "/"
        val rote = keyName.setNameNavArguments()

        fun rote(host: NavHostController?) {
            host ?: return
            host.navigate(rote) {
                popUpTo(host.graph.findStartDestination().id) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    fun addRoute() = navBuilder.composable(route = rote) { entry ->
        val scrollerModel = hiltViewModelApp<VideoScrollerViewModel>(navController, entry)


        MainHomeContent(scrollerModel)

    }
}


@Composable
private fun MainHomeContent(
    scrollerViewModel: VideoScrollerViewModel
){

    VideoScroller(viewModel = scrollerViewModel)

}











