package ru.axas.heronic.screens.main_home.notifications

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.axas.heronic.base.utils.BaseViewModel
import ru.axas.heronic.domain.use_case.UseCaseNotification
import ru.axas.heronic.models.api.Notification.NotificationInfo
import ru.axas.heronic.models.api.Notification.NotificationInvite
import ru.axas.heronic.models.local.gDLoaderStart
import ru.axas.heronic.models.local.gDLoaderStop
import javax.inject.Inject

sealed class NotificationScreenState {
    data object Init : NotificationScreenState()
    data class Success(
        val notifications: List<NotificationInfo> = emptyList(),
        val invites: List<NotificationInvite> = emptyList()
    ) : NotificationScreenState()
}

@HiltViewModel
class NotificationViewModel @Inject constructor(
    private val notificationUseCase: UseCaseNotification
) : BaseViewModel() {

    private var _viewState = MutableStateFlow<NotificationScreenState>(NotificationScreenState.Init)
    val viewState = _viewState.asStateFlow()

    fun getNotifications() {
        viewModelScope.launch {
            // Потом вернуть

//            notificationUseCase.getNotifications(
//                startFlow = ::gDLoaderStart,
//                messageFlow = ::message,
//                errorFlow = ::gDLoaderStop,
//                successFlow = { value ->
//                    _viewState.update { NotificationScreenState.Success(notifications = value) }
//                }
//            )
//            notificationUseCase.getInvites(
//                startFlow = ::gDLoaderStart,
//                messageFlow = ::message,
//                errorFlow = ::gDLoaderStop,
//                successFlow = { value ->
//                    _viewState.update { NotificationScreenState.Success(invites = value) }
//                }
//            )
            _viewState.update {
                NotificationScreenState.Success(
                    notifications = List(24) {
                        NotificationInfo(id = it.toString(), eventName = "Событие №$it")
                    }
                )
            }
        }
    }
}