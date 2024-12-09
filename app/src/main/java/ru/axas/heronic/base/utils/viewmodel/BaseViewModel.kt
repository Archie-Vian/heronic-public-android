package ru.axas.heronic.base.utils.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavHostController
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import ru.axas.heronic.base.extensions.checkLifecycleResumed
import ru.axas.heronic.models.local.gDMessage

abstract class BaseViewModel : ViewModel() {

    fun popBackStack(navController: NavHostController) {
        navController.checkLifecycleResumed { navController.popBackStack() }
    }

    protected fun message(message: String) = viewModelScope.launch {
        gDMessage(message)
        delay(3000L)
        gDMessage(null)
    }
}