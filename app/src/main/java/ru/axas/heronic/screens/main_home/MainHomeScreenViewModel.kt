package ru.axas.heronic.screens.main_home

import ru.axas.heronic.base.utils.BaseViewModel
import ru.axas.heronic.screens.filters_screen.FiltersScreen
import javax.inject.Inject

class MainHomeScreenViewModel @Inject constructor(

): BaseViewModel() {


    fun goToFilters(){
        FiltersScreen.rote(navController)
    }
}