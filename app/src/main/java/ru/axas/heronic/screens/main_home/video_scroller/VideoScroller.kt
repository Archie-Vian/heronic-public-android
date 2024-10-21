package ru.axas.heronic.screens.main_home.video_scroller

import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.AnimationVector
import androidx.compose.animation.core.DecayAnimation
import androidx.compose.animation.core.DecayAnimationSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.TwoWayConverter
import androidx.compose.animation.core.VectorizedDecayAnimationSpec
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.rememberSplineBasedDecay
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.MutatePriority
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.ScrollScope
import androidx.compose.foundation.gestures.TargetedFlingBehavior
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.snapping.SnapLayoutInfoProvider
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.gestures.stopScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerSnapDistance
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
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
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import ru.axas.heronic.R
import ru.axas.heronic.base.compose_items.ButtonApp
import ru.axas.heronic.base.extensions.clickableRipple
import ru.axas.heronic.base.extensions.findActivity
import ru.axas.heronic.base.utils.logE
import ru.axas.heronic.models.api.MeetingPromo
import ru.axas.heronic.ui.effect.AnimationEffect
import ru.axas.heronic.ui.effect.PlayerErrorEffect
import ru.axas.heronic.ui.effect.ResetAnimationEffect
import ru.axas.heronic.ui.theme.ThemeHeronic
import kotlin.random.Random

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

        VideoPager(
            state = state,
            viewModel = viewModel
        )
    }

    DisposableEffect(Unit) {
        onDispose {
            viewModel.releasePlayer(false)
        }
    }
}

@Composable
fun VideoPager(
    state: VideoScreenState,
    viewModel: VideoScrollerViewModel
) {
    val pagerState = rememberPagerState(pageCount = { state.videos.size })

    val fling = PagerDefaults.flingBehavior(
        state = pagerState,
        snapAnimationSpec = tween(
            easing = LinearEasing,
            durationMillis = 300,
        )
    )

    val flingBehavior = PagerDefaults.flingBehavior(
        state = pagerState,
        snapAnimationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        decayAnimationSpec = exponentialDecay()
    )

//    LaunchedEffect(key1 = pagerState) {
//        snapshotFlow { pagerState.currentPage }.distinctUntilChanged().collect { page ->
//            pagerState.animateScrollToPage(page = page)
//        }
//    }

//    val lazyListState = rememberLazyListState()
//    val flingState = rememberSnapFlingBehavior(
//        SnapLayoutInfoProvider(
//            lazyListState = lazyListState,
//            snapPosition = SnapPosition.Start
//        )
//    )
//
//    LazyColumn(
//        modifier = Modifier
//            .systemBarsPadding()
//            .fillMaxSize(),
//        state = lazyListState,
//        flingBehavior = flingState,
//        horizontalAlignment = Alignment.CenterHorizontally,
//        verticalArrangement = Arrangement.Center
//    ) {
//        items(count = state.videos.size, key = { state.videos[it].id }) { index ->
//            Box(
//                modifier = Modifier
//                    .fillParentMaxSize()
//                    .background(Color.Blue),
//                contentAlignment = Alignment.Center
//            ) {
//                val first = lazyListState.firstVisibleItemIndex
//                logE("VerticalPager [videoIndex, lazyListIndex] = $index, $first")
//                if (index == first) {
//                    state.playMediaAt(index)
//                    VideoCard(
//                        player = state.player,
//                        video = state.videos[index],
//                        viewModel = viewModel
//                    )
//                } else {
//                    VideoThumbnail(video = state.videos[index])
//                }
//            }
//        }
//    }

    VerticalPager(
        state = pagerState,
        horizontalAlignment = Alignment.CenterHorizontally,
//        key = { state.videos[it].id },
        beyondViewportPageCount = 1,
        flingBehavior = fling,
    ) { index ->
        Box(
            modifier = Modifier
                .systemBarsPadding()
                .fillMaxSize()
        ) {
            if (index == pagerState.settledPage) {
//                logE("VerticalPager [index, current, target, settled] = $index, ${pagerState.currentPage}, ${pagerState.targetPage}, ${pagerState.settledPage}")
                state.playMediaAt(index)
                VideoCard(
                    player = state.player,
                    video = state.videos[index],
                    viewModel = viewModel
                )
            } else {
//                VideoThumbnail(video = state.videos[index])
            }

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
                            text = "Комментарий к видео №$index",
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
        }
    }
}

@androidx.annotation.OptIn(UnstableApi::class)
@Composable
fun VideoCard(
    player: Player?,
    video: MeetingPromo,
    viewModel: VideoScrollerViewModel
) {
    val context = LocalContext.current

    // fake
//    LaunchedEffect(Unit) {
//        logE("VerticalPager [createPlayer]")
//        viewModel.createPlayer(context)
//    }

    ComposableLifecycle { _, lifecycleEvent ->
        when (lifecycleEvent) {
            Lifecycle.Event.ON_START -> {
                logE("VerticalPager [createPlayer]")
                viewModel.createPlayer(context)
                // fake
//                viewModel.play()
            }

            Lifecycle.Event.ON_STOP -> {
                logE("VerticalPager [releasePlayer]")
                viewModel.releasePlayer(context.findActivity()?.isChangingConfigurations == true)
                // fake
//                viewModel.pause()
            }

            else -> {
            }
        }
    }

    // fake
//    DisposableEffect(Unit) {
//        onDispose {
//            logE("VerticalPager [releasePlayer]")
//            viewModel.releasePlayer(false)
//        }
//    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        var showPlayer by remember { mutableStateOf(false) }
        if (player != null) {
            PlayerListener(player = player) { playerEvent ->
                when (playerEvent) {
                    Player.EVENT_RENDERED_FIRST_FRAME -> {
                        showPlayer = true
                    }

                    Player.EVENT_PLAYER_ERROR -> {
                        viewModel.onPlayerError()
                    }

                    else -> {
                    }
                }
            }

            val playerView = rememberPlayerView(player = player)

            Player(
                playerView = playerView,
                viewModel = viewModel,
                aspectRatio = 1f
            )
        }
        if (!showPlayer) {
//            VideoThumbnail(video = video)
        }
    }
}

@Composable
fun VideoThumbnail(video: MeetingPromo) {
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
fun Player(
    playerView: PlayerView,
    viewModel: VideoScrollerViewModel,
    modifier: Modifier = Modifier,
    aspectRatio: Float,
) {
    var animatedIconDrawable by remember {
        mutableStateOf(0)
    }
    val iconVisibleState = remember {
        MutableTransitionState(false)
    }
    var animationJob: Job? by remember {
        mutableStateOf(null)
    }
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
            modifier = Modifier.aspectRatio(aspectRatio),
            factory = { playerView },
        )

        AnimatedVisibility(
            visibleState = iconVisibleState,
            enter = scaleIn(
                spring(Spring.DampingRatioMediumBouncy)
            ),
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
    LaunchedEffect(key1 = true) {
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
//    DisposableEffect(key1 = player) {
//        playerView.player = player
//        onDispose {
//            playerView.player = null
//        }
//    }
    return playerView
}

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