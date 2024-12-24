package ru.axas.heronic.screens.meeting.detail

import android.content.Context
import androidx.lifecycle.viewModelScope
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.axas.heronic.base.compose_items.utils.getMarkerAddressDetails
import ru.axas.heronic.base.utils.viewmodel.BaseViewModel
import ru.axas.heronic.data.local.DataStorePrefs
import ru.axas.heronic.domain.use_case.MeetingUseCase
import ru.axas.heronic.models.api.MeetingDetails
import ru.axas.heronic.models.local.gDLoaderStart
import ru.axas.heronic.models.local.gDLoaderStop

data class MeetingScreenState(
    val meeting: MeetingDetails? = null,
    val locationByLatLng: String? = null,
    val willCome: Boolean? = null,
    val token: String = "",
    val myId: String = ""
) {
//    companion object {
//        val mock = MeetingScreenState(
//            title = "Дегустация вин",
//            price = 100,
//            description = "Дорогие генацвале, приглашаем вас на дегустацию вин. " +
//                    "Будет интересно и вкусно, ждём всех! Откройте для себя мир " +
//                    "изысканных вин с нашей дегустацией! Мы предлагаем широкий " +
//                    "выбор вин из разных уголков мира, чтобы удовлетворить вкус " +
//                    "любого ценителя. Наши опытные сомелье помогут вам разобраться " +
//                    "в ароматах, вкусах и текстурах каждого вина, научат правильно " +
//                    "его дегустировать и сочетать с различными блюдами. Не упустите " +
//                    "возможность окунуться в мир утонченных наслаждений и стать " +
//                    "настоящих знатоком вин!",
//            senses = listOf(
//                "Музыка",
//                "Дети",
//                "Спорт",
//                "Танцы",
//                "Литература",
//                "Пушкин",
//                "Колотушкин",
//                "Макрушкин",
//                "Кружки",
//                "Пушки",
//                "Лопотушки"
//            ).mapIndexed { index, name ->
//                SenseTag(code = index.toString(), name = name)
//            },
//            date = "25 октября 2023",
//            startTime = "10:00",
//            endTime = "12:00",
//            locationAddress = "Campo das Cebolas 40, Lisboa",
//            locationName = "Бумбараш",
//            organizer = Member(
//                id = "0",
//                firstName = "Елизавета",
//                lastName = "Долгоносова",
//                about = "Модератор в попе вибратор",
//                nickname = "Dolgonoss",
//                isOrganizer = true,
//            ),
//            members = listOf(
//                Member(
//                    id = "1",
//                    firstName = "Иван",
//                    lastName = "Кринжатин",
//                    about = "Клоун в очке Flow",
//                    nickname = "Gomosek",
//                ),
//                Member(
//                    id = "2",
//                    firstName = "Родион",
//                    lastName = "Макаронов",
//                    nickname = "OldFagggot",
//                    about = ""
//                )
//            ),
//            expectMembers = listOf(
//                Member(
//                    id = "3",
//                    firstName = "Старожилкин",
//                    lastName = "Оксимирон",
//                    about = "Мирон Янович a.k.a Пёс Хулиганович. Люблю кубики рубика",
//                    nickname = "Miron228",
//                ),
//                Member(
//                    id = "2",
//                    firstName = "Экспектум",
//                    lastName = "Патронус",
//                    nickname = "HooliGun",
//                    about = "Mew mew mew"
//                )
//            ),
//            willCome = false
//        )
//    }
}

@HiltViewModel(assistedFactory = MeetingViewModel.Factory::class)
class MeetingViewModel @AssistedInject constructor(
    val meetingUseCase: MeetingUseCase,
    @Assisted val meetingId: String,
    prefs: DataStorePrefs
) : BaseViewModel() {

    private val _viewState = MutableStateFlow(
        MeetingScreenState(
            token = prefs.TokenData().getToken() ?: "",
            myId = prefs.UserData().get().id ?: ""
        )
    )
    val viewState = _viewState.asStateFlow()

    private val _markerAddressDetail = MutableStateFlow("")
    val markerAddressDetail = _markerAddressDetail.asStateFlow()

    init {
        getMeetingDetails()
    }

    private fun getMeetingDetails() {
        viewModelScope.launch {
            meetingUseCase.getMeetingDetails(
                meetingId = meetingId,
                startFlow = ::gDLoaderStart,
                messageFlow = ::message,
                errorFlow = ::gDLoaderStop,
                successFlow = { value ->
                    _viewState.update { it.copy(meeting = value) }
                }
            )
        }
    }

    fun getMarkerAddress(lat: Double, long: Double, context: Context) = viewModelScope.launch {
        getMarkerAddressDetails(
            lat = lat,
            long = long,
            context = context,
            isLoading = {},
            isError = {},
            isSuccess = { address ->
                _markerAddressDetail.value = address.getAddressLine(0)
            })
    }

    fun saveMeetingDescription(title: String, description: String) {
//        _meetingTitle.value = title
//        _meetingDescription.value = description
    }

    fun makeMessage(message: String) {
        message(message)
    }

    fun isMe(): Boolean {
        val state = viewState.value
        return state.myId == state.meeting?.author?.id
    }

    @AssistedFactory
    interface Factory {
        fun create(meetingId: String): MeetingViewModel
    }
}