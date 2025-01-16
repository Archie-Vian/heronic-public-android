package ru.axas.heronic.screens.main_home.notification

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.axas.heronic.base.utils.pagination.BasePagination
import ru.axas.heronic.base.utils.viewmodel.BaseViewModel
import ru.axas.heronic.data.local.DataStorePrefs
import ru.axas.heronic.domain.use_case.NotificationUseCase
import ru.axas.heronic.models.api.Notification.Info
import ru.axas.heronic.models.api.Notification.Invite
import ru.axas.heronic.models.local.gDLoaderStart
import ru.axas.heronic.models.local.gDLoaderStop
import javax.inject.Inject

data class NotificationScreenState(
    val notifications: List<Info> = emptyList(),
    val invites: List<Invite> = emptyList(),
    val token: String = ""
)

@HiltViewModel
class NotificationViewModel @Inject constructor(
    private val notificationUseCase: NotificationUseCase,
    prefs: DataStorePrefs
) : BaseViewModel() {

    private var _viewState = MutableStateFlow(
        NotificationScreenState(
            token = prefs.TokenData().getToken() ?: ""
        )
    )
    val viewState = _viewState.asStateFlow()

    suspend fun getNotifications() {
        val pagerNotifications = BasePagination(
            scope = viewModelScope,
            unit = { hasNext, total ->
                notificationUseCase.getNotifications(
                    page =
                )
            }
        )
        notificationUseCase.getNotifications(
            startFlow = ::gDLoaderStart,
            messageFlow = ::message,
            errorFlow = ::gDLoaderStop,
            successFlow = { value ->
                _viewState.update { it.copy(notifications = value) }
            }
        )
        notificationUseCase.getInvites(
            startFlow = ::gDLoaderStart,
            messageFlow = ::message,
            errorFlow = ::gDLoaderStop,
            successFlow = { value ->
                _viewState.update { it.copy(invites = value) }
            }
        )
//            _viewState.update {
//                it.copy(
//                    notifications = buildList {
//                        addAll(it.notifications)
//                        addAll(List(2) {
//                            Info(
//                                id = it.toString(),
//                                eventName = "Событие №$it"
//                            )
//                        })
//                    },
//                    invites = buildList {
//                        addAll(it.invites)
//                        addAll(List(2) {
//                            Invite(
//                                id = (it + 20).toString(),
//                                eventName = "Приглашение №$it",
//                                author = Author(
//                                    id = it.toString(),
//                                    fullName = "Иван",
//                                    status = "Временный",
//                                    nickname = "Sequence"
//                                ),
//                                date = "12.12.21"
//                            )
//                        })
//                    }
//                )
//            }
    }

    fun dismissInvite(inviteId: String) {
        viewModelScope.launch {
            notificationUseCase.dismissInvite(
                inviteId = inviteId,
                startFlow = ::gDLoaderStart,
                messageFlow = ::message,
                errorFlow = ::gDLoaderStop,
                successFlow = {
                    message("Вы отклонили приглашение")
                }
            )
            getNotifications()
        }
    }

    fun acceptInvite(inviteId: String) {
        viewModelScope.launch {
            notificationUseCase.acceptInvite(
                inviteId = inviteId,
                startFlow = ::gDLoaderStart,
                messageFlow = ::message,
                errorFlow = ::gDLoaderStop,
                successFlow = {
                    message("Вы приняли приглашение")
                }
            )
            getNotifications()
        }
    }
}