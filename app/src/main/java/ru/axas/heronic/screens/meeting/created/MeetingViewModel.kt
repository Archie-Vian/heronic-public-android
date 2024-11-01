package ru.axas.heronic.screens.meeting.created

import android.content.Context
import android.graphics.Bitmap
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.axas.heronic.base.compose_items.utils.getMarkerAddressDetails
import ru.axas.heronic.base.utils.BaseViewModel
import ru.axas.heronic.domain.use_case.MeetingUseCase
import ru.axas.heronic.models.ui.SenseTag
import ru.axas.heronic.screens.meeting.created.model.Member
import javax.inject.Inject

sealed class MeetingScreenState {
    data object Init : MeetingScreenState()
    data class Success(
        val title: String,
        val price: Int,
        val description: String,
        val senses: List<SenseTag>,
        val date: String,
        val startTime: String,
        val endTime: String,
        val locationAddress: String,
        val locationName: String,
        val organizer: Member,
        val members: List<Member>,
        val expectMembers: List<Member>,
        val willCome: Boolean
    ) : MeetingScreenState()

    companion object {
        val mockState = Success(
            title = "Дегустация вин",
            price = 100,
            description = "Дорогие генацвале, приглашаем вас на дегустацию вин. " +
                    "Будет интересно и вкусно, ждём всех! Откройте для себя мир " +
                    "изысканных вин с нашей дегустацией! Мы предлагаем широкий " +
                    "выбор вин из разных уголков мира, чтобы удовлетворить вкус " +
                    "любого ценителя. Наши опытные сомелье помогут вам разобраться " +
                    "в ароматах, вкусах и текстурах каждого вина, научат правильно " +
                    "его дегустировать и сочетать с различными блюдами. Не упустите " +
                    "возможность окунуться в мир утонченных наслаждений и стать " +
                    "настоящих знатоком вин!",
            senses = listOf(
                "Музыка",
                "Дети",
                "Спорт",
                "Танцы",
                "Литература",
                "Пушкин",
                "Колотушкин",
                "Макрушкин",
                "Кружки",
                "Пушки",
                "Лопотушки"
            ).mapIndexed { index, name ->
                SenseTag(code = index.toString(), name = name, highlighted = false)
            },
            date = "25 октября 2023",
            startTime = "10:00",
            endTime = "12:00",
            locationAddress = "Campo das Cebolas 40, Lisboa",
            locationName = "Бумбараш",
            organizer = Member(
                id = "0",
                firstName = "Елизавета",
                lastName = "Долгоносова",
                about = "Модератор в попе вибратор",
                nickname = "Dolgonoss",
                isOrganizer = true,
            ),
            members = listOf(
                Member(
                    id = "1",
                    firstName = "Иван",
                    lastName = "Кринжатин",
                    about = "Клоун в очке Flow",
                    nickname = "Gomosek",
                ),
                Member(
                    id = "2",
                    firstName = "Родион",
                    lastName = "Макаронов",
                    nickname = "OldFagggot",
                    about = ""
                )
            ),
            expectMembers = listOf(
                Member(
                    id = "3",
                    firstName = "Старожилкин",
                    lastName = "Оксимирон",
                    about = "Мирон Янович a.k.a Пёс Хулиганович. Люблю кубики рубика",
                    nickname = "Miron228",
                ),
                Member(
                    id = "2",
                    firstName = "Экспектум",
                    lastName = "Патронус",
                    nickname = "HooliGun",
                    about = "Mew mew mew"
                )
            ),
            willCome = false
        )
    }
}

@HiltViewModel
class MeetingViewModel @Inject constructor(
    val meetingUseCase: MeetingUseCase
) : BaseViewModel() {
    //Шапка мероприятия
    private var _meetingHeader = MutableStateFlow<Bitmap?>(null)
    val meetingHeader = _meetingHeader.asStateFlow()

    private val _markerAddressDetail =
        MutableStateFlow<String>("")
    val markerAddressDetail = _markerAddressDetail.asStateFlow()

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
}