package ru.axas.heronic.screens.main_home.video

import android.content.Context
import android.media.MediaCodec.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING
import androidx.annotation.OptIn
import androidx.lifecycle.viewModelScope
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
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
import ru.axas.heronic.base.utils.viewmodel.BaseViewModel
import ru.axas.heronic.domain.use_case.MeetingUseCase
import ru.axas.heronic.models.api.MeetingPromo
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
class VideoViewModel @Inject constructor(
    private val videoUseCase: MeetingUseCase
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

    @OptIn(UnstableApi::class)
    fun createPlayer(context: Context) {
        _viewState.update { state ->
            if (state.player == null) {
                state.copy(
                    player = ExoPlayer.Builder(context).build().apply {
                        repeatMode = Player.REPEAT_MODE_ONE
//                        videoScalingMode = VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING
                        setMediaItems(state.videos.toMediaItems())
                        prepare()
                    }
                )
            } else {
                state
            }
        }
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
            // TODO - убрать мок
//            val videosMP4 = buildList {
//                add("https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/WeAreGoingOnBullrun.mp4")
//                add("https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4")
//                add("https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4")
//                add("https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4")
//                add("https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4")
//                add("https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4")
//                add("https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerJoyrides.mp4")
//                add("https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerMeltdowns.mp4")
//                add("https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4")
//                add("https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/SubaruOutbackOnStreetAndDirt.mp4")
//                add("https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4")
//                add("https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/VolkswagenGTIReview.mp4")
//                add("https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/WhatCarCanYouGetForAGrand.mp4")
//            }
            val videosMPD = buildList {
                add("http://api.heronic.io/api/video/432ea999-1123-4b76-833c-c00f3b9469b7/playlist.m3u8") // моё 3 (вертикал)
                add("http://api.heronic.io/api/video/397e88ac-1705-44fe-b381-7851c02fb284/manifest.mpd") // моё 2
                add("http://api.heronic.io/api/video/67469d7f-07f6-46de-8e22-332a67f4bbff/manifest.mpd")
                add("https://dash.akamaized.net/envivio/EnvivioDash3/manifest.mpd")
                add("https://dash.akamaized.net/dash264/TestCasesHD/1b/qualcomm/2/MultiRate.mpd")
                add("http://api.heronic.io/api/video/d7fa45f5-b0e7-4796-892e-c09718f35fdc/manifest.mpd") // моё видео
            }
            it.copy(
                videos = videosMPD.mapIndexed { index, meeting ->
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