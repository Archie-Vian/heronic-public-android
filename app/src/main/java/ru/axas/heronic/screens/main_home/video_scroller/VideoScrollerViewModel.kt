package ru.axas.heronic.screens.main_home.video_scroller

import android.content.Context
import androidx.lifecycle.viewModelScope
import androidx.media3.common.Player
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
import ru.axas.heronic.base.utils.logE
import ru.axas.heronic.domain.use_case.UseCaseMeeting
import ru.axas.heronic.models.api.FilterMeetingBody
import ru.axas.heronic.models.api.MeetingPromo
import ru.axas.heronic.models.local.gDLoaderStart
import ru.axas.heronic.models.local.gDLoaderStop
import ru.axas.heronic.ui.effect.AnimationEffect
import ru.axas.heronic.ui.effect.PlayerErrorEffect
import ru.axas.heronic.ui.effect.ResetAnimationEffect
import ru.axas.heronic.ui.effect.VideoEffect
import javax.inject.Inject

data class VideoScreenState(
    val player: Player? = null,
    val videos: List<MeetingPromo> = emptyList()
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
class VideoScrollerViewModel @Inject constructor(
    private val videoUseCase: UseCaseMeeting
) : BaseViewModel() {
    private val _viewState = MutableStateFlow(VideoScreenState())
    val viewState = _viewState.asStateFlow()

    private val _effect = MutableSharedFlow<VideoEffect>()
    val effect = _effect.asSharedFlow()

    init {
        filterMeetings()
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
        _viewState.update { state ->
            if (state.player == null) {
                state.copy(
                    player = ExoPlayer.Builder(context).build().apply {
                        repeatMode = Player.REPEAT_MODE_ONE
                        setMediaItems(state.videos.toMediaItems())
                        prepare()
                    }
                )
            } else {
                state
            }
        }
    }

    fun pause() {
        viewState.value.player?.pause()
    }

    fun play() {
        viewState.value.player?.play()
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

    fun filterMeetings() {
        _viewState.update {
            val videos = buildList {
                add("https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/WeAreGoingOnBullrun.mp4")
                add("https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4")
                add("https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4")
                add("https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4")
                add("https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4")
                add("https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4")
                add("https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerJoyrides.mp4")
                add("https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerMeltdowns.mp4")
                add("https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4")
                add("https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/SubaruOutbackOnStreetAndDirt.mp4")
                add("https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4")
                add("https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/VolkswagenGTIReview.mp4")
                add("https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/WhatCarCanYouGetForAGrand.mp4")
            }
            it.copy(
                videos = videos.mapIndexed { index, meeting ->
                    MeetingPromo(index.toString(), meeting)
                }
            )
        }
    }

//    fun filterMeetings() {
//        viewModelScope.launch {
//            videoUseCase.filterMeetings(
//                filterBody = FilterMeetingBody.mock,
//                startFlow = ::gDLoaderStart,
//                messageFlow = ::message,
//                errorFlow = ::gDLoaderStop,
//                successFlow = { value ->
//                    _viewState.update {
//                        val videos = buildList {
//                            repeat(10) {
//                                addAll(value)
//                            }
//                        }
//                        it.copy(
//                            videos = videos.mapIndexed { index, meeting ->
//                                MeetingPromo(index.toString(), meeting.promoUrl.toString())
//                            }
//                        )
//                    }
//                }
//            )
//        }
//    }
}