package ru.axas.heronic.screens.idea.edit

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import ru.axas.heronic.R
import ru.axas.heronic.base.extensions.asString
import ru.axas.heronic.base.extensions.hiltViewModelApp
import ru.axas.heronic.base.utils.router.ScreenCompanionRouter
import ru.axas.heronic.base.utils.ui.BaseScreen
import ru.axas.heronic.screens.common.sense.screen.SensesScreen
import ru.axas.heronic.screens.idea.edit.content.NewIdeaDescriptionScreen
import ru.axas.heronic.screens.idea.edit.content.NewIdeaDetailsScreen
import ru.axas.heronic.screens.meeting.invite_user.UserPickerScreen

class NewIdeaScreen(
    navBuilder: NavGraphBuilder,
    navController: NavHostController
) : BaseScreen(navBuilder, navController) {

    companion object : ScreenCompanionRouter() {
        override fun route(host: NavHostController?) = host?.navigate(route)
    }

    fun addScreen() = addScreenWithAnimation(route) { entry ->
        val viewModel = hiltViewModelApp<NewIdeaViewModel>()
        val viewState by viewModel.viewState.collectAsState()

        NewIdeaContent(
            viewModel = viewModel,
            viewState = viewState,
            makeMessage = viewModel::makeMessage,
            navController = navController
        )
    }
}

@Composable
private fun NewIdeaContent(
    viewModel: NewIdeaViewModel,
    viewState: NewIdeaScreenState,
    makeMessage: (String) -> Unit = {},
    navController: NavHostController
) {
    when (viewState.contentState) {
        NewIdeaContentState.DESCRIPTION -> {
            NewIdeaDescriptionScreen(
                viewModel = viewModel,
                viewState = viewState,
                makeMessage = makeMessage,
                onBackClick = { viewModel.backToCalendar(navController) },
                onNextClick = {
                    viewModel.goToDetails()
                }
            )
        }

        NewIdeaContentState.SENSES -> {
            SensesScreen(
                viewModel = viewModel,
                viewState = viewState
            )
        }

        NewIdeaContentState.DETAILS -> {
            NewIdeaDetailsScreen(
                viewModel = viewModel,
                viewState = viewState,
                navController = navController,
                makeMessage = makeMessage,
                onBackClick = {
                    viewModel.prevState()
                    viewModel.prevState()
                },
                onNextClick = {
                    //TODO: Переход к карточке
                }
            )
        }

        NewIdeaContentState.CONTACTS -> {
            UserPickerScreen(
                headerText = R.string.profile_screen_edit_status.asString(),
                viewModel = viewModel,
                viewState = viewState,
                onLookupUser = { userId -> viewModel.lookupUser(navController, userId) }
            )
        }
    }
}