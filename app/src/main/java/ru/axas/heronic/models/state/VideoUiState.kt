package ru.axas.heronic.models.state

import androidx.media3.common.Player
import ru.axas.heronic.models.api.VideoData

data class VideoUiState(
    val player: Player? = null,
    val videos: List<VideoData> = emptyList()
) {

    fun playMediaAt(position: Int) {
        player?.let { player->
            if (player.currentMediaItemIndex == position && player.isPlaying)
                return

            player.seekToDefaultPosition(position)
            player.playWhenReady = true
            player.prepare()
        }
    }
}