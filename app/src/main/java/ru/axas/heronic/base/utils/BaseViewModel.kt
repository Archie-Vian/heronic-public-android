package ru.axas.heronic.base.utils

import android.app.Activity
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import ru.axas.heronic.base.extensions.getQualifiedName
import ru.axas.heronic.models.local.gDMessage

abstract class BaseViewModel : ViewModel() {

    protected lateinit var navController: NavHostController
    protected lateinit var entry: NavBackStackEntry

    fun initNavController(controller: NavHostController) {
        navController = controller
    }

    companion object {
        private val keyName = object {}::class.getQualifiedName
    }

    fun goBackStack() {
        navController.popBackStack()
    }

    fun initStartScreen(controller: NavHostController) {
        navController = controller
    }

    protected fun toastLong(activity: Activity, text: String) {
        Toast.makeText(activity, text, Toast.LENGTH_LONG).show()
    }

    protected fun message(message: String) = viewModelScope.launch {
        gDMessage(message)
        delay(3000L)
        gDMessage(null)
    }
}