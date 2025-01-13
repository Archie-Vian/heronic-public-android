package ru.axas.heronic.screens.idea.edit

import android.content.Context
import android.net.Uri
import android.webkit.MimeTypeMap
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavHostController
import dagger.hilt.android.lifecycle.HiltViewModel
import id.zelory.compressor.Compressor
import id.zelory.compressor.constraint.default
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import ru.axas.heronic.base.utils.log.logE
import ru.axas.heronic.base.utils.viewmodel.BaseViewModel
import ru.axas.heronic.data.local.DataStorePrefs
import ru.axas.heronic.domain.use_case.IdeaUseCase
import ru.axas.heronic.domain.use_case.MediaUseCase
import ru.axas.heronic.domain.use_case.ProfileUseCase
import ru.axas.heronic.domain.use_case.SenseUseCase
import ru.axas.heronic.models.api.idea.IdeaContact
import ru.axas.heronic.models.api.idea.IdeaContactRequestBody
import ru.axas.heronic.models.api.idea.IdeaPrinciple
import ru.axas.heronic.models.api.idea.IdeaPrincipleRequestBody
import ru.axas.heronic.models.api.idea.IdeaRequestBody
import ru.axas.heronic.models.api.idea.IdeaResource
import ru.axas.heronic.models.api.idea.IdeaResourceRequestBody
import ru.axas.heronic.models.api.sense.CreateSenseBody
import ru.axas.heronic.models.local.IdeaDetailsType
import ru.axas.heronic.models.local.gDLoaderStart
import ru.axas.heronic.models.local.gDLoaderStop
import ru.axas.heronic.models.ui.SenseTag
import ru.axas.heronic.models.ui.User
import ru.axas.heronic.screens.common.sense.screen.SensePickerCompatibleState
import ru.axas.heronic.screens.common.sense.screen.SenseScreenCompatibleViewModel
import ru.axas.heronic.screens.common.user.UserPickerCompatibleState
import ru.axas.heronic.screens.common.user.UserScreenCompatibleViewModel
import ru.axas.heronic.screens.profile.detail.ProfileScreen
import java.io.File
import java.util.stream.Collectors
import java.util.stream.Stream
import javax.inject.Inject

enum class NewIdeaContentState {
    DESCRIPTION, SENSES, DETAILS, CONTACTS;

    companion object {
        private var currentIndex = 2

        private fun current() = entries[currentIndex]

        fun init(): NewIdeaContentState {
            return current()
        }

        fun next(): NewIdeaContentState {
            if (currentIndex + 1 < entries.size) currentIndex++ else currentIndex = 0
            return current()
        }

        fun prev(): NewIdeaContentState {
            if (currentIndex - 1 >= 0) currentIndex-- else currentIndex = entries.size - 1
            return current()
        }

        fun clear() {
            currentIndex = 2
        }
    }
}

data class NewIdeaScreenState(
    val contentState: NewIdeaContentState = NewIdeaContentState.DETAILS,
    val selectedDetailsType: IdeaDetailsType = IdeaDetailsType.PRINCIPLES,
    override val searchSenseTagValue: TextFieldValue = TextFieldValue(),
    override val searchUserValue: TextFieldValue = TextFieldValue(),
    val code: String? = "OCHMT",
    val title: TextFieldValue = TextFieldValue(),
    val description: TextFieldValue = TextFieldValue(),
    override val senseTags: List<SenseTag> = emptyList(),
    override val users: List<User> = emptyList(),
    val principles: List<IdeaPrinciple> = emptyList(),
    val resources: List<IdeaResource> = emptyList(),
    val contacts: List<IdeaContact> = emptyList(),
    override val isSensesSearchResultEmpty: Boolean = false,
    val coverOriginalPath: String = "",
    val coverId: String = "",
    override val token: String
) : SensePickerCompatibleState, UserPickerCompatibleState

@HiltViewModel
class NewIdeaViewModel @Inject constructor(
    private val ideaUseCase: IdeaUseCase,
    private val senseUseCase: SenseUseCase,
    private val mediaUseCase: MediaUseCase,
    private val profileUseCase: ProfileUseCase,
    prefs: DataStorePrefs
) : BaseViewModel(), SenseScreenCompatibleViewModel, UserScreenCompatibleViewModel {

    private val _viewState = MutableStateFlow(
        NewIdeaScreenState(
            token = prefs.TokenData().getToken() ?: ""
        )
    )

    val viewState = _viewState.asStateFlow()

    private var jobSearch: Job? = null

    init {
        onCleared()
        viewModelScope.launch {
            getSenses("")
            getContacts("")
        }
    }

    fun createIdea() {
        val showMessage: () -> Unit
        val state = viewState.value
        val isSuccess = when {
            else -> {
                //TODO: String resource
                showMessage = { message("Идея создана") }
                true
            }
        }

        if (isSuccess) {
            viewModelScope.launch {
                ideaUseCase.createIdea(
                    body = IdeaRequestBody(
                        name = state.title.text,
                        description = state.description.text,
                        senseTags = state.senseTags.filter { it.selected }.map { it.code }
                    ),
                    startFlow = ::gDLoaderStart,
                    messageFlow = ::message,
                    errorFlow = ::gDLoaderStop,
                    successFlow = { idea ->
                        showMessage()
                        _viewState.update {
                            it.copy(code = idea.code)
                        }
                        nextState()
                        nextState()
                    }
                )
            }
        } else {
            showMessage()
        }
    }

    private suspend fun getSenses(name: String) {
        senseUseCase.getSenses(
            name = name,
            startFlow = ::gDLoaderStart,
            messageFlow = ::message,
            errorFlow = ::gDLoaderStop,
            successFlow = { newValue ->
                _viewState.update { state ->
                    val selectedSenses = state.senseTags.filter { it.selected }.toMutableList()
                    val selectedSensesCodes = selectedSenses.map { it.code }
                    selectedSenses.addAll(
                        newValue
                            .filter { !selectedSensesCodes.contains(it.code) }
                            .map { SenseTag(it.code, it.name) }
                    )
                    state.copy(
                        senseTags = selectedSenses,
                        isSensesSearchResultEmpty = newValue.isEmpty()
                    )
                }
            }
        )
    }

    private suspend fun getContacts(name: String) {
        profileUseCase.getContacts(
            name = name,
            startFlow = ::gDLoaderStart,
            messageFlow = ::message,
            errorFlow = ::gDLoaderStop,
            successFlow = { value ->
                _viewState.update { state ->
                    state.copy(users = value.map { user ->
                        User(
                            id = user.id,
                            fullName = user.fullName,
                            status = user.status,
                            nickname = user.nickname,
                            avatarId = user.avatarId
                        )
                    })
                }
            }
        )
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
                        it.copy(senseTags = senses, isSensesSearchResultEmpty = false)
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
            it.copy(contentState = NewIdeaContentState.next())
        }
    }

    override fun prevState() {
        _viewState.update {
            it.copy(contentState = NewIdeaContentState.prev())
        }
    }

    fun backToCalendar(navController: NavHostController) {
        popBackStack(navController)
    }

    override fun updateSearchSenseValue(newValue: TextFieldValue) {
        jobSearch?.cancel()
        jobSearch = viewModelScope.launch {
            _viewState.update { it.copy(searchSenseTagValue = newValue) }
            delay(500L)
            getSenses(newValue.text)
        }
    }

    override fun updateSearchUserValue(newValue: TextFieldValue) {
        jobSearch?.cancel()
        jobSearch = viewModelScope.launch {
            _viewState.update { it.copy(searchUserValue = newValue) }
            delay(500L)
            getContacts(newValue.text)
        }
    }

    override fun selectUser(id: String) {
        _viewState.update { state ->
            val users = state.users.map { value ->
                if (value.id == id) {
                    if (value.selected) {
                        viewModelScope.launch {
                            removeContact(value.id)
                        }
                    } else {
                        viewModelScope.launch {
                            addContact(value.id)
                        }
                    }
                    value.copy(selected = !value.selected)
                } else {
                    value
                }
            }
            state.copy(users = users)
        }
    }

    private suspend fun addContact(id: String) {
        val value = viewState.value

        ideaUseCase.addContact(ideaId = value.code!!,
            body = IdeaContactRequestBody(
                userId = id,
                title = "",
                position = value.contacts.size + 1
            ),
            startFlow = ::gDLoaderStart,
            messageFlow = ::message,
            errorFlow = ::gDLoaderStop,
            successFlow = { contact ->
                _viewState.update { state ->
                    state.copy(
                        contacts = Stream.concat(value.contacts.stream(), Stream.of(contact))
                            .collect(Collectors.toList())
                    )
                }
            })
    }

    private suspend fun removeContact(id: String) {
        val value = viewState.value

        ideaUseCase.deleteContact(ideaId = value.code!!,
            userId = id,
            startFlow = ::gDLoaderStart,
            messageFlow = ::message,
            errorFlow = ::gDLoaderStop,
            successFlow = {
                _viewState.update { state ->
                    state.copy(contacts = value.contacts.filter {
                        it.user.id != id
                    })
                }
            }
        )
    }

    override fun lookupUser(navController: NavHostController, userId: String) {
        ProfileScreen.route(navController, userId)
    }

    fun goToDetails() {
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

            value.senseTags.all { !it.selected } -> {
                //TODO: String resource
                showMessage = { message("Выберите хотя бы 1 ценность") }
                false
            }

            else -> {
                showMessage = {}
                true
            }
        }

        if (isSuccess) {
            createIdea()
        } else {
            showMessage()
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

    fun goToProfile(userId: String, navController: NavHostController) {
        ProfileScreen.route(navController, userId)
    }

    fun addPrinciple() {
        val state = viewState.value
        viewModelScope.launch {
            ideaUseCase.addPrinciple(ideaId = state.code!!,
                IdeaPrincipleRequestBody(
                    name = "Принцип ${state.principles.size + 1}",
                    description = "Текст принципа",
                    position = state.principles.size + 1
                ),
                startFlow = ::gDLoaderStart,
                messageFlow = ::message,
                errorFlow = ::gDLoaderStop,
                successFlow = { newValue ->
                    _viewState.update { state ->
                        state.copy(
                            principles = Stream.concat(
                                state.principles.stream(), Stream.of(
                                    IdeaPrinciple(
                                        id = newValue.id,
                                        name = newValue.name,
                                        description = newValue.description,
                                        position = newValue.position
                                    )
                                )
                            ).collect(Collectors.toList())
                        )
                    }
                }
            )
        }
    }

    fun addResource() {
        val state = viewState.value
        viewModelScope.launch {
            ideaUseCase.addResource(ideaId = state.code!!,
                IdeaResourceRequestBody(
                    name = "Ресурс ${state.resources.size + 1}",
                    link = "http://heronic.io",
                    position = state.resources.size + 1,
                    mimeType = ""
                ),
                startFlow = ::gDLoaderStart,
                messageFlow = ::message,
                errorFlow = ::gDLoaderStop,
                successFlow = { newValue ->
                    _viewState.update { state ->
                        state.copy(
                            resources = Stream.concat(
                                state.resources.stream(), Stream.of(
                                    IdeaResource(
                                        id = newValue.id,
                                        name = newValue.name,
                                        link = newValue.link,
                                        position = newValue.position,
                                        mimeType = newValue.mimeType
                                    )
                                )
                            ).collect(Collectors.toList())
                        )
                    }
                }
            )
        }
    }

    fun updateResource(updatedItem: IdeaResource) {
        val state = viewState.value
        viewModelScope.launch {
            ideaUseCase.updateResource(ideaId = state.code!!,
                updatedItem.id, IdeaResourceRequestBody(
                    name = updatedItem.name,
                    link = updatedItem.link,
                    position = updatedItem.position,
                    mimeType = updatedItem.mimeType
                ),
                startFlow = ::gDLoaderStart,
                messageFlow = ::message,
                errorFlow = ::gDLoaderStop,
                successFlow = { updatedValue ->
                    _viewState.update { state ->
                        val updatedPrinciples = state.resources.map { resource ->
                            if (resource.id == updatedItem.id) {
                                updatedValue
                            } else {
                                resource
                            }
                        }
                        state.copy(resources = updatedPrinciples)
                    }
                }
            )
        }
    }

    fun removeResource(id: String) {
        val value = viewState.value
        viewModelScope.launch {
            ideaUseCase.deleteResource(ideaId = value.code!!,
                resourceId = id,
                startFlow = ::gDLoaderStart,
                messageFlow = ::message,
                errorFlow = ::gDLoaderStop,
                successFlow = {
                    _viewState.update { state ->
                        state.copy(resources = value.resources.filter {
                            it.id != id
                        })
                    }
                }
            )
        }
    }

    fun updatePrinciple(updatedItem: IdeaPrinciple) {
        val state = viewState.value
        viewModelScope.launch {
            ideaUseCase.updatePrinciple(ideaId = state.code!!,
                updatedItem.id, IdeaPrincipleRequestBody(
                    name = updatedItem.name,
                    description = updatedItem.description,
                    position = updatedItem.position
                ),
                startFlow = ::gDLoaderStart,
                messageFlow = ::message,
                errorFlow = ::gDLoaderStop,
                successFlow = { updatedValue ->
                    _viewState.update { state ->
                        val updatedPrinciples = state.principles.map { principle ->
                            if (principle.id == updatedItem.id) {
                                updatedValue
                            } else {
                                principle
                            }
                        }
                        state.copy(principles = updatedPrinciples)
                    }
                }
            )
        }
    }

    fun removePrinciple(id: String) {
        val value = viewState.value
        viewModelScope.launch {
            ideaUseCase.deletePrinciple(ideaId = value.code!!,
                principleId = id,
                startFlow = ::gDLoaderStart,
                messageFlow = ::message,
                errorFlow = ::gDLoaderStop,
                successFlow = {
                    _viewState.update { state ->
                        state.copy(principles = value.principles.filter {
                            it.id != id
                        })
                    }
                }
            )
        }
    }

    fun selectDetailsType(detailsType: IdeaDetailsType) {
        _viewState.update { state ->
            state.copy(selectedDetailsType = detailsType)
        }
    }

    override fun onCleared() {
        NewIdeaContentState.clear()
        super.onCleared()
    }

    fun updateContact(updatedItem: IdeaContact) {
        val state = viewState.value
        viewModelScope.launch {
            ideaUseCase.updateContact(ideaId = state.code!!,
                userId = updatedItem.user.id,
                body = IdeaContactRequestBody(
                    userId = updatedItem.user.id,
                    title = updatedItem.title,
                    position = updatedItem.position
                ),
                startFlow = ::gDLoaderStart,
                messageFlow = ::message,
                errorFlow = ::gDLoaderStop,
                successFlow = { updatedValue ->
                    _viewState.update { state ->
                        val updatedContacts = state.contacts.map { contact ->
                            if (contact.user.id == updatedItem.user.id) {
                                updatedValue
                            } else {
                                contact
                            }
                        }
                        state.copy(contacts = updatedContacts)
                    }
                }
            )
        }
    }

    fun uploadResource(imagePath: Uri, resourceId: String, context: Context) {
        val type = context.contentResolver.getType(imagePath)
            ?: MimeTypeMap.getFileExtensionFromUrl(imagePath.toString())
                ?.let { MimeTypeMap.getSingleton().getMimeTypeFromExtension(it) }
            ?: "application/octet-stream"

        val file = createTempFileFromUri(context, imagePath)

        viewModelScope.launch {
            val requestBody: RequestBody = file.asRequestBody(type.toMediaTypeOrNull())

            val imagePart = MultipartBody.Part.createFormData(
                "file",
                file.name,
                requestBody
            )


            mediaUseCase.uploadAvatar(
                body = imagePart,
                startFlow = ::gDLoaderStart,
                messageFlow = ::message,
                errorFlow = ::gDLoaderStop,
                successFlow = { newValue ->
                    val state = viewState.value
                    state.resources.map { resource ->
                        if (resource.id == resourceId) {
                            updateResource(resource.copy(link = "http://api.heronic.io/api/file/${newValue.id}"))
                        }
                    }
                }
            )
        }
    }

    private fun createTempFileFromUri(context: Context, uri: Uri): File {
        val inputStream = context.contentResolver.openInputStream(uri)
            ?: error("Не удалось открыть поток для Uri=$uri")
        val tempFile = File.createTempFile("temp", null, context.cacheDir)
        inputStream.use { input ->
            tempFile.outputStream().use { output ->
                input.copyTo(output)
            }
        }
        return tempFile
    }
}