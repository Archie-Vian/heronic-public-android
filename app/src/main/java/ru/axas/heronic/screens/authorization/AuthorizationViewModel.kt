package ru.axas.heronic.screens.authorization

import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CompletableJob
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.axas.heronic.base.utils.viewmodel.BaseViewModel
import ru.axas.heronic.data.local.DataStorePrefs
import ru.axas.heronic.domain.use_case.EntryUseCase
import ru.axas.heronic.models.api.User
import ru.axas.heronic.models.local.StatusCode
import ru.axas.heronic.models.local.gDLoaderStart
import ru.axas.heronic.models.local.gDLoaderStop
import ru.axas.heronic.screens.main_home.MainHomeScreen
import ru.axas.heronic.screens.registration.RegistrationScreen
import java.util.regex.Pattern
import javax.inject.Inject

@HiltViewModel
class AuthorizationViewModel @Inject constructor(
    private val api: EntryUseCase,
    private val prefs: DataStorePrefs
) : BaseViewModel() {
    private var viewModelJob: CompletableJob? = null

    private val _resetCounterValue = MutableStateFlow("00")
    val resetCounterValue = _resetCounterValue.asStateFlow()

    private val _phoneSuccessForeSend = MutableStateFlow("")
    val phoneSuccessForeSend = _phoneSuccessForeSend.asStateFlow()

    private val _phoneSuccessOld = MutableStateFlow("")
    val phoneSuccessOld = _phoneSuccessOld.asStateFlow()

    private val _codeSuccessForeSend = MutableStateFlow(false)
    val codeSuccessForeSend = _codeSuccessForeSend.asStateFlow()

    private val _isCheekedTerms = MutableStateFlow(false)
    val isCheekedTerms = _isCheekedTerms.asStateFlow()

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

    fun changeChecked() {
        _isCheekedTerms.value = !_isCheekedTerms.value
    }

    fun login(
        login: String,
        password: String,
        navController: NavHostController
    ) = getViewModelScope().launch {
        if (login.isBlank() || password.isBlank()) {
            message("Введите логин и пароль")
        } else {
            api.logIn(
                login,
                password,
                startFlow = ::gDLoaderStart,
                messageFlow = ::message,
                errorFlow = ::gDLoaderStop,
                successFlow = { token, user ->
                    gDLoaderStop()
                    prefs.TokenData().putToken(token)
                    prefs.UserData().update { user }
                    MainHomeScreen.route(navController)
                }
            )
        }
    }

    fun sendPhone(phone: String) = getViewModelScope().launch {
        val pattern: Pattern =
            Pattern.compile("^((8|\\+7)[\\- ]?)?(\\(?\\d{3}\\)?[\\- ]?)?[\\d\\- ]{7,10}$")
        if (!pattern.matcher(phone).matches()) {
            message("Некорректный номер телефона")
        } else if (!_isCheekedTerms.value) {
            message("Подтвердите согласие на обработку данных")
        } else {
            api.smsRequest(
                tel = phone,
                startFlow = ::gDLoaderStart,
                messageFlow = ::message,
                errorFlow = ::gDLoaderStop,
                successFlow = {
                    gDLoaderStop()
                    _phoneSuccessForeSend.value = phone
                    _phoneSuccessOld.value = phone
                    _codeSuccessForeSend.value = true
                }
            )
//            _phoneSuccessForeSend.value = phone
//            _phoneSuccessOld.value = phone
//            _codeSuccessForeSend.value = true
        }
    }

    fun clearPhoneAndCode() {
        _phoneSuccessForeSend.value = ""
        _codeSuccessForeSend.value = false
    }

    fun sendCode(
        code: String,
        status: StatusCode,
        navController: NavHostController
    ) {
        when (status) {
            StatusCode.NO_READY -> restartCounter()
            StatusCode.GO_SEND_AGAIN -> {
                sendPhone()
                restartCounter()
            }

            StatusCode.SEND -> sendCode(code, navController)
        }
    }

    private fun sendCode(
        code: String,
        navController: NavHostController
    ) = getViewModelScope().launch {
        val phone = _phoneSuccessForeSend.value
        if (phone.isEmpty()) return@launch
        api.smsCodeInput(
            tel = phone,
            code = code,
            startFlow = {},
            messageFlow = ::message,
            errorFlow = {},
            successFlow = { newHash ->
                _phoneSuccessForeSend.value = ""
                _codeSuccessForeSend.value = false
                _phoneSuccessOld.value = ""
                prefs.putHash(newHash.code)
                prefs.UserData().update { User(phoneNumber = phone) }
                RegistrationScreen.route(navController)
            })
        onCleared()
    }

    private fun sendPhone() = getViewModelScope().launch {
        val phone = _phoneSuccessForeSend.value
        if (phone.isNotEmpty())
            api.smsRequest(
                tel = phone,
                startFlow = {},
                messageFlow = ::message,
                errorFlow = {},
                successFlow = {}
            )
    }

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