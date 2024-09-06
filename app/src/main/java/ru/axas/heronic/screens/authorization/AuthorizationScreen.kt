package ru.axas.heronic.screens.authorization

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.paint
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import ru.axas.heronic.R
import ru.axas.heronic.base.compose_items.utils.rememberOpenIntentUrl
import ru.axas.heronic.base.extensions.getQualifiedName
import ru.axas.heronic.base.utils.navigation.setNameNavArguments
import ru.axas.heronic.models.local.StatusCode
import ru.axas.heronic.screens.registration.InterUserDataScreen

class AuthorizationScreen(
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
//        val model = hiltViewModelApp<AuthorizationViewModel>(navController, entry)
//
//        val phoneSuccessForeSend by model.phoneSuccessForeSend.collectAsState()
//        val codeSuccessForeSend by model.codeSuccessForeSend.collectAsState()
//        val phoneSuccessOld by model.phoneSuccessOld.collectAsState()
//        val resetCounterValue by model.resetCounterValue.collectAsState()

        InterUserDataScreen()

    }

}


@Preview(showBackground = true)
@Composable
private fun AuthorizationContent(
    phoneSuccessForeSend: String = "",
    codeSuccessForeSend: String = "",
    phoneSuccessOld: String = "",
    resetCounterValue: String = "",
    onClickSendPhone: (String) -> Unit ={},
    onClickSendCode: (String, StatusCode) -> Unit ={ _, _ ->},
    onClickBack: () -> Unit = {},
) {
    val uriHandler = rememberOpenIntentUrl()

    InterPhoneScreen(

    )

//    CodeInterScreen(
//        onClickButton = onClickSendCode,
//        onClickBack = onClickBack,
//        counterValue = resetCounterValue,
//        phoneNumber = phoneSuccessForeSend,
//    )

}