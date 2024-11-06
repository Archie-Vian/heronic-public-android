package ru.axas.heronic.screens.meeting.create

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import ru.axas.heronic.base.extensions.getQualifiedName
import ru.axas.heronic.base.extensions.hiltViewModelApp
import ru.axas.heronic.base.utils.navigation.setNameNavArguments
import ru.axas.heronic.screens.meeting.create.content.NewMeetingDescriptionScreen
import ru.axas.heronic.screens.meeting.create.content.NewMeetingDetailsScreen
import ru.axas.heronic.screens.meeting.create.content.NewMeetingPromoScreen
import ru.axas.heronic.screens.meeting.create.content.NewMeetingSensesScreen

class NewMeetingScreen(
    private val navBuilder: NavGraphBuilder,
    private val navController: NavHostController
) {
    companion object {
        private val keyName = object {}::class.getQualifiedName + "/"
        val route = keyName.setNameNavArguments()
        fun route(host: NavHostController?) = host?.navigate(route) ?: Unit
    }

    @RequiresApi(Build.VERSION_CODES.R)
    fun addRoute() = navBuilder.composable(route = route) { entry ->
        val viewModel = hiltViewModelApp<NewMeetingViewModel>(navController, entry)
        val viewState by viewModel.viewState.collectAsState()

        NewMeetingContent(
            viewModel = viewModel,
            viewState = viewState,
            makeMessage = viewModel::makeMessage
        )
    }
}

@RequiresApi(Build.VERSION_CODES.R)
@Composable
private fun NewMeetingContent(
    viewModel: NewMeetingViewModel,
    viewState: NewMeetingScreenState,
    makeMessage: (String) -> Unit = {}
) {
    when (viewState.contentState) {
        NewMeetingContentState.DESCRIPTION -> {
            NewMeetingDescriptionScreen(
                viewModel = viewModel,
                viewState = viewState,
                makeMessage = makeMessage,
                onBackClick = viewModel::backToCalendar,
                onNextClick = viewModel::goToPromo
            )
        }

        NewMeetingContentState.PROMO -> {
            BackHandler(onBack = viewModel::prevState)

//            Column {
//                Box(
//                    modifier = Modifier
//                        .fillMaxWidth()
//                        .weight(1f),
//                    contentAlignment = Alignment.Center
//                ) {
//                    Text(
//                        text = "Видео",
//                        style = ThemeHeronic.typography.titleLarge,
//                        color = ThemeHeronic.colors.onPrimary
//                    )
//                }
//                Row(
//                    modifier = Modifier
//                        .padding(16.dp)
//                        .fillMaxWidth(),
//                    horizontalArrangement = Arrangement.spacedBy(16.dp)
//                ) {
//                    ButtonApp(
//                        modifier = Modifier.weight(1f),
//                        text = "<-",
//                        onClick = viewModel::prevState
//                    )
//                    ButtonApp(
//                        modifier = Modifier.weight(1f),
//                        text = "->",
//                        onClick = viewModel::nextState
//                    )
//                }
//            }

//            val context = LocalContext.current
//            var isPermissionGranted by rememberState { false }

//            var isPermissionGranted by rememberState { false }
//            val launcher = rememberLauncherForActivityResult(
//                ActivityResultContracts.RequestMultiplePermissions()
//            ) {
//                it.entries.forEach { map ->
//                    logE("Permission [${map.key} -> ${map.value}")
//                    isPermissionGranted = map.value
//                }
//            }
//
//            logE("Permission from check = " + context.checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE))
//
//            LaunchedEffect(Unit) {
//                launcher.launch(
//                    arrayOf(
//                        Manifest.permission.WRITE_EXTERNAL_STORAGE,
//                        Manifest.permission.MANAGE_EXTERNAL_STORAGE
//                    )
//                )
//            }

//            LaunchedEffect(Unit) {
//                val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
//                intent.data = Uri.parse("package:" + context.packageName)
//                context.startActivity(intent)
//                isPermissionGranted = Environment.isExternalStorageManager()
//            }

//            if (isPermissionGranted) {
            NewMeetingPromoScreen(
                onNext = { videoPath ->
                    viewModel.updatePromoOriginalPath(videoPath)
                    viewModel.nextState()
                },
                onDismiss = viewModel::prevState
            )
//            }
        }

        NewMeetingContentState.DETAILS -> {
            val context = LocalContext.current
            NewMeetingDetailsScreen(
                viewModel = viewModel,
                viewState = viewState,
                onBackClick = viewModel::prevState,
                onNextClick = { viewModel.createMeeting(context) },
                makeMessage = makeMessage
            )
        }

        NewMeetingContentState.SENSES -> {
            NewMeetingSensesScreen(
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