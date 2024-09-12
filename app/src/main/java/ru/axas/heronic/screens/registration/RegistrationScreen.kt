package ru.axas.heronic.screens.registration

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import ru.axas.heronic.base.extensions.getQualifiedName
import ru.axas.heronic.base.extensions.hiltViewModelApp
import ru.axas.heronic.base.utils.navigation.setNameNavArguments
import ru.axas.heronic.models.local.StatusCode

import ru.axas.heronic.screens.authorization.AuthorizationScreen
import ru.axas.heronic.screens.authorization.AuthorizationViewModel
import ru.axas.heronic.screens.authorization.CodeInterScreen
import ru.axas.heronic.screens.authorization.InterPhoneScreen

class RegistrationScreen (
    private val navBuilder: NavGraphBuilder,
    private val navController: NavHostController
) {
    companion object {
        private val keyName = object {}::class.getQualifiedName + "/"
        val rote = keyName.setNameNavArguments()

        fun rote(host: NavHostController?) {
            host ?: return
            host.navigate(rote) {
                popUpTo(host.graph.findStartDestination().id) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    fun addRoute() = navBuilder.composable(route = rote) { entry ->
        val model = hiltViewModelApp<RegistrationViewModel>(navController, entry)

        val avatar by model.avatar.collectAsState()
        val isVerification by model.isVerification.collectAsState()
        val gesturePhoto by model.gesturePhoto.collectAsState()
        val nickName by model.nickName.collectAsState()
        val firstName by model.firstName.collectAsState()
        val lastName by model.lastName.collectAsState()
        val middleName by model.middleName.collectAsState()
        val aboutMyself by model.aboutMyself.collectAsState()
        val login by model.login.collectAsState()
        val password by model.password.collectAsState()
        val confirmPassword by model.confirmPassword.collectAsState()

        RegistrationContent(
            avatar = avatar,
            changeAvatar = model::setAvatar,
            uploadAvatar = {/*Сделать когда будет понятно откуда брать ссылку*/},
            isVerification = isVerification,
            gesturePhoto = gesturePhoto,
            changeGesture = model::setGesture,
            uploadGesture = {/*Сделать когда будет понятно откуда брать ссылку*/},
            deleteGesture = model::clearGesture,
            nextWithGesture = model::finishRegistration,
            newtWithoutGesture = model::finishRegistration,
            goToVerification = model::goToVerification,
            goToStart = model::goBackStack,
            goToPrev = model::goBackPrev,
            nickName = nickName,
            firstName = firstName,
            lastName = lastName,
            middleName = middleName,
            aboutMyself = aboutMyself,
            login = login,
            password = password,
            confirmPassword = confirmPassword,
            onSaveInputs = model::saveInputs
        )

    }
}

@Composable
private fun RegistrationContent(
    avatar: Any? = "",
    changeAvatar: (Bitmap) -> Unit = {},
    uploadAvatar: (Uri) -> Unit = {},
    isVerification: Boolean = false,
    goToVerification: () -> Unit = {},
    gesturePhoto: Any? = "",
    changeGesture: (Bitmap) -> Unit = {},
    uploadGesture: (Uri) -> Unit = {},
    deleteGesture: () -> Unit = {},
    nextWithGesture: () -> Unit = {},
    newtWithoutGesture: () -> Unit = {},
    goToStart: () -> Unit = {},
    goToPrev: () -> Unit = {},
    nickName: String = "",
    firstName: String = "",
    lastName: String = "",
    middleName: String = "",
    aboutMyself: String = "",
    login: String = "",
    password: String = "",
    confirmPassword: String = "",
    onSaveInputs: (
        nickname: String,
        firstName: String,
        lastName: String,
        middleName: String,
        aboutMyself: String,
        login: String,
        password: String,
        confirmPassword: String
    ) -> Unit
) {

    AnimatedVisibility(
        modifier = Modifier
            .fillMaxSize(),
        visible = !isVerification,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        InterUserDataScreen(
            avatar = avatar,
            onChangeAvatar = changeAvatar,
            uploadAvatar = uploadAvatar,
            onClickButton = goToVerification,
            onClickBack = goToStart,
            nickName = nickName,
            firstName = firstName,
            lastName = lastName,
            middleName = middleName,
            aboutMyself = aboutMyself,
            login = login,
            password = password,
            confirmPassword = confirmPassword,
            onSaveInputs = onSaveInputs
        )
    }

    AnimatedVisibility(
        modifier = Modifier
            .fillMaxSize(),
        visible = isVerification,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        VerificationScreen(
            gesturePhoto = gesturePhoto,
            changeGesture = changeGesture,
            uploadGesture = uploadGesture,
            onDeleteGesture = deleteGesture,
            nextWithGesture = nextWithGesture,
            newtWithoutGesture = newtWithoutGesture,
            onClickBack = goToPrev
        )
    }

}



