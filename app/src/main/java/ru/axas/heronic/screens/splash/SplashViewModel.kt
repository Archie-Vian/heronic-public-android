package ru.axas.heronic.screens.splash


import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import ru.axas.heronic.base.utils.BaseViewModel
import ru.axas.heronic.base.utils.logD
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


    fun nextStepScreen() = viewModelScope.launch {
        delay(1000)
       /*Исправить когда будет нормальная авторизация и получение пользователя*/
        if (prefs.UserData().get().firstname.isNullOrBlank()){
            AuthorizationScreen.rote(navController)
        } else{
            MainHomeScreen.rote(navController)
        }

//        val flag = prefs.RefusalOfPolicy().get()
//        logD("flag = $flag")

//        gettingUser?.let { user ->
//            if (user.isFullRegistration()) {
//                analyzeSend()
//                MainHome.rote(navController)
//                gDSetNewProfile(user)
//            }
//            else {
//                RegistrationAccount.rote(navController)
//            }
//        } ?: run {
//            AuthorizationInterScreen.rote(navController)
//        }
    }
}

