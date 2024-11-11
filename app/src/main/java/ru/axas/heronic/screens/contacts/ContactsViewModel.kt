package ru.axas.heronic.screens.contacts

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.axas.heronic.base.utils.BaseViewModel
import ru.axas.heronic.domain.use_case.ProfileUseCase
import ru.axas.heronic.models.local.gDLoaderStart
import ru.axas.heronic.models.local.gDLoaderStop
import ru.axas.heronic.screens.contacts.model.User
import javax.inject.Inject

data class ContactsScreenState(val users: List<User> = emptyList())

@HiltViewModel
class ContactsViewModel @Inject constructor(
    private val contactsUseCase: ProfileUseCase
) : BaseViewModel() {
    private var _viewState = MutableStateFlow(ContactsScreenState())
    val viewState = _viewState.asStateFlow()

    init {
        getMeetings()
    }

    private fun getMeetings() {
        viewModelScope.launch {
            contactsUseCase.getContacts(
                startFlow = ::gDLoaderStart,
                messageFlow = ::message,
                errorFlow = ::gDLoaderStop,
                successFlow = { value ->
                    _viewState.update {
                        it.copy(users = value.map {
                            User(
                                id = it.id,
                                fullName = it.fullName,
                                status = it.status,
                                nickname = it.nickname,
                                avatarId = it.avatarId
                            )
                        })
                    }
                }
            )
        }
    }

//    fun leaveMeeting(meetingId: String) {
//        viewModelScope.launch {
//            contactsUseCase.leaveMeeting(
//                meetingId = meetingId,
//                startFlow = ::gDLoaderStart,
//                messageFlow = ::message,
//                errorFlow = ::gDLoaderStop,
//                successFlow = {
//                    message("Встреча удалена из календаря")
//                }
//            )
//
//            contactsUseCase.getMeetings(
//                startFlow = ::gDLoaderStart,
//                messageFlow = ::message,
//                errorFlow = ::gDLoaderStop,
//                successFlow = { newValue ->
//                    _viewState.update { state ->
//                        ContactsScreenState(meetings = newValue)
//                    }
//                }
//            )
//        }
//
//        // можно тут делать запрос на получение обновленных данных (getMeetings)
//        // либо удалять локально + Launched effect на список
//    }

//    fun goToNewMeeting() {
//        NewMeetingScreen.route(navController)
//    }
}