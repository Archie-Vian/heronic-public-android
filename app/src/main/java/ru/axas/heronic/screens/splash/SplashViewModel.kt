package ru.axas.heronic.screens.splash

import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import ru.axas.heronic.base.utils.viewmodel.BaseViewModel
import ru.axas.heronic.data.local.DataStorePrefs
import ru.axas.heronic.screens.authorization.AuthorizationScreen
import ru.axas.heronic.screens.main_home.MainHomeScreen
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val prefs: DataStorePrefs
) : BaseViewModel() {

//    fun goNextScreen() {
//        viewModelScope.launch {
//            api.getMe(
//                flowStart = {},
//                flowError = {
//                    nextStepScreen(null)
//                },
//                flowMessage = {},
//                flowSuccess = {
//                    nextStepScreen(it)
//                })
//        }
//    }
//

    fun nextStepScreen(navController: NavHostController) = viewModelScope.launch {
        delay(1000)
        /*Исправить когда будет нормальная авторизация и получение пользователя*/
        if (prefs.UserData().get().firstname.isNullOrBlank()) {
            AuthorizationScreen.route(navController)
        } else {
            MainHomeScreen.route(navController)
        }

//        val flag = prefs.RefusalOfPolicy().get()
//        logD("flag = $flag")

//        gettingUser?.let { user ->
//            if (user.isFullRegistration()) {
//                analyzeSend()
//                MainHome.route(navController)
//                gDSetNewProfile(user)
//            }
//            else {
//                RegistrationAccount.route(navController)
//            }
//        } ?: run {
//            AuthorizationInterScreen.route(navController)
//        }
    }
}