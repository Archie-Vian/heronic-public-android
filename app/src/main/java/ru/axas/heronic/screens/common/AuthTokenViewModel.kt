package ru.axas.heronic.screens.common

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.axas.heronic.base.utils.viewmodel.BaseViewModel
import ru.axas.heronic.data.local.DataStorePrefs
import javax.inject.Inject

data class AuthTokenState(
    val token: String?
)

@HiltViewModel
class AuthTokenViewModel @Inject constructor(
    private val prefs: DataStorePrefs
) : BaseViewModel() {

    private val _viewState = MutableStateFlow(AuthTokenState(null))
    val viewState = _viewState.asStateFlow()

    init {
        observeTokenUpdates()
    }

    private fun observeTokenUpdates() {
        viewModelScope.launch {
            prefs.TokenData().getTokenFlow()
                .collect { token ->
                    _viewState.update { it.copy(token = token) }
                }
        }
    }
}