package ru.axas.heronic.base.utils.navigation

import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import ru.axas.heronic.models.local.LevelDestinationBar

class NavigationActionsBar(private val navController: NavHostController) {
    fun navigateTo(destination: LevelDestinationBar) {
        if (destination.route != null && navController.currentDestination?.route != destination.route) {
            navController.navigate(destination.route) {
                // Pop up to the start destination of the graph to
                // avoid building up a large stack of destinations
                // on the back stack as users select items
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                // Avoid multiple copies of the same destination when
                // reselecting the same item
                launchSingleTop = true
                // Restore state when reselecting a previously selected item
                restoreState = true
            }
        }
    }
}