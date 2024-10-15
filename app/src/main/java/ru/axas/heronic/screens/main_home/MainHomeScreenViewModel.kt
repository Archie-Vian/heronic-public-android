package ru.axas.heronic.screens.main_home

import dagger.hilt.android.lifecycle.HiltViewModel
import ru.axas.heronic.base.utils.BaseViewModel
import ru.axas.heronic.screens.filters_screen.FiltersScreen
import ru.axas.heronic.screens.main_home.notifications.NotificationScreen
import javax.inject.Inject

@HiltViewModel
class MainHomeScreenViewModel @Inject constructor(

): BaseViewModel() {


    fun goToFilters(){
        FiltersScreen.route(navController)
    }

    fun goToNotification(){
        NotificationScreen.route(navController)
    }
}