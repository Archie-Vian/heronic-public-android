package ru.axas.heronic.screens.main_home.video_scroller

import android.content.Context
import androidx.lifecycle.viewModelScope
import androidx.media3.exoplayer.ExoPlayer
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
import ru.axas.heronic.base.utils.BaseViewModel
import ru.axas.heronic.data.repository.RedditDataRepository
import ru.axas.heronic.domain.use_case.UseCaseMeeting
import ru.axas.heronic.models.local.gDLoaderStart
import ru.axas.heronic.models.local.gDLoaderStop
import ru.axas.heronic.models.state.VideoUiState
import ru.axas.heronic.screens.calendar_screen.CalendarScreenState
import ru.axas.heronic.ui.effect.AnimationEffect
import ru.axas.heronic.ui.effect.PlayerErrorEffect
import ru.axas.heronic.ui.effect.ResetAnimationEffect
import ru.axas.heronic.ui.effect.VideoEffect
import javax.inject.Inject

@HiltViewModel
class VideoScrollerViewModel @Inject constructor(
    private val videoUseCase: UseCaseMeeting
) : BaseViewModel() {

    private val _state = MutableStateFlow(VideoUiState())
    val state = _state.asStateFlow()

    private val _effect = MutableSharedFlow<VideoEffect>()
    val effect = _effect.asSharedFlow()

    init {
//        fun getMeetings() {
//            viewModelScope.launch {
//                videoUseCase.filterMeetings(
//                    startFlow = ::gDLoaderStart,
//                    messageFlow = ::message,
//                    errorFlow = ::gDLoaderStop,
//                    successFlow = { value ->
//                        _viewState.update { CalendarScreenState.Success(value) }
//                    }
//                )
//            }
//        }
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

    fun createPlayer(context: Context) {
        _state.update { state ->
            if (state.player == null) {
                state.copy(player = ExoPlayer.Builder(context).build().apply {
                    repeatMode = androidx.media3.common.Player.REPEAT_MODE_ONE
                    setMediaItems(state.videos.toMediaItems())
                    prepare()
                })
            } else
                state
        }
    }

    fun releasePlayer(isChangingConfigurations: Boolean) {
        if (isChangingConfigurations)
            return
        _state.update { state ->
            state.player?.release()
            state.copy(player = null)
        }
    }

    fun onPlayerError() {
        viewModelScope.launch(Dispatchers.Main) {
            state.value.player?.let { player ->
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
            state.value.player?.let { player ->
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
}