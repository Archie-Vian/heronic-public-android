package ru.axas.heronic.screens.main_home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import ru.axas.heronic.R
import ru.axas.heronic.base.compose_items.ButtonApp
import ru.axas.heronic.base.extensions.asString
import ru.axas.heronic.base.extensions.clickableRipple
import ru.axas.heronic.base.extensions.hiltViewModelApp
import ru.axas.heronic.base.utils.log.logE
import ru.axas.heronic.base.utils.router.ScreenCompanionRouter
import ru.axas.heronic.base.utils.ui.BaseScreen
import ru.axas.heronic.screens.main_home.filter.FiltersScreenContent
import ru.axas.heronic.screens.main_home.filter.FiltersScreenViewModel
import ru.axas.heronic.screens.main_home.map.MapScreen
import ru.axas.heronic.screens.main_home.map.MapScreenViewModel
import ru.axas.heronic.screens.main_home.video.VideoScreen
import ru.axas.heronic.screens.main_home.video.VideoViewModel
import ru.axas.heronic.ui.theme.AppTheme

class MainHomeScreen(
    navBuilder: NavGraphBuilder,
    navController: NavHostController
) : BaseScreen(navBuilder, navController) {

    companion object : ScreenCompanionRouter() {
        override fun route(host: NavHostController?) = host?.navigate(route) {
            popUpTo(host.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun addScreen() = addScreenWithAnimation(route) { entry ->
        val mainViewModel = hiltViewModelApp<MainHomeViewModel>()
        val videoViewModel = hiltViewModelApp<VideoViewModel>()
        val mapViewModel = hiltViewModelApp<MapScreenViewModel>()
        val filtersViewModel = hiltViewModelApp<FiltersScreenViewModel>()

        MainHomeContent(
            mainViewModel = mainViewModel,
            videoViewModel = videoViewModel,
            mapViewModel = mapViewModel,
            filtersViewModel = filtersViewModel,
            navController = navController
        )
    }
}

@Composable
private fun MainHomeContent(
    mainViewModel: MainHomeViewModel,
    videoViewModel: VideoViewModel,
    mapViewModel: MapScreenViewModel,
    filtersViewModel: FiltersScreenViewModel,
    navController: NavHostController
) {
    val mainViewState by mainViewModel.viewState.collectAsState()
    val prevContentState = mainViewState.prevContentState
    val currentContentState = mainViewState.currentContentState
    val currentMeeting by mapViewModel.meetingShortInfo.collectAsState()
    val filtersViewState by filtersViewModel.viewState.collectAsState()
    val meetings = filtersViewState.meetings
    val token = mainViewState.token

    LaunchedEffect(Unit) {
        filtersViewModel.filterMeetings { hasNext ->
            videoViewModel.refreshAfterFirstResponse(hasNext)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (currentContentState) {
            MainHomeContentState.VIDEO -> {
                if (meetings.isEmpty()) {
                    EmptyMeetingsContent(mainViewModel::goToFilters)
                } else {
                    VideoScreen(
                        viewModel = videoViewModel,
                        navController = navController,
                        meetings = meetings,
                        filterBody = filtersViewModel.getFilterBody(),
                        onMeetingsUpdate = { meetings ->
                            filtersViewModel.updateMeetings(meetings)
                        }
                    )
                }
            }

            MainHomeContentState.MAP -> {
                if (meetings.isEmpty()) {
                    EmptyMeetingsContent(mainViewModel::goToFilters)
                } else {
                    MapScreen(
                        meetings = meetings,
                        currentMeeting = currentMeeting,
                        setNewInfo = mapViewModel::setNewMeetingInfo,
                        releaseInfo = mapViewModel::releaseMeetingInfo,
                        onBackClick = mainViewModel::goToVideo,
                        token = token
                    )
                }
            }

            MainHomeContentState.FILTERS -> {
                FiltersScreenContent(
                    viewModel = filtersViewModel,
                    onBackClick = {
                        filtersViewModel.clearScreenState() // TODO
                        when (prevContentState) {
                            MainHomeContentState.VIDEO -> mainViewModel.goToVideo()
                            MainHomeContentState.MAP -> mainViewModel.goToMap()
                            MainHomeContentState.FILTERS -> mainViewModel.goToFilters()
                            null -> error("Unknown MainHomeContentState")
                        }
                    },
                    onFiltersApply = {
                        filtersViewModel.filterMeetings { hasNext ->
                            videoViewModel.refreshAfterFirstResponse(hasNext)
                            when (prevContentState) {
                                MainHomeContentState.VIDEO -> mainViewModel.goToVideo()
                                MainHomeContentState.MAP -> mainViewModel.goToMap()
                                MainHomeContentState.FILTERS -> mainViewModel.goToFilters()
                                null -> error("Unknown MainHomeContentState")
                            }
                        }
                    }
                )
            }
        }

        if (currentContentState != MainHomeContentState.FILTERS) {
            val isVideo = currentContentState == MainHomeContentState.VIDEO
            MainScreenControls(
                onNotificationClick = { mainViewModel.goToNotification(navController) },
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
            .statusBarsPadding()
            .fillMaxWidth()
            .padding(dimensionResource(R.dimen.default_padding)),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(dimensionResource(R.dimen.scroller_icon_size))
                .clip(CircleShape)
                .background(AppTheme.colors.topIconBackground.copy(0.7f))
                .clickableRipple(onNotificationClick)
        ) {
            Icon(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(dimensionResource(R.dimen.small_def_padding) / 2),
                painter = painterResource(R.drawable.ic_bell),
                contentDescription = "Уведомления",
                tint = AppTheme.colors.topIconTint
            )
        }

        Row {
            Box(
                modifier = Modifier
                    .padding(horizontal = dimensionResource(R.dimen.default_padding))
                    .size(dimensionResource(R.dimen.scroller_icon_size))
                    .clip(CircleShape)
                    .background(AppTheme.colors.topIconBackground.copy(0.7f))
                    .clickableRipple(onFiltersClick)
            ) {
                Icon(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(dimensionResource(R.dimen.small_def_padding) / 2),
                    painter = painterResource(R.drawable.ic_filters),
                    contentDescription = "Фильтры",
                    tint = AppTheme.colors.topIconTint
                )
            }

            Box(
                modifier = Modifier
                    .size(dimensionResource(R.dimen.scroller_icon_size))
                    .clip(CircleShape)
                    .background(AppTheme.colors.topIconBackground.copy(0.7f))
                    .clickableRipple(onMapClick)
            ) {
                Icon(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(dimensionResource(R.dimen.small_def_padding) / 2),
                    painter = if (isVideo) painterResource(R.drawable.ic_map) else painterResource(R.drawable.ic_video),
                    contentDescription = "Карта",
                    tint = AppTheme.colors.topIconTint
                )
            }
        }
    }
}

@Composable
private fun EmptyMeetingsContent(onFiltersClick: () -> Unit) {
    Box(
        modifier = Modifier
            .background(AppTheme.colors.backgroundPrimary)
            .statusBarsPadding()
            .fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(0.8f),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AsyncImage(
                modifier = Modifier.fillMaxWidth(),
                model = R.drawable.heronic_not_found,
                contentDescription = null,
                contentScale = ContentScale.FillWidth
            )
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = R.string.video_screen_meetings_not_found_1.asString(),
                color = AppTheme.colors.textSecondary,
                style = AppTheme.typography.bodyLarge,
                textAlign = TextAlign.Center
            )
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = R.string.video_screen_meetings_not_found_2.asString(),
                color = AppTheme.colors.textSecondary,
                style = AppTheme.typography.bodyLarge,
                textAlign = TextAlign.Center
            )
        }
        ButtonApp(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.default_padding))
                .align(Alignment.BottomCenter),
            text = R.string.video_screen_go_filter.asString(),
            onClick = onFiltersClick,
            backgroundColor = AppTheme.colors.pink100,
            contentColor = AppTheme.colors.onPink100
        )
    }
}