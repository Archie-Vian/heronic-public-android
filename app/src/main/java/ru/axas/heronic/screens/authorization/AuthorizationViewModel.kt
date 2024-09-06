package ru.axas.heronic.screens.authorization

import androidx.lifecycle.viewModelScope
import androidx.navigation.NavGraph.Companion.findStartDestination
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CompletableJob
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.axas.heronic.base.utils.BaseViewModel
import ru.axas.heronic.main.GraphApp
import ru.axas.heronic.models.local.StatusCode
import ru.axas.heronic.models.local.gDLoaderStop
import javax.inject.Inject

@HiltViewModel
class AuthorizationViewModel @Inject constructor(
//    private val api: UseCaseEntry,
//    private val prefs: DataStorePrefs
): BaseViewModel() {
    private var viewModelJob: CompletableJob? = null

    private val _resetCounterValue = MutableStateFlow("00")
    val resetCounterValue = _resetCounterValue.asStateFlow()

    private val _phoneSuccessForeSend = MutableStateFlow("")
    val phoneSuccessForeSend = _phoneSuccessForeSend.asStateFlow()

    private val _phoneSuccessOld = MutableStateFlow("")
    val phoneSuccessOld = _phoneSuccessOld.asStateFlow()

    private val _codeSuccessForeSend = MutableStateFlow("")
    val codeSuccessForeSend = _codeSuccessForeSend.asStateFlow()

    private var _viewModelScope: CoroutineScope? = null

    private fun getViewModelScope(): CoroutineScope {
        if (_viewModelScope == null) {
            _viewModelScope = viewModelScope
        }
        return _viewModelScope!!
    }

    override fun onCleared() {
        super.onCleared()
        _viewModelScope = null
    }

//    private fun analyzeSend() = viewModelScope.launch {
//        analysis.sendLoginAnalytics()
//    }
//    fun goToNotRegistration() {
//        analyzeSend()
//        MainHome.rote(navController)
//    //        if (api.isViewOnBoarding()){
//    //            MainHome.rote(navController)
//    //        } else {
//    //            OnBoarding.rote(navController, true)
//    //        }
//        onCleared()
//    }


//    fun sendPhone(phone: String) = getViewModelScope().launch {
//        api.verificationSendPhone(
//            tel = phone,
//            startFlow = ::gDLoaderStart,
//            messageFlow = ::message,
//            errorFlow = ::gDLoaderStop,
//            successFlow = {
//                gDLoaderStop()
//                _phoneSuccessForeSend.value = phone
//                _phoneSuccessOld.value = phone
//                _codeSuccessForeSend.value = it.code
//            }
//        )
//    }

    fun clearPhoneAndCode() {
        _phoneSuccessForeSend.value = ""
        _codeSuccessForeSend.value = ""
    }

//    fun sendCode(code: String, status: StatusCode) {
//        when (status) {
//            StatusCode.NO_READY -> restartCounter()
//            StatusCode.GO_SEND_AGAIN -> {
//                sendPhone()
//                restartCounter()
//            }
//            StatusCode.SEND -> sendCode(code)
//        }
//    }

//    private fun sendCode(code: String) = getViewModelScope().launch {
//        val phone = _phoneSuccessForeSend.value
//        if (phone.isEmpty()) return@launch
//        api.signIn(
//            tel = phone,
//            code = code,
//            startFlow = {},
//            messageFlow = ::message,
//            errorFlow = {},
//            successFlow = { newUser ->
//                _phoneSuccessForeSend.value = ""
//                _codeSuccessForeSend.value = ""
//                _phoneSuccessOld.value = ""
//                if (newUser.user.isFullRegistration()) {
//                    prefs.updateLocalData {localData ->
//                        localData.copy(
//                            user = newUser.user,
//                            token = newUser.access_token
//                        )
//                    }
//                    navController.navigate(GraphApp.MAIN_GRAPH.name) {
//                        val id = navController.graph.findStartDestination().id
//                        popUpTo(id) { saveState = true }
//                        launchSingleTop = true
//                        restoreState = true
//                    }
//                } else {
//                    RegistrationAccount.rote(navController)
//                }
//
//            })
//        onCleared()
//    }

//    private fun sendPhone() = getViewModelScope().launch {
//        val phone = _phoneSuccessForeSend.value
//        if (phone.isNotEmpty()) api.verificationSendPhone(
//            tel = phone,
//            startFlow = {},
//            messageFlow = ::message,
//            errorFlow = {},
//            successFlow = {
//                _codeSuccessForeSend.value = it.code
//            }
//        )
//    }

    fun restartCounter() {
        viewModelJob?.cancel()
        viewModelJob = null
        var counterSec = 59
        viewModelJob = SupervisorJob()
        CoroutineScope(Dispatchers.Main + viewModelJob!!).launch {
            while (true) {
                val sec = counterSec % 60
                _resetCounterValue.value = "%02d".format(sec)
                counterSec--
                if (counterSec == -1) break
                delay(1000)
            }
        }
    }

}