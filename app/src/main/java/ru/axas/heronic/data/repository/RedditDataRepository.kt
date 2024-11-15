package ru.axas.heronic.data.repository

import android.util.Log
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import ru.axas.heronic.data.api.video.RedditApi
import ru.axas.heronic.domain.repository.VideoDataRepository
import ru.axas.heronic.models.api.VideoData
import java.util.concurrent.CancellationException
import javax.inject.Inject

class RedditDataRepository @Inject constructor(
    private val api: RedditApi
): VideoDataRepository {
    private val tag = "RedditDataRepository"
    override fun fetchData(): Flow<List<VideoData>> = flow {
        try {
            val response = api.tikTokCringe()
            val videoData = response
                .data
                ?.posts
                ?.map { post ->
                    val video = post.data?.secureMedia?.video
                    val width = video?.width
                    val height = video?.height
                    val aspectRatio = if (width != null && height != null) {
                        width.toFloat() / height.toFloat()
                    } else {
                        null
                    }
                    VideoData(
                        id = post.data?.id.orEmpty(),
                        mediaUri = video?.hlsUrl.orEmpty(),
                        previewImageUri = post.data?.preview?.images?.firstOrNull()?.source?.url.orEmpty(),
                        aspectRatio = aspectRatio
                    )
                }
                ?.filter { videoData ->
                    videoData.id.isNotBlank()
                            && videoData.mediaUri.isNotBlank()
                            && videoData.previewImageUri.isNotBlank()
                }
                .orEmpty()

            emit(videoData)
        } catch (throwable: Throwable) {
            if (throwable is CancellationException) throw throwable
            Log.e(tag, "Error", throwable)
        }
    }
}