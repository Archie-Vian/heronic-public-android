package ru.axas.heronic.screens.meeting.new_

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import ru.axas.heronic.base.compose_items.ButtonApp
import ru.axas.heronic.base.extensions.getQualifiedName
import ru.axas.heronic.base.extensions.hiltViewModelApp
import ru.axas.heronic.base.utils.navigation.setNameNavArguments
import ru.axas.heronic.screens.meeting.new_.content.MeetingDescriptionScreen
import ru.axas.heronic.screens.meeting.new_.content.MeetingDetailsScreen
import ru.axas.heronic.screens.meeting.new_.content.MeetingSensesScreen
import ru.axas.heronic.ui.theme.ThemeHeronic

class NewMeetingScreen(
    private val navBuilder: NavGraphBuilder,
    private val navController: NavHostController
) {
    companion object {
        private val keyName = object {}::class.getQualifiedName + "/"
        val route = keyName.setNameNavArguments()
        fun route(host: NavHostController?) = host?.navigate(route) ?: Unit
    }

    fun addRoute() = navBuilder.composable(route = route) { entry ->
        val viewModel = hiltViewModelApp<NewMeetingViewModel>(navController, entry)
        val viewState by viewModel.viewState.collectAsState()

        NewMeetingContent(
            viewModel = viewModel,
            viewState = viewState,
            makeMessage = viewModel::makeMessage,
            imageHeader = null,
            onDeleteHeader = {},
            changeHeader = {},
            uploadHeader = {}
        )
    }
}

@Composable
private fun NewMeetingContent(
    viewModel: NewMeetingViewModel,
    viewState: NewMeetingScreenState,
    makeMessage: (String) -> Unit = {},
    imageHeader: Any? = null,
    onDeleteHeader: () -> Unit = {},
    changeHeader: (Bitmap) -> Unit = {},
    uploadHeader: (Uri) -> Unit = {},
) {
    when (viewState.contentState) {
        NewMeetingContentState.DESCRIPTION -> {
            MeetingDescriptionScreen(
                viewModel = viewModel,
                viewState = viewState,
                makeMessage = makeMessage,
                imageHeader = imageHeader,
                onDeleteHeader = onDeleteHeader,
                changeHeader = changeHeader,
                uploadHeader = uploadHeader,
                onBackClick = viewModel::backToCalendar,
                onNextClick = viewModel::goToPromo
            )
        }

        NewMeetingContentState.PROMO -> {
            BackHandler(onBack = viewModel::prevState)

            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Видео",
                        style = ThemeHeronic.typography.titleLarge,
                        color = ThemeHeronic.colors.onPrimary
                    )
                }
                Row(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    ButtonApp(
                        modifier = Modifier.weight(1f),
                        text = "<-",
                        onClick = viewModel::prevState
                    )
                    ButtonApp(
                        modifier = Modifier.weight(1f),
                        text = "->",
                        onClick = viewModel::nextState
                    )
                }
            }
//            MeetingPromoScreen(
//                onNext = {
//                    contentState = NewMeetingContentState.next()
//                },
//                onDismiss = {
//                    contentState = NewMeetingContentState.prev()
//                }
//            )
        }

        NewMeetingContentState.DETAILS -> {
            MeetingDetailsScreen(
                viewModel = viewModel,
                viewState = viewState,
                onBackClick = viewModel::prevState,
                onNextClick = viewModel::createMeeting,
                makeMessage = makeMessage
            )
        }

        NewMeetingContentState.SENSES -> {
            MeetingSensesScreen(
                senseTags = viewState.senseTags,
                onDeleteSenseTag = viewModel::selectSenseTag,
                onBackClick = viewModel::prevState,
                onSaveClick = viewModel::prevState,
                searchSenseTag = viewState.searchSenseTagValue,
                onSearchSenseTagChange = viewModel::updateSearchValue
            )
        }
    }
}