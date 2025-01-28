package ru.axas.heronic.screens.meeting.create

import android.content.Context
import androidx.compose.ui.text.input.TextFieldValue
import androidx.core.text.isDigitsOnly
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavHostController
import dagger.hilt.android.lifecycle.HiltViewModel
import id.zelory.compressor.Compressor
import id.zelory.compressor.constraint.default
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import ru.axas.heronic.base.compose_items.utils.getMarkerAddressDetails
import ru.axas.heronic.base.extensions.toDateWithGmtString
import ru.axas.heronic.base.utils.log.logE
import ru.axas.heronic.base.utils.viewmodel.BaseViewModel
import ru.axas.heronic.domain.use_case.MediaUseCase
import ru.axas.heronic.domain.use_case.MeetingUseCase
import ru.axas.heronic.domain.use_case.SenseUseCase
import ru.axas.heronic.models.api.CreateMeetingBody
import ru.axas.heronic.models.api.sense.CreateSenseBody
import ru.axas.heronic.models.api.sense.Sense
import ru.axas.heronic.models.local.gDLoaderStart
import ru.axas.heronic.models.local.gDLoaderStop
import ru.axas.heronic.models.ui.SenseTag
import ru.axas.heronic.screens.common.sense.screen.SensePickerCompatibleState
import ru.axas.heronic.screens.common.sense.screen.SenseScreenCompatibleViewModel
import ru.axas.video_compressor.VideoCompression
import ru.axas.video_compressor.VideoUtils
import java.io.File
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.coroutines.suspendCoroutine

enum class NewMeetingContentState {
    DESCRIPTION, PROMO, DETAILS, SENSES;

    companion object {
        private var currentIndex = 0

        private fun current() = entries[currentIndex]

        fun init(): NewMeetingContentState {
            return current()
        }

        fun next(): NewMeetingContentState {
            if (currentIndex + 1 < entries.size) currentIndex++ else currentIndex = 0
            return current()
        }

        fun prev(): NewMeetingContentState {
            if (currentIndex - 1 >= 0) currentIndex-- else currentIndex = entries.size - 1
            return current()
        }

        fun clear() {
            currentIndex = 0
        }
    }
}

data class NewMeetingScreenState(
    val contentState: NewMeetingContentState = NewMeetingContentState.DESCRIPTION,
    override val searchSenseTagValue: TextFieldValue = TextFieldValue(),
    val title: TextFieldValue = TextFieldValue(),
    val description: TextFieldValue = TextFieldValue(),
    val startDateMillis: Long? = null,
    val endDateMillis: Long? = null,
    val startTimeMillis: Long? = null,
    val endTimeMillis: Long? = null,
    val latitude: Double = .0,
    val longitude: Double = .0,
    val markerPlace: String = "",
    val customPlace: TextFieldValue = TextFieldValue(),
    val isValidated: Boolean = false,
    val isClosed: Boolean = false,
    val hasFee: Boolean = false,
    val fee: TextFieldValue = TextFieldValue(),
    val maxParticipants: TextFieldValue = TextFieldValue(),
    override val senseTags: List<SenseTag> = emptyList(),
    override val isSensesSearchResultEmpty: Boolean = false,
    val invitations: List<String> = emptyList(),
    val coverOriginalPath: String = "",
    val promoOriginalPath: String = "",
    val coverId: String = "",
    val promoId: String = ""
) : SensePickerCompatibleState

@OptIn(FlowPreview::class)
@HiltViewModel
class NewMeetingViewModel @Inject constructor(
    private val meetingUseCase: MeetingUseCase,
    private val senseUseCase: SenseUseCase,
    private val mediaUseCase: MediaUseCase,
) : BaseViewModel(), SenseScreenCompatibleViewModel {

    private val _viewState = MutableStateFlow(NewMeetingScreenState())
    val viewState = _viewState.asStateFlow()

    init {
        onCleared()

        viewModelScope.launch {
            viewState
                .debounce(500L)
                .map { it.searchSenseTagValue.text }
                .distinctUntilChanged()
                .collect {
                    getSenses(it)
                }
        }

        viewModelScope.launch {
            getSenses("")
        }
    }

    private suspend fun uploadCover(imagePath: String, context: Context): String {
        val type = "image/jpeg"
        val file = File(imagePath)
        val compressedImageFile = Compressor.compress(context, file) { default() }
        val imagePart: MultipartBody.Part = compressedImageFile.path.let { path ->
//            val imagePart: MultipartBody.Part = imagePath.let { path ->
            val pictureFile = File(path)
            logE("path = ${pictureFile.path}")
            logE("size = ${pictureFile.length() / 1024} KB")
            val requestBody: RequestBody = pictureFile.asRequestBody(type.toMediaTypeOrNull())

            MultipartBody.Part.createFormData(
                "file",
                pictureFile.name,
                requestBody
            )
        }
        var coverId = ""
        mediaUseCase.uploadAvatar(
            body = imagePart,
            startFlow = ::gDLoaderStart,
            messageFlow = ::message,
            errorFlow = ::gDLoaderStop,
            successFlow = { (newValue) ->
                //TODO: String resource
                message("Фото загружено (${compressedImageFile.length() / 1024} KB)\nID = $coverId")
                _viewState.update { state -> state.copy(coverId = newValue) }
                coverId = newValue
            }
        )
        return coverId
    }

    private suspend fun uploadPromo(
        videoPath: String,
        context: Context,
    ): String {
        val outputPath = suspendCoroutine { continuation ->
            val listener = object : VideoCompression.CompressionListener {
                override fun compressionFinished(
                    status: Int,
                    isVideo: Boolean,
                    fileOutputPath: String?
                ) {
                    if (status == VideoCompression.SUCCESS && fileOutputPath != null) {
                        val fileSize = VideoUtils.getFileSizeInMb(fileOutputPath)
                        //TODO: String resource
                        message("Компрессия завершена (${fileSize / 1024} KB)\nЗагрузка видео на сервер...")
                        continuation.resume(fileOutputPath)
                    } else {
                        //TODO: String resource
                        message("Компрессия провалена, status: $status, outputPath: $fileOutputPath")
                        continuation.resumeWithException(Exception("Компрессия провалена, status: $status, outputPath: $fileOutputPath"))
                    }
                }

                override fun onFailure(message: String?) {
                    //TODO: String resource
                    message("Компрессия провалена\n$message")
                    continuation.resumeWithException(Exception("Компрессия провалена, message: $message"))
                }

                override fun onProgress(progress: Int) {
                    //TODO: String resource
                    message("Компрессия... $progress%")
                }
            }
            VideoCompression().startCompressing(
                inputPath = videoPath,
                listener = listener
            )
        }

        val type = "video/mp4"
        val videoFile: File
        val videoPart: MultipartBody.Part = outputPath.let { path ->
            videoFile = File(path)
            logE("size = ${videoFile.length() / 1024} KB")
            val requestBody: RequestBody = videoFile.asRequestBody(type.toMediaTypeOrNull())

            MultipartBody.Part.createFormData(
                "file",
                videoFile.name,
                requestBody
            )
        }

        var promoId = ""
        mediaUseCase.uploadVideo(
            body = videoPart,
            startFlow = ::gDLoaderStart,
            messageFlow = ::message,
            errorFlow = ::gDLoaderStop,
            successFlow = { (newValue) ->
                //TODO: String resource
                message("Видео загружено (${videoFile.length() / 1024} KB)\nID = $newValue")
                _viewState.update { state -> state.copy(promoId = newValue) }
                promoId = newValue
            }
        )
        return promoId
    }

    fun updateCoverOriginalPath(newValue: String) {
        _viewState.update { it.copy(coverOriginalPath = newValue) }
    }

    fun updatePromoOriginalPath(newValue: String) {
        _viewState.update { it.copy(promoOriginalPath = newValue) }
    }

    private suspend fun getSenses(name: String) {
        var page = 0
        var newSenses: List<Sense>?
        do {
            newSenses = senseUseCase.getSenses(
                name = name,
                page = page,
                startFlow = ::gDLoaderStart,
                messageFlow = ::message,
                errorFlow = ::gDLoaderStop
            )
            if (newSenses != null) {
                _viewState.update { state ->
                    val selectedSenses = state.senseTags.filter { it.selected }.toMutableList()
                    val selectedSensesCodes = selectedSenses.map { it.code }
                    selectedSenses.apply {
                        if (page != 0) {
                            addAll(state.senseTags
                                .filter { it.code !in selectedSensesCodes }
                                .map { SenseTag(it.code, it.name) })
                        }
                        addAll(newSenses
                            .filter { it.code !in selectedSensesCodes }
                            .map { SenseTag(it.code, it.name) })
                    }
                    state.copy(senseTags = selectedSenses)
                }
            }
            page++
        } while (!newSenses.isNullOrEmpty())
    }

    override fun createSense(name: String) {
        val senses = viewState.value.senseTags.toMutableList()
        viewModelScope.launch {
            senseUseCase.createSense(
                CreateSenseBody(name),
                startFlow = ::gDLoaderStart,
                messageFlow = ::message,
                errorFlow = ::gDLoaderStop,
                successFlow = { newValue ->
                    _viewState.update {
                        senses.add(SenseTag(newValue.code, newValue.name))
                        it.copy(senseTags = senses)
                    }
                })
        }
    }

    fun makeMessage(message: String) {
        message(message)
    }

    fun updateTitle(newValue: TextFieldValue) {
        _viewState.update { it.copy(title = newValue) }
    }

    fun updateDescription(newValue: TextFieldValue) {
        _viewState.update { it.copy(description = newValue) }
    }

    fun updateStartDateMillis(newValue: Long) {
        _viewState.update { it.copy(startDateMillis = newValue) }
    }

    fun updateStartTimeMillis(newValue: Long) {
        _viewState.update { it.copy(startTimeMillis = newValue) }
    }

    fun updateEndDateMillis(newValue: Long) {
        _viewState.update { it.copy(endDateMillis = newValue) }
    }

    fun updateEndTimeMillis(newValue: Long) {
        _viewState.update { it.copy(endTimeMillis = newValue) }
    }

    fun updateCustomPlace(newValue: TextFieldValue) {
        _viewState.update { it.copy(customPlace = newValue) }
    }

    fun updateIsValidated(newValue: Boolean) {
        _viewState.update { it.copy(isValidated = newValue) }
    }

    fun updateIsClosed(newValue: Boolean) {
        _viewState.update { it.copy(isClosed = newValue) }
    }

    fun updateHasFee(newValue: Boolean) {
        _viewState.update { it.copy(hasFee = newValue) }
    }

    fun updateMaxParticipants(newValue: TextFieldValue) {
        _viewState.update { it.copy(maxParticipants = newValue) }
    }

    fun updateFee(newValue: TextFieldValue) {
        _viewState.update { it.copy(fee = newValue) }
    }

    fun updateLocation(newLatitude: Double, newLongitude: Double, context: Context) {
        viewModelScope.launch {
            getMarkerAddressDetails(
                lat = newLatitude,
                long = newLongitude,
                context = context,
                isLoading = {},
                isError = {},
                isSuccess = { address ->
                    _viewState.update {
                        it.copy(
                            latitude = newLatitude,
                            longitude = newLongitude,
                            markerPlace = address.getAddressLine(0)
                        )
                    }
                }
            )
        }
    }

    fun goToPromo() {
        val showMessage: () -> Unit
        val value = viewState.value
        val isSuccess = when {
            value.title.text.isBlank() -> {
                //TODO: String resource
                showMessage = { message("Введите заголовок") }
                false
            }

            value.description.text.isBlank() -> {
                //TODO: String resource
                showMessage = { message("Введите описание") }
                false
            }

            else -> {
                showMessage = {}
                true
            }
        }

        if (isSuccess) {
            nextState()
        } else {
            showMessage()
        }
    }

    fun createMeeting(context: Context, navController: NavHostController) {
        val showMessage: () -> Unit
        val state = viewState.value
        val isSuccess = when {
            state.startDateMillis == null -> {
                //TODO: String resource
                showMessage = { message("Укажите дату начала") }
                false
            }

            state.startTimeMillis == null -> {
                //TODO: String resource
                showMessage = { message("Укажите время начала") }
                false
            }

            state.endDateMillis == null -> {
                //TODO: String resource
                showMessage = { message("Укажите дату окончания") }
                false
            }

            state.endTimeMillis == null -> {
                //TODO: String resource
                showMessage = { message("Укажите время окончания") }
                false
            }

            state.markerPlace.isBlank() -> {
                //TODO: String resource
                showMessage = { message("Укажите адрес") }
                false
            }

            state.customPlace.text.isBlank() -> {
                //TODO: String resource
                showMessage = { message("Введите место") }
                false
            }

            state.maxParticipants.text.isBlank() -> {
                //TODO: String resource
                showMessage = { message("Введите максимальное количество участников") }
                false
            }

            !state.maxParticipants.text.isDigitsOnly() -> {
                //TODO: String resource
                showMessage = { message("Для участников используйте только цифры") }
                false
            }

            state.hasFee && state.fee.text.isBlank() -> {
                //TODO: String resource
                showMessage = { message("Введите сумму") }
                false
            }

            !state.fee.text.isDigitsOnly() -> {
                //TODO: String resource
                showMessage = { message("Для суммы используйте только цифры") }
                false
            }

            state.senseTags.all { !it.selected } -> {
                //TODO: String resource
                showMessage = { message("Выберите хотя бы 1 ценность") }
                false
            }

            else -> {
                //TODO: String resource
                showMessage = { message("Встреча создана") }
                true
            }
        }

        if (isSuccess) {
            viewModelScope.launch {
                val startDate = state.run {
                    (startDateMillis!! + startTimeMillis!! % (60 * 60 * 24) * 1000)
                        .toDateWithGmtString()
                }
                val endDate = state.run {
                    (endDateMillis!! + endTimeMillis!! % (60 * 60 * 24) * 1000)
                        .toDateWithGmtString()
                }
                val fee = if (state.hasFee) state.fee.text.toInt() else null
                val maxParticipants = state.maxParticipants.text.toInt()

                val coverId = uploadCover(state.coverOriginalPath, context)
                val promoId = uploadPromo(state.promoOriginalPath, context)

                logE("state.coverId = $coverId")
                logE("state.promoId = $promoId")
                meetingUseCase.createMeeting(
                    body = CreateMeetingBody(
                        name = state.title.text,
                        description = state.description.text,
                        startDate = startDate,
                        endDate = endDate,
                        latitude = state.latitude,
                        longitude = state.longitude,
                        place = state.customPlace.text,
                        isValidated = state.isValidated,
                        isClosed = state.isClosed,
                        fee = fee,
                        maxParticipants = maxParticipants,
                        senseTags = state.senseTags.filter { it.selected }.map { it.code },
                        invitations = state.invitations,
                        coverId = coverId,
                        promoId = promoId
                    ),
                    startFlow = ::gDLoaderStart,
                    messageFlow = ::message,
                    errorFlow = ::gDLoaderStop,
                    successFlow = {
                        showMessage()
                        popBackStack(navController)
                    }
                )
            }
        } else {
            showMessage()
        }
    }

    override fun selectSenseTag(code: String) {
        _viewState.update { state ->
            val senseTags = state.senseTags.map { value ->
                if (value.code == code) {
                    value.copy(selected = !value.selected)
                } else {
                    value
                }
            }
            state.copy(senseTags = senseTags)
        }
    }

    fun nextState() {
        _viewState.update {
            it.copy(contentState = NewMeetingContentState.next())
        }
    }

    override fun prevState() {
        _viewState.update {
            it.copy(contentState = NewMeetingContentState.prev())
        }
    }

    fun backToCalendar(navController: NavHostController) {
        popBackStack(navController)
    }

    override fun updateSearchSenseValue(newValue: TextFieldValue) {
        _viewState.update { it.copy(searchSenseTagValue = newValue) }
    }

    override fun onCleared() {
        NewMeetingContentState.clear()
        super.onCleared()
    }
}