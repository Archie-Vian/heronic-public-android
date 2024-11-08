package ru.axas.heronic.screens.main_home.notification

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.axas.heronic.base.utils.BaseViewModel
import ru.axas.heronic.domain.use_case.NotificationUseCase
import ru.axas.heronic.models.api.Author
import ru.axas.heronic.models.api.Notification.Info
import ru.axas.heronic.models.api.Notification.Invite
import ru.axas.heronic.models.local.gDLoaderStart
import ru.axas.heronic.models.local.gDLoaderStop
import javax.inject.Inject

data class NotificationScreenState(
    val notifications: List<Info> = emptyList(),
    val invites: List<Invite> = emptyList()
)

@HiltViewModel
class NotificationViewModel @Inject constructor(
    private val notificationUseCase: NotificationUseCase
) : BaseViewModel() {
    private var _viewState = MutableStateFlow(NotificationScreenState())
    val viewState = _viewState.asStateFlow()

    fun getNotifications() {
        viewModelScope.launch {
//            notificationUseCase.getNotifications(
//                startFlow = ::gDLoaderStart,
//                messageFlow = ::message,
//                errorFlow = ::gDLoaderStop,
//                successFlow = { value ->
//                    _viewState.update { it.copy(notifications = value) }
//                }
//            )
//            notificationUseCase.getInvites(
//                startFlow = ::gDLoaderStart,
//                messageFlow = ::message,
//                errorFlow = ::gDLoaderStop,
//                successFlow = { value ->
//                    _viewState.update { it.copy(invites = value) }
//                }
//            )
            _viewState.update {
                it.copy(
                    notifications = List(10) {
                        Info(id = it.toString(), eventName = "Событие №$it")
                    },
                    invites = List(10) {
                        Invite(
                            id = (it + 20).toString(), eventName = "Приглашение №$it", author = Author(
                                id = it.toString(),
                                fullName = "Иван",
                                status = "Временный",
                                nickname = "Sequence"
                            ),
                            date = "12.12.21"
                        )
                    }
                )
            }
        }
    }
}