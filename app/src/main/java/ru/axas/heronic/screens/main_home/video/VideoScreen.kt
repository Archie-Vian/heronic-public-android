package ru.axas.heronic.screens.main_home.video

import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import ru.axas.heronic.R
import ru.axas.heronic.base.compose_items.ButtonApp
import ru.axas.heronic.base.compose_items.CircleIndicator
import ru.axas.heronic.base.extensions.asPainter
import ru.axas.heronic.base.extensions.asString
import ru.axas.heronic.base.extensions.clickableRipple
import ru.axas.heronic.base.extensions.findActivity
import ru.axas.heronic.base.extensions.rememberState
import ru.axas.heronic.base.utils.log.logE
import ru.axas.heronic.models.api.FilterMeetingBody
import ru.axas.heronic.models.api.Meeting
import ru.axas.heronic.models.api.MeetingPromo
import ru.axas.heronic.ui.effect.AnimationEffect
import ru.axas.heronic.ui.effect.PlayerErrorEffect
import ru.axas.heronic.ui.effect.ResetAnimationEffect
import ru.axas.heronic.ui.theme.AppTheme

@Composable
fun VideoScreen(
    viewModel: VideoViewModel,
    navController: NavHostController,
    meetings: List<Meeting>,
    filterBody: FilterMeetingBody,
    onMeetingsUpdate: (List<Meeting>) -> Unit // для обновления списка meetings при пагинации
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        val state by viewModel.viewState.collectAsState()

        VideoPager(
            state = state,
            viewModel = viewModel,
            navController = navController,
            meetings = meetings,
            filterBody = filterBody,
            onMeetingsUpdate = onMeetingsUpdate
        )
    }

    DisposableEffect(Unit) {
        onDispose {
            viewModel.releasePlayer(false)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VideoPager(
    state: VideoScreenState,
    viewModel: VideoViewModel,
    navController: NavHostController,
    meetings: List<Meeting>,
    filterBody: FilterMeetingBody,
    onMeetingsUpdate: (List<Meeting>) -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { meetings.size })

    val fling = PagerDefaults.flingBehavior(
        state = pagerState,
        snapAnimationSpec = tween(
            easing = FastOutSlowInEasing,
            durationMillis = 300,
        )
    )

    val context = LocalContext.current

    VerticalPager(
        state = pagerState,
        horizontalAlignment = Alignment.CenterHorizontally,
        key = { meetings[it].id },
        beyondViewportPageCount = 1,
        flingBehavior = fling,
    ) { index ->

//        logE("index = $index")
//        logE("currentPage = ${pagerState.currentPage}")
//        logE("pageCount = ${pagerState.pageCount}")
//        logE("hasNext = ${state.hasNext}")
//        logE(
//            "RESULT = ${
//                index == pagerState.currentPage &&
//                        pagerState.currentPage == pagerState.pageCount - 2 &&
//                        state.hasNext
//            }"
//        )
//        logE("--------------------------")
        if (
            index == pagerState.currentPage &&
            pagerState.currentPage == pagerState.pageCount - 2 &&
            state.hasNext
        ) {
            viewModel.loadMeetings(
                filterBody = filterBody,
                currentMeetings = meetings,
                onSuccess = onMeetingsUpdate
            )
        }

        val meeting = meetings[index]

        Box(Modifier.fillMaxSize()) {
            if (index == pagerState.settledPage) {
                state.playMediaAt(index)
                VideoCard(
                    player = state.player,
                    viewModel = viewModel,
                    isBuffering = state.isBuffering,
                    meetings = meetings
                )
            } else {
//                VideoThumbnail(video = state.videos[index])
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(dimensionResource(R.dimen.default_padding)),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    meeting.senseTags.take(5).forEach { sense ->
                        Text(
                            modifier = Modifier
                                .clip(AppTheme.shape.smallAll)
                                .background(AppTheme.colors.backgroundSecondary.copy(0.4f))
                                .padding(dimensionResource(R.dimen.small_def_padding)),
                            text = sense.name,
                            color = Color.White,
                            textAlign = TextAlign.Start
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .height(dimensionResource(R.dimen.button_details_height))
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(.6f)
                            .fillMaxHeight()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxHeight()
                                .clip(AppTheme.shape.largeAll)
                                .background(
                                    AppTheme.colors.backgroundSecondary.copy(0.4f),
                                    AppTheme.shape.largeAll
                                )
                                .clickableRipple {
                                    viewModel.goProfileScreen(
                                        navController,
                                        meeting.author.id
                                    )
                                }
                                .padding(4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            AsyncImage(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(AppTheme.colors.pink100),
                                model = ImageRequest.Builder(context).apply {
                                    crossfade(true)
                                    addHeader(
                                        "Authorization",
                                        "Bearer ${state.token}"
                                    )
                                    data(R.string.api_file.asString(meeting.author.avatarId))
                                }.build(),
                                placeholder = R.drawable.ic_avatar.asPainter(),
                                error = R.drawable.ic_avatar.asPainter(),
                                contentDescription = null,
                                contentScale = ContentScale.Crop
                            )
                            Text(
                                text = "@${meeting.author.nickname}",
                                color = AppTheme.colors.pink100,
                                style = AppTheme.typography.caption2
                            )
                        }
                    }

                    ButtonApp(
                        modifier = Modifier.fillMaxHeight(),
                        text = R.string.video_screen_more_details.asString(),
                        contentColor = AppTheme.colors.onPink100,
                        shape = RoundedCornerShape(dimensionResource(R.dimen.button_details_shape)),
                        backgroundColor = AppTheme.colors.pink100,
                        contentPadding = PaddingValues(
                            vertical = dimensionResource(R.dimen.small_def_padding) / 2,
                            horizontal = dimensionResource(R.dimen.default_padding)
                        ),
                        onClick = {
                            viewModel.goMeetingScreen(
                                navController,
                                meetings[index].id
                            )
                        }
                    )
                }
            }
        }
    }
}

@androidx.annotation.OptIn(UnstableApi::class)
@Composable
private fun VideoCard(
    player: Player?,
    viewModel: VideoViewModel,
    isBuffering: Boolean,
    meetings: List<Meeting>
) {
    val context = LocalContext.current
    var aspectRatio by rememberState { 1f }

    ComposableLifecycle { _, lifecycleEvent ->
        when (lifecycleEvent) {
            Lifecycle.Event.ON_START -> {
//                logE("VerticalPager [createPlayer]")
                viewModel.createPlayer(context, meetings)
            }

            Lifecycle.Event.ON_STOP -> {
//                logE("VerticalPager [releasePlayer]")
                viewModel.releasePlayer(context.findActivity()?.isChangingConfigurations == true)
            }

            else -> {}
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        var showPlayer by rememberState { false }
        if (player != null) {
//            PlayerListener(
//                player = player,
//                onEvent = { playerEvent ->
//                    when (playerEvent) {
//                        Player.EVENT_RENDERED_FIRST_FRAME -> {
//                            showPlayer = true
//                        }
//
//                        Player.EVENT_PLAYER_ERROR -> {
//                            viewModel.onPlayerError()
//                        }
//
//                        else -> {
//                        }
//                    }
//                },
//                onBuffering = {
//                    logE("FAKE = $it")
////                    showIndicator = it
//                },
//                onAspectRatioChange = { aspectRatio = it }
//            )

            val playerView = rememberPlayerView(player)

            Player(
                playerView = playerView,
                viewModel = viewModel,
                aspectRatio = aspectRatio
            )
        }
        // TODO
        // if (!showPlayer) {
        // VideoThumbnail(video = video)
        // }
        if (isBuffering) {
            CircleIndicator()
        }
    }
}

@Composable
private fun VideoThumbnail(video: MeetingPromo) {
    Image(
//        painter = rememberAsyncImagePainter(
//            model = video.videoPreviewUrl,
//        ),
        painter = painterResource(R.drawable.ic_launcher_background),
        contentDescription = "Preview",
        modifier = Modifier
            .aspectRatio(1f)
            .fillMaxSize()
    )
}

@Composable
private fun Player(
    playerView: PlayerView,
    viewModel: VideoViewModel,
    modifier: Modifier = Modifier,
    aspectRatio: Float = 1f,
) {
    var animatedIconDrawable by rememberState { 0 }
    val iconVisibleState = remember {
        MutableTransitionState(false)
    }
    var animationJob by rememberState<Job?> { null }
    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = {
                        viewModel.onTappedScreen()
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        AndroidView(
//            modifier = Modifier.aspectRatio(aspectRatio),
            factory = { playerView },
        )

        AnimatedVisibility(
            visibleState = iconVisibleState,
            enter = scaleIn(spring(Spring.DampingRatioMediumBouncy)),
            exit = scaleOut(tween(150)),
        ) {
            Icon(
                modifier = Modifier.size(100.dp),
                painter = painterResource(animatedIconDrawable),
                contentDescription = null,
                tint = Color.White.copy(0.90f),
            )
        }
    }
    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is PlayerErrorEffect -> {
                    val message =
                        if (effect.code == PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED || effect.code == PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT)
                            "Please check your internet connection"
                        else
                            "An error occurred. Code: ${effect.code}"
//                    showToast(context, message)
                }

                is AnimationEffect -> {
                    animatedIconDrawable = effect.drawable
                    animationJob = launch {
                        iconVisibleState.targetState = true
                        delay(800)
                        iconVisibleState.targetState = false
                    }
                }

                is ResetAnimationEffect -> {
                    iconVisibleState.targetState = false
                    animationJob?.cancel()
                }
            }
        }
    }
}

@Composable
@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
private fun rememberPlayerView(player: Player): PlayerView {
    val context = LocalContext.current
    val playerView = remember {
        PlayerView(context).apply {
            layoutParams = ViewGroup.LayoutParams(MATCH_PARENT, MATCH_PARENT)
            useController = false
            resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
            // Это буферизация. Если она установлена, то крутится встроенный индикатор.
            // setShowBuffering(PlayerView.SHOW_BUFFERING_ALWAYS)
            this.player = player
        }
    }
    return playerView
}

@Composable
private fun PlayerListener(
    player: Player,
    onEvent: (Int) -> Unit,
    onBuffering: (Boolean) -> Unit,
    onAspectRatioChange: (aspectRatio: Float) -> Unit
) {
    var aspectRatio by rememberState { 1f }

    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onRenderedFirstFrame() {
                super.onRenderedFirstFrame()
                onEvent(Player.EVENT_RENDERED_FIRST_FRAME)
            }

            override fun onPlayerError(error: PlaybackException) {
                super.onPlayerError(error)
                onEvent(Player.EVENT_PLAYER_ERROR)
            }

            override fun onVideoSizeChanged(videoSize: VideoSize) {
                logE("VideoSize", "Width: ${videoSize.width}, Height: ${videoSize.height}")
                aspectRatio = if (videoSize.height != 0) {
                    videoSize.width.toFloat() / videoSize.height
                } else {
                    1f
                }
                onAspectRatioChange(aspectRatio)
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                when (playbackState) {
                    Player.STATE_BUFFERING -> {
                        onBuffering(true)
//                        logE("VIDEO buffering")
                    }

                    Player.STATE_READY -> {
                        onBuffering(false)
//                        logE("VIDEO ready")
                    }

//                    Player.STATE_ENDED -> logE("VIDEO ended")
//                    Player.STATE_IDLE -> logE("VIDEO idle")
                }
            }
        }
        player.addListener(listener)
        onDispose {
            player.removeListener(listener)
        }
    }
}

@Composable
private fun ComposableLifecycle(
    lifecycleOwner: LifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current,
    onEvent: (LifecycleOwner, Lifecycle.Event) -> Unit
) {
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { source, event ->
            onEvent(source, event)
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
}