package ru.axas.heronic.screens.main_home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import ru.axas.heronic.R
import ru.axas.heronic.base.extensions.clickableRipple
import ru.axas.heronic.base.extensions.getQualifiedName
import ru.axas.heronic.base.extensions.hiltViewModelApp
import ru.axas.heronic.base.utils.logE
import ru.axas.heronic.base.utils.navigation.setNameNavArguments
import ru.axas.heronic.screens.filters_screen.FiltersScreenContent
import ru.axas.heronic.screens.filters_screen.FiltersScreenViewModel
import ru.axas.heronic.screens.main_home.maps.MapScreen
import ru.axas.heronic.screens.main_home.maps.MapScreenViewModel
import ru.axas.heronic.screens.main_home.video_scroller.VideoScroller
import ru.axas.heronic.screens.main_home.video_scroller.VideoScrollerViewModel
import ru.axas.heronic.ui.theme.ThemeHeronic

class MainHomeScreen(
    private val navBuilder: NavGraphBuilder,
    private val navController: NavHostController
) {
    companion object {
        private val keyName = object {}::class.getQualifiedName + "/"
        val route = keyName.setNameNavArguments()

        fun route(host: NavHostController?) = host?.navigate(route) {
            popUpTo(host.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        } ?: Unit
    }

    fun addRoute() = navBuilder.composable(route = route) { entry ->
        val mainViewModel = hiltViewModelApp<MainHomeScreenViewModel>(navController, entry)
        val videoViewModel = hiltViewModelApp<VideoScrollerViewModel>(navController, entry)
        val mapViewModel = hiltViewModelApp<MapScreenViewModel>(navController, entry)
        val filtersViewModel = hiltViewModelApp<FiltersScreenViewModel>(navController, entry)

        MainHomeContent(
            mainViewModel = mainViewModel,
            videoViewModel = videoViewModel,
            mapViewModel = mapViewModel,
            filtersViewModel = filtersViewModel
        )
    }
}

@Composable
private fun MainHomeContent(
    mainViewModel: MainHomeScreenViewModel,
    videoViewModel: VideoScrollerViewModel,
    mapViewModel: MapScreenViewModel,
    filtersViewModel: FiltersScreenViewModel
) {
    val viewState by mainViewModel.viewState.collectAsState()
    val prevContentState = viewState.prevContentState
    val currentContentState = viewState.currentContentState
    val currentMeeting by mapViewModel.meetingShortInfo.collectAsState()

//    Box(modifier = Modifier.fillMaxSize()) {
//        if (isVideo) {
//            VideoScroller(viewModel = videoViewModel)
//        } else {
//            MapScreen(
//                currentMeeting = currentMeeting,
//                setNewInfo = setNewInfo,
//                releaseInfo = releaseInfo,
//                onBackClick = { isVideo = !isVideo }
//            )
//        }
//
//        MainScreenControls(
//            onNotificationClick = mainViewModel::goToNotification,
//            onMapClick = mainViewModel::goToMap,
//            onFiltersClick = mainViewModel::goToFilters,
//            isVideo = isVideo
//        )
//    }

    Box(
        modifier = Modifier
            .systemBarsPadding()
            .fillMaxSize()
    ) {
        when (currentContentState) {
            MainHomeContentState.VIDEO -> {
                VideoScroller(viewModel = videoViewModel)
            }

            MainHomeContentState.MAP -> {
                MapScreen(
                    currentMeeting = currentMeeting,
                    setNewInfo = mapViewModel::setNewMeetingInfo,
                    releaseInfo = mapViewModel::releaseMeetingInfo,
                    onBackClick = mainViewModel::goToVideo
                )
            }

            MainHomeContentState.FILTERS -> {
                FiltersScreenContent(
                    viewModel = filtersViewModel,
                    onBackClick = {
                        when (prevContentState) {
                            MainHomeContentState.VIDEO -> mainViewModel.goToVideo()
                            MainHomeContentState.MAP -> mainViewModel.goToMap()
                            MainHomeContentState.FILTERS -> mainViewModel.goToFilters()
                            null -> error("Unknown MainHomeContentState")
                        }
                    }
                )
            }
        }

        if (currentContentState != MainHomeContentState.FILTERS) {
            val isVideo = currentContentState == MainHomeContentState.VIDEO
            MainScreenControls(
                onNotificationClick = mainViewModel::goToNotification,
                onMapClick = if (isVideo) mainViewModel::goToMap else mainViewModel::goToVideo,
                onFiltersClick = mainViewModel::goToFilters,
                isVideo = isVideo
            )
        }
    }
}

// TopBar
@Composable
private fun MainScreenControls(
    onNotificationClick: () -> Unit = { logE("press on notification") },
    onFiltersClick: () -> Unit = { logE("press on filters") },
    onMapClick: () -> Unit = { logE("press on map") },
    isVideo: Boolean = true
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(dimensionResource(R.dimen.default_padding)),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(dimensionResource(R.dimen.scroller_icon_size))
                .clip(CircleShape)
                .background(ThemeHeronic.colors.onPrimary.copy(.4f))
                .clickableRipple(onNotificationClick)
        ) {
            Icon(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(dimensionResource(R.dimen.small_def_padding) / 2),
                painter = painterResource(R.drawable.ic_bell),
                contentDescription = stringResource(R.string.button_notification),
                tint = ThemeHeronic.colors.primary
            )
        }

        Row {
            Box(
                modifier = Modifier
                    .padding(horizontal = dimensionResource(R.dimen.default_padding))
                    .size(dimensionResource(R.dimen.scroller_icon_size))
                    .clip(CircleShape)
                    .background(ThemeHeronic.colors.onPrimary.copy(.4f))
                    .clickableRipple(onFiltersClick)
            ) {
                Icon(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(dimensionResource(R.dimen.small_def_padding) / 2),
                    painter = painterResource(R.drawable.ic_filters),
                    contentDescription = stringResource(R.string.button_filter),
                    tint = ThemeHeronic.colors.primary
                )
            }

            Box(
                modifier = Modifier
                    .size(dimensionResource(R.dimen.scroller_icon_size))
                    .clip(CircleShape)
                    .background(ThemeHeronic.colors.onPrimary.copy(.4f))
                    .clickableRipple(onMapClick)
            ) {
                Icon(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(dimensionResource(R.dimen.small_def_padding) / 2),
                    painter = if (isVideo) painterResource(R.drawable.ic_map) else painterResource(R.drawable.ic_video),
                    contentDescription = stringResource(R.string.button_map),
                    tint = ThemeHeronic.colors.primary
                )
            }
        }
    }
}