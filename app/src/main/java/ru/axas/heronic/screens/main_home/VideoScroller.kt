package ru.axas.heronic.screens.main_home

import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FILL
import androidx.media3.ui.PlayerView
import coil.compose.rememberAsyncImagePainter
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import ru.axas.heronic.R
import ru.axas.heronic.base.compose_items.ButtonApp
import ru.axas.heronic.base.extensions.clickableRipple
import ru.axas.heronic.base.extensions.findActivity
import ru.axas.heronic.base.utils.logE
import ru.axas.heronic.models.api.VideoData
import ru.axas.heronic.models.state.VideoUiState
import ru.axas.heronic.ui.effect.AnimationEffect
import ru.axas.heronic.ui.effect.PlayerErrorEffect
import ru.axas.heronic.ui.effect.ResetAnimationEffect
import ru.axas.heronic.ui.theme.ThemeHeronic

@Composable
fun VideoScroller(
    modifier: Modifier = Modifier,
    viewModel: VideoScrollerViewModel = hiltViewModel()
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(bottom = dimensionResource(R.dimen.nav_bottom_bar_height)),
        contentAlignment = Alignment.Center
    ) {
        val state by viewModel.state.collectAsState()
        VideoPager(
            state = state,
            viewModel = viewModel
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun VideoPager(
    state: VideoUiState,
    viewModel: VideoScrollerViewModel = hiltViewModel()
) {
    val pagerState = rememberPagerState(pageCount = {state.videos.size})

    LaunchedEffect(key1 = pagerState) {
        snapshotFlow { pagerState.currentPage }.distinctUntilChanged().collect { page ->
            pagerState.animateScrollToPage(page)
        }
    }

    VerticalPager(
        state = pagerState,
        horizontalAlignment = Alignment.CenterHorizontally,
        key = {
            state.videos[it].id
        }
    ) { index ->
        Box(
            modifier = Modifier
                .systemBarsPadding()
                .fillMaxSize()
        ) {

            if (index == pagerState.currentPage) {
                state.playMediaAt(index)
                VideoCard(
                    player = state.player,
                    video = state.videos[index],
                    viewModel = viewModel
                )
            }
            else {
                Box {
                    VideoThumbnail(video = state.videos[index])
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(dimensionResource(R.dimen.default_padding))
            ){

                Box(
                    modifier = Modifier
                        .align(Alignment.Start)
                        .fillMaxWidth(.6f)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(ThemeHeronic.shape.smallAll)
                            .background(ThemeHeronic.colors.onPrimary.copy(.4f))
                    ){
                        Text(
                            modifier = Modifier
                                .padding(dimensionResource(R.dimen.small_def_padding)),
                            text = "Комментарий к видео №$index",
                            color = ThemeHeronic.colors.primary,
                            textAlign = TextAlign.Start
                        )
                    }
                }


                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(.6f)
                    ){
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
                                    modifier = Modifier
                                        .align(Alignment.Center),
                                    painter = painterResource(R.drawable.ic_heronic_logo),
                                    contentDescription = stringResource(R.string.avatar),
                                    tint = ThemeHeronic.colors.secondary
                                )
                            }

                            Text(
                                modifier = Modifier
                                    .padding(dimensionResource(R.dimen.small_def_padding) / 2),
                                text = "@никнейм автора",
                                color = ThemeHeronic.colors.secondary
                            )
                        }
                    }

                    ButtonApp(
                        modifier = Modifier
                            .height(dimensionResource(R.dimen.button_details_height)),
                        text = stringResource(R.string.button_details),
                        contentColor = ThemeHeronic.colors.primary,
                        shape = RoundedCornerShape(dimensionResource(R.dimen.button_details_shape)),
                        backgroundColor = ThemeHeronic.colors.secondary,
                        contentPadding = PaddingValues(vertical = dimensionResource(R.dimen.small_def_padding) / 2, horizontal = dimensionResource(R.dimen.default_padding) ),
                        onClick = { /*TODO*/ })
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .systemBarsPadding()
            .fillMaxSize()
    ){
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
                    .clickableRipple { logE("press on notification") }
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
                        .clickableRipple { logE("press on filters") }
                        .size(dimensionResource(R.dimen.scroller_icon_size))
                        .clip(CircleShape)
                        .background(ThemeHeronic.colors.onPrimary.copy(.4f))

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
                        .clickableRipple { logE("press on map") }
                ) {
                    Icon(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(dimensionResource(R.dimen.small_def_padding) / 2),
                        painter = painterResource(R.drawable.ic_map),
                        contentDescription = stringResource(R.string.button_map),
                        tint = ThemeHeronic.colors.primary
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
    video: VideoData,
    viewModel: VideoScrollerViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    ComposableLifecycle { _, event ->
        when (event) {
            Lifecycle.Event.ON_START -> viewModel.createPlayer(context)
            Lifecycle.Event.ON_STOP -> viewModel.releasePlayer(context.findActivity()?.isChangingConfigurations == true)
            else -> {}
        }
    }
    Box(
        modifier = Modifier
            .fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        var showPlayer by remember { mutableStateOf(false) }
        if (player != null) {
            PlayerListener(
                player = player
            ) { event->
                when (event) {
                    Player.EVENT_RENDERED_FIRST_FRAME -> {
                        showPlayer = true
                    }
                    Player.EVENT_PLAYER_ERROR -> {
                        viewModel.onPlayerError()
                    }
                }
            }
            val playerView = rememberPlayerView(player)
            Player(
                playerView = playerView,
                viewModel = viewModel,
                aspectRatio = video.aspectRatio ?: 1f
            )
        }
        if (!showPlayer) {
            VideoThumbnail(video = video)
        }
    }
}

@Composable
fun BoxScope.VideoThumbnail(
    video: VideoData
) {
    Image(
        painter = rememberAsyncImagePainter(
            model = video.previewImageUri
        ),
        contentDescription = "Preview",
        modifier = Modifier
            .aspectRatio(video.aspectRatio ?: 1f)
            .align(Alignment.Center)
            .fillMaxSize()
    )
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun Player(
    playerView: PlayerView,
    viewModel: VideoScrollerViewModel,
    modifier: Modifier = Modifier,
    aspectRatio: Float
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
    val context = LocalContext.current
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
            factory = { playerView },
            modifier = Modifier
                .aspectRatio(aspectRatio)
                .align(Alignment.Center)
        )
        AnimatedVisibility(
            visibleState = iconVisibleState,
            enter = scaleIn(
                spring(Spring.DampingRatioMediumBouncy)
            ),
            exit = scaleOut(tween(150)),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Icon(
                painter = painterResource(animatedIconDrawable),
                contentDescription = null,
                tint = Color.White.copy(0.90f),
                modifier = Modifier
                    .size(100.dp)
            )
        }
    }
    LaunchedEffect(key1 = true) {
        viewModel.effect.collect { effect->
            when (effect) {
                is PlayerErrorEffect -> {
                    val message = if (effect.code == PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED || effect.code == PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT)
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
                MATCH_PARENT)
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