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
import androidx.compose.runtime.setValue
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
import ru.axas.heronic.base.extensions.rememberState
import ru.axas.heronic.base.utils.logE
import ru.axas.heronic.base.utils.navigation.setNameNavArguments
import ru.axas.heronic.models.api.Meeting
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
        val mainModel = hiltViewModelApp<MainHomeScreenViewModel>(navController, entry)
        val scrollerModel = hiltViewModelApp<VideoScrollerViewModel>(navController, entry)
        val mapModel = hiltViewModelApp<MapScreenViewModel>(navController, entry)
        val currentMeeting by mapModel.meetingShortInfo.collectAsState()

        MainHomeContent(
            scrollerViewModel = scrollerModel,
            currentMeeting = currentMeeting,
            setNewInfo = mapModel::setNewMeetingInfo,
            releaseInfo = mapModel::releaseMeetingInfo,
            onClickFilters = mainModel::goToFilters,
            onClickNotification = mainModel::goToNotification
        )
    }
}

@Composable
private fun MainHomeContent(
    scrollerViewModel: VideoScrollerViewModel,
    currentMeeting: Meeting?,
    setNewInfo: (Meeting) -> Unit,
    releaseInfo: () -> Unit,
    onClickFilters: () -> Unit,
    onClickNotification: () -> Unit
) {
    var isVideo by rememberState { true }

    Box(modifier = Modifier.fillMaxSize()) {
        if (isVideo) {
            VideoScroller(viewModel = scrollerViewModel)
        } else {
            MapScreen(
                currentMeeting = currentMeeting,
                setNewInfo = setNewInfo,
                releaseInfo = releaseInfo,
                onBackClick = {
                    isVideo = !isVideo
                }
            )
        }

        MainScreenControls(
            onClickNotification = onClickNotification,
            onClickMap = { isVideo = !isVideo },
            onClickFilters = onClickFilters,
            isVideo = isVideo
        )
    }

    Box(
        modifier = Modifier
            .systemBarsPadding()
            .fillMaxSize()
//            .padding(bottom = dimensionResource(R.dimen.nav_bottom_bar_height))
    ) {
        Box {
            if (isVideo) {
                VideoScroller(viewModel = scrollerViewModel)
            } else {
                MapScreen(
                    currentMeeting = currentMeeting,
                    setNewInfo = setNewInfo,
                    releaseInfo = releaseInfo,
                    onBackClick = {
                        isVideo = !isVideo
                    }
                )
            }

            MainScreenControls(
                onClickNotification = onClickNotification,
                onClickMap = { isVideo = !isVideo },
                onClickFilters = onClickFilters,
                isVideo = isVideo
            )
        }
    }
}

@Composable
private fun MainScreenControls(
    onClickNotification: () -> Unit = { logE("press on notification") },
    onClickFilters: () -> Unit = { logE("press on filters") },
    onClickMap: () -> Unit = { logE("press on map") },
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
                .clickableRipple { onClickNotification() }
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
                    .clickableRipple { onClickFilters() }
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
                    .clickableRipple { onClickMap() }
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