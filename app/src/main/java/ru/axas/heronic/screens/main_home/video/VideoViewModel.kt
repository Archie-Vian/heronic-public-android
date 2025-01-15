package ru.axas.heronic.screens.main_home.video

import android.content.Context
import androidx.lifecycle.viewModelScope
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.navigation.NavHostController
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.axas.heronic.R
import ru.axas.heronic.base.extensions.toMediaItems
import ru.axas.heronic.base.utils.log.logE
import ru.axas.heronic.base.utils.viewmodel.BaseViewModel
import ru.axas.heronic.data.local.DataStorePrefs
import ru.axas.heronic.domain.use_case.MeetingUseCase
import ru.axas.heronic.models.api.FilterMeetingBody
import ru.axas.heronic.models.api.Meeting
import ru.axas.heronic.models.local.gDLoaderStart
import ru.axas.heronic.models.local.gDLoaderStop
import ru.axas.heronic.screens.meeting.detail.MeetingScreen
import ru.axas.heronic.screens.profile.detail.ProfileScreen
import ru.axas.heronic.ui.effect.AnimationEffect
import ru.axas.heronic.ui.effect.PlayerErrorEffect
import ru.axas.heronic.ui.effect.ResetAnimationEffect
import ru.axas.heronic.ui.effect.VideoEffect
import javax.inject.Inject

data class VideoScreenState(
    val player: Player? = null,
    val token: String = "",
    val isBuffering: Boolean = false,
    val hasNext: Boolean = false
) {
    fun playMediaAt(position: Int) {
        player?.let { player ->
            if (player.currentMediaItemIndex == position && player.isPlaying)
                return
            player.seekToDefaultPosition(position)
            player.playWhenReady = true
            player.prepare()
        }
    }
}

@HiltViewModel
class VideoViewModel @Inject constructor(
    private val meetingUseCase: MeetingUseCase,
    prefs: DataStorePrefs
) : BaseViewModel() {

    private val _viewState = MutableStateFlow(
        VideoScreenState(
            token = prefs.TokenData().getToken() ?: ""
        )
    )
    val viewState = _viewState.asStateFlow()

    private val _effect = MutableSharedFlow<VideoEffect>()
    val effect = _effect.asSharedFlow()

    private var page: Int = 1

    init {
//        viewModelScope.launch(Dispatchers.IO) {
//            repository.fetchData().collect {
//                _state.emit(
//                    VideoUiState(
//                        videos = it
//                    )
//                )
//            }
//        }
    }

    //    @OptIn(UnstableApi::class)
    fun createPlayer(context: Context, meetings: List<Meeting>) {
        _viewState.update { state ->
            if (state.player == null) {
                state.copy(
                    player = ExoPlayer.Builder(context).build().apply {
                        repeatMode = Player.REPEAT_MODE_ONE
                        addListener(getPlayerListener())
                        setMediaItems(meetings.toMediaItems())
                        prepare()
                    }
                )
            } else {
                state
            }
        }

//        if (_viewState.value.player == null) {
//            _viewState.update { state ->
//                state.copy(
//                    player = ExoPlayer.Builder(context).build().apply {
//                        repeatMode = Player.REPEAT_MODE_ONE
//                        addListener(getPlayerListener())
//                        setMediaItems(state.meetings.toMediaItems())
//                        prepare()
//                    }
//                )
//            }
//        }
    }

    fun releasePlayer(isChangingConfigurations: Boolean) {
        if (isChangingConfigurations)
            return
        _viewState.update { state ->
            state.player?.release()
            state.copy(player = null)
        }
    }

    fun onPlayerError() {
        viewModelScope.launch(Dispatchers.Main) {
            viewState.value.player?.let { player ->
                _effect.emit(
                    PlayerErrorEffect(
                        message = player.playerError?.message.toString(),
                        code = player.playerError?.errorCode ?: -1
                    )
                )
            }
        }
    }

    fun onTappedScreen() {
        viewModelScope.launch(Dispatchers.Main) {
            _effect.emit(ResetAnimationEffect)
            viewState.value.player?.let { player ->
                val drawable = if (player.isPlaying) {
                    player.pause()
                    R.drawable.pause
                } else {
                    player.play()
                    R.drawable.play
                }
                _effect.emit(AnimationEffect(drawable))
            }
        }
    }

    private fun getPlayerListener() = object : Player.Listener {
        override fun onRenderedFirstFrame() {

            super.onRenderedFirstFrame()
        }

        override fun onPlayerError(error: PlaybackException) {

            super.onPlayerError(error)
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            _viewState.update {
                it.copy(
                    isBuffering = playbackState == Player.STATE_BUFFERING
                )
            }
            when (playbackState) {
                Player.STATE_BUFFERING -> logE("VIDEO buffering")
                Player.STATE_READY -> logE("VIDEO ready")
                Player.STATE_ENDED -> logE("VIDEO ended")
                Player.STATE_IDLE -> logE("VIDEO idle")
            }
        }
    }

    fun loadMeetings(
        filterBody: FilterMeetingBody,
        currentMeetings: List<Meeting>,
        onSuccess: (List<Meeting>) -> Unit
    ) {
        viewModelScope.launch {
            meetingUseCase.filterMeetings(
                filterBody = filterBody,
                page = page,
                startFlow = ::gDLoaderStart,
                messageFlow = ::message,
                errorFlow = ::gDLoaderStop,
                successFlow = { api ->
                    val meetings = api.data
                    val hasNext = api.meta?.paginator?.hasNext ?: false
                    if (meetings != null) {
                        logE("Что-то произошло")
                        logE("page: $page")
                        _viewState.update { it.copy(hasNext = hasNext) }
                        page++
                        val newMeetings = currentMeetings + meetings.filter {
                            it !in currentMeetings
                        }
                        viewState.value.player?.apply {
                            setMediaItems(newMeetings.toMediaItems())
                            prepare()
                        }
                        onSuccess(newMeetings)
                    }
                }
            )
        }
    }

    fun refreshAfterFirstResponse(hasNext: Boolean) {
        _viewState.update {
            it.copy(hasNext = hasNext)
        }
        page = 1
    }

//    fun updateMeetings(meetings: List<Meeting>) {
//        // костылёчек для фикса бага, когда при применении фильтра видос на плеере не менялся
//        releasePlayer(false)
//        _viewState.update {
//            it.copy(meetings = meetings)
//        }
//    }

    fun goMeetingScreen(navController: NavHostController, meetingId: String) {
        MeetingScreen.route(navController, meetingId)
    }

    fun goProfileScreen(navController: NavHostController, userId: String) {
        ProfileScreen.route(navController, userId)
    }
}