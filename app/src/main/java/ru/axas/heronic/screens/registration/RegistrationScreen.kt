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

    fun addRoute() = navBuilder.composable(route = AuthorizationScreen.rote) { entry ->
        val model = hiltViewModelApp<RegistrationViewModel>(navController, entry)

        val avatar by model.avatar.collectAsState()


    }
}

@Preview(showBackground = true)
@Composable
private fun RegistrationContent(
    avatar: Any? = "",
    onChangeAvatar: (Bitmap) -> Unit = {},
    uploadImage: (Uri) -> Unit = {},
    isVerification: Boolean = false,
    gesturePhoto: Any? = "",
    onChangeGesture: (Bitmap) -> Unit = {}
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
            onChangeAvatar = onChangeAvatar,
            uploadImage = uploadImage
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
            gesturePhoto = gesturePhoto
        )
    }

}



