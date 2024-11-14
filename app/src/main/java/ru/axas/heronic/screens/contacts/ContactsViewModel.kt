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
import ru.axas.heronic.screens.meeting.create.NewMeetingScreen
import ru.axas.heronic.screens.profile.detail.ProfileScreen
import javax.inject.Inject

data class ContactsScreenState(val users: List<User> = emptyList())

@HiltViewModel
class ContactsViewModel @Inject constructor(
    private val contactsUseCase: ProfileUseCase
) : BaseViewModel() {
    private var _viewState = MutableStateFlow(ContactsScreenState())
    val viewState = _viewState.asStateFlow()

    init {
        viewModelScope.launch {
            getContacts()
        }
    }

    private suspend fun getContacts() {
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

    fun goToProfile(userId: String) {
        // TODO
        // Желательно, чтобы на экране профиля можно было узнать inContacts
        // Чтобы получать актуальную информацию (иначе как её получать при удалении из контактов?)
        ProfileScreen.route(navController, userId, true)
    }
}