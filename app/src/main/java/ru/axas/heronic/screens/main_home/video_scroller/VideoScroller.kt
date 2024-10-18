package ru.axas.heronic.screens.main_home.video_scroller

import android.net.Uri
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import ru.axas.heronic.R
import ru.axas.heronic.base.compose_items.ButtonApp
import ru.axas.heronic.base.extensions.clickableRipple
import ru.axas.heronic.base.utils.logE
import ru.axas.heronic.models.api.MeetingPromo
import ru.axas.heronic.ui.theme.ThemeHeronic

@Composable
fun VideoScroller(
    modifier: Modifier = Modifier,
    viewModel: VideoScrollerViewModel
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        val state by viewModel.viewState.collectAsState()

        VideoPager(videos = state.videos)
    }

    DisposableEffect(Unit) {
        onDispose {
            viewModel.releasePlayer(false)
        }
    }
}

@Composable
fun VideoPager(videos: List<MeetingPromo>) {
    val pagerState = rememberPagerState(pageCount = { videos.size })

    val fling = PagerDefaults.flingBehavior(
        state = pagerState,
        snapAnimationSpec = tween(
            easing = LinearEasing, durationMillis = 300
        ),
    )

//    LaunchedEffect(key1 = pagerState) {
//        snapshotFlow { pagerState.currentPage }.distinctUntilChanged().collect { page ->
//            pagerState.animateScrollToPage(page)
//        }
//    }

    VerticalPager(
        state = pagerState,
        horizontalAlignment = Alignment.CenterHorizontally,
//        key = { state.videos[it].id },
        beyondViewportPageCount = 1,
        flingBehavior = fling,
    ) {
        var pauseButtonVisibility by remember { mutableStateOf(false) }

        Box(
            modifier = Modifier
                .systemBarsPadding()
                .fillMaxSize()
        ) {
            VideoPlayer(
                video = videos[it],
                pagerState = pagerState,
                pageIndex = it,
                onSingleTap = {
                    pauseButtonVisibility = it.isPlaying
                    it.playWhenReady = !it.isPlaying
                },
                onVideoDispose = { pauseButtonVisibility = false },
                onVideoGoBackground = { pauseButtonVisibility = false },
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(dimensionResource(R.dimen.default_padding))
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Start)
                        .fillMaxWidth(.6f)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(ThemeHeronic.shape.smallAll)
                            .background(ThemeHeronic.colors.onPrimary.copy(.4f))
                    ) {
                        Text(
                            modifier = Modifier.padding(dimensionResource(R.dimen.small_def_padding)),
                            text = "Комментарий к видео №$it",
                            color = ThemeHeronic.colors.primary,
                            textAlign = TextAlign.Start
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.fillMaxWidth(.6f)) {
                        Row(
                            modifier = Modifier
                                .clip(ThemeHeronic.shape.largeAll)
                                .background(ThemeHeronic.colors.onPrimary.copy(.4f)),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            /*Потом заменить на аватарку*/
                            Box(
                                modifier = Modifier
                                    .padding(start = dimensionResource(R.dimen.small_def_padding))
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .clickableRipple { logE("press on avatar") }
                            ) {
                                Icon(
                                    modifier = Modifier.align(Alignment.Center),
                                    painter = painterResource(R.drawable.ic_heronic_logo),
                                    contentDescription = stringResource(R.string.avatar),
                                    tint = ThemeHeronic.colors.secondary
                                )
                            }

                            Text(
                                modifier = Modifier.padding(dimensionResource(R.dimen.small_def_padding) / 2),
                                text = "@никнейм автора",
                                color = ThemeHeronic.colors.secondary
                            )
                        }
                    }

                    ButtonApp(
                        modifier = Modifier.height(dimensionResource(R.dimen.button_details_height)),
                        text = stringResource(R.string.button_details),
                        contentColor = ThemeHeronic.colors.primary,
                        shape = RoundedCornerShape(dimensionResource(R.dimen.button_details_shape)),
                        backgroundColor = ThemeHeronic.colors.secondary,
                        contentPadding = PaddingValues(
                            vertical = dimensionResource(R.dimen.small_def_padding) / 2,
                            horizontal = dimensionResource(R.dimen.default_padding)
                        ),
                        onClick = { /*TODO*/ }
                    )
                }
            }

            AnimatedVisibility(
                visible = pauseButtonVisibility,
                enter = scaleIn(spring(Spring.DampingRatioMediumBouncy)),
                exit = scaleOut(tween(150)),
            ) {
                Icon(
                    modifier = Modifier.size(100.dp),
                    painter = painterResource(R.drawable.play),
                    contentDescription = null,
                    tint = Color.White.copy(0.90f),
                )
            }
        }
    }
}

@androidx.annotation.OptIn(UnstableApi::class)
@Composable
fun VideoPlayer(
    video: MeetingPromo,
    pagerState: PagerState,
    pageIndex: Int,
    onSingleTap: (exoPlayer: ExoPlayer) -> Unit,
    onVideoDispose: () -> Unit = {},
    onVideoGoBackground: () -> Unit = {}
) {
    val context = LocalContext.current

    if (pagerState.settledPage != pageIndex)
        return

    val exoPlayer = remember(context) {
        ExoPlayer.Builder(context).build().apply {
            videoScalingMode = C.VIDEO_SCALING_MODE_SCALE_TO_FIT
            repeatMode = Player.REPEAT_MODE_ONE
            setMediaItem(MediaItem.fromUri(video.videoUrl))
            playWhenReady = true
            prepare()
            addListener(object : Player.Listener {})
        }
    }

    val lifecycleOwner by rememberUpdatedState(LocalLifecycleOwner.current)
    DisposableEffect(key1 = lifecycleOwner) {
        val lifeCycleObserver = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> {
                    exoPlayer.pause()
                    onVideoGoBackground()
                }

                Lifecycle.Event.ON_START -> exoPlayer.play()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(lifeCycleObserver)
        onDispose { lifecycleOwner.lifecycle.removeObserver(lifeCycleObserver) }
    }

    val playerView = remember {
        PlayerView(context).apply {
            player = exoPlayer
            useController = false
            resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
            layoutParams = ViewGroup.LayoutParams(MATCH_PARENT, MATCH_PARENT)
        }
    }

    DisposableEffect(
        key1 = Unit,
        effect = {
            onDispose {
                exoPlayer.release()
                onVideoDispose()
            }
        }
    )

    AndroidView(
        factory = {
            playerView
        },
        modifier = Modifier.pointerInput(Unit) {
            detectTapGestures(
                onTap = {
                    onSingleTap(exoPlayer)
                },
            )
        }
    )

//    ComposableLifecycle { _, lifecycleEvent ->
//        when (lifecycleEvent) {
//            Lifecycle.Event.ON_START -> {
//                viewModel.createPlayer(context)
//            }
//
//            Lifecycle.Event.ON_STOP -> {
//                viewModel.releasePlayer(context.findActivity()?.isChangingConfigurations == true)
//            }
//
//            else -> {
//            }
//        }
//    }
//    Box(
//        modifier = Modifier.fillMaxSize(),
//        contentAlignment = Alignment.Center
//    ) {
//        var showPlayer by remember { mutableStateOf(false) }
//        if (player != null) {
//            PlayerListener(player = player) { playerEvent ->
//                when (playerEvent) {
//                    Player.EVENT_RENDERED_FIRST_FRAME -> {
//                        showPlayer = true
//                    }
//
//                    Player.EVENT_PLAYER_ERROR -> {
//                        viewModel.onPlayerError()
//                    }
//
//                    else -> {
//                    }
//                }
//            }
//
//            val playerView = rememberPlayerView(player = player)
//
////            DisposableEffect(
////                key1 = player,
////                effect = {
////                    onDispose {
////                        logE("Player [onDispose] = releasePlayer()")
////                        viewModel.releasePlayer(false)
////                    }
////                }
////            )
//
//            Player(
//                playerView = playerView,
//                viewModel = viewModel,
//                aspectRatio = 1f
//            )
//        }
//        if (!showPlayer) {
//            VideoThumbnail(video = video)
//        }
//    }
}

@Composable
fun BoxScope.VideoThumbnail(video: MeetingPromo) {
    Image(
//        painter = rememberAsyncImagePainter(
//            model = video.videoPreviewUrl,
//        ),
        painter = painterResource(R.drawable.ic_launcher_background),
        contentDescription = "Preview",
        modifier = Modifier
            .aspectRatio(1f)
            .align(Alignment.Center)
            .fillMaxSize()
    )
}

//@Composable
//fun Player(
//    video: MeetingPromo,
//    pagerState: PagerState,
//    pageIndex: Int,
//    onSingleTap: (ExoPlayer) -> Unit,
//    onVideoDispose: () -> Unit,
//    modifier: Modifier = Modifier,
//) {
//    Box(
//        modifier = modifier
//            .fillMaxSize()
//            .pointerInput(Unit) {
//                detectTapGestures(
//                    onTap = {
//                        viewModel.onTappedScreen()
//                    }
//                )
//            },
//        contentAlignment = Alignment.Center
//    ) {
//        AndroidView(
//            modifier = Modifier.aspectRatio(aspectRatio),
//            factory = { playerView },
//        )
//    }
//}

@Composable
@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
fun rememberPlayerView(player: Player): PlayerView {
    val context = LocalContext.current
    val playerView = remember {
        PlayerView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                MATCH_PARENT,
                MATCH_PARENT
            )
            useController = false
            resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
            setShowBuffering(PlayerView.SHOW_BUFFERING_ALWAYS)
            this.player = player
        }
    }
    DisposableEffect(key1 = player) {
        playerView.player = player
        onDispose {
            playerView.player = null
        }
    }
    return playerView
}

//fun getPlayerView(player: Player, context: Context) = PlayerView(context).apply {
//    layoutParams = ViewGroup.LayoutParams(
//        MATCH_PARENT,
//        MATCH_PARENT
//    )
//    useController = false
//    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
//    setShowBuffering(PlayerView.SHOW_BUFFERING_ALWAYS)
//    this.player = player
//}

@Composable
fun PlayerListener(
    player: Player,
    onEvent: (Int) -> Unit
) {
    DisposableEffect(key1 = player) {
        val listener = object : Player.Listener {
            override fun onRenderedFirstFrame() {
                super.onRenderedFirstFrame()
                onEvent(Player.EVENT_RENDERED_FIRST_FRAME)
            }

            override fun onPlayerError(error: PlaybackException) {
                super.onPlayerError(error)
                onEvent(Player.EVENT_PLAYER_ERROR)
            }
        }
        player.addListener(listener)
        onDispose {
            player.removeListener(listener)
        }
    }
}

@Composable
fun ComposableLifecycle(
    lifeCycleOwner: LifecycleOwner = LocalLifecycleOwner.current,
    onEvent: (LifecycleOwner, Lifecycle.Event) -> Unit
) {
    DisposableEffect(lifeCycleOwner) {
        val observer = LifecycleEventObserver { source, event ->
            onEvent(source, event)
        }
        lifeCycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifeCycleOwner.lifecycle.removeObserver(observer)
        }
    }
}