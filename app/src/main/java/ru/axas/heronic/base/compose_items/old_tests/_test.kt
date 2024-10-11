package ru.axas.heronic.base.compose_items.old_tests//package ru.axas.heronic.base.compose_items
//
//import android.content.Context
//import android.graphics.Bitmap
//import android.media.MediaMetadataRetriever
//import android.net.Uri
//import androidx.compose.foundation.Image
//import androidx.compose.foundation.layout.Column
//import androidx.compose.foundation.layout.Spacer
//import androidx.compose.foundation.layout.fillMaxSize
//import androidx.compose.foundation.layout.fillMaxWidth
//import androidx.compose.foundation.layout.height
//import androidx.compose.foundation.layout.padding
//import androidx.compose.material3.Button
//import androidx.compose.material3.Slider
//import androidx.compose.material3.Text
//import androidx.compose.runtime.Composable
//import androidx.compose.runtime.DisposableEffect
//import androidx.compose.runtime.LaunchedEffect
//import androidx.compose.runtime.getValue
//import androidx.compose.runtime.mutableStateOf
//import androidx.compose.runtime.remember
//import androidx.compose.runtime.setValue
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.graphics.asImageBitmap
//import androidx.compose.ui.platform.LocalContext
//import androidx.compose.ui.platform.LocalLifecycleOwner
//import androidx.compose.ui.tooling.preview.Preview
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.viewinterop.AndroidView
//import androidx.core.net.toUri
//import androidx.media3.common.MediaItem
//import androidx.media3.common.Player
//import androidx.media3.exoplayer.ExoPlayer
//import androidx.media3.ui.PlayerView
//import com.arthenica.ffmpegkit.FFmpegKit
//import com.arthenica.ffmpegkit.ReturnCode
//import kotlinx.coroutines.Dispatchers
//import kotlinx.coroutines.withContext
//
//@Composable
//fun VideoPlayer(
//    modifier: Modifier = Modifier,
//    videoUri: Uri,
//    player: ExoPlayer
//) {
//    AndroidView(
//        factory = { context ->
//            PlayerView(context).apply {
//                this.player = player
//                useController = true
//            }
//        },
//        modifier = modifier
//    )
//}
//
//@Composable
//fun rememberExoPlayer(videoUri: Uri): ExoPlayer {
//    val context = LocalContext.current
//    val exoPlayer = remember {
//        ExoPlayer.Builder(context).build().apply {
//            val mediaItem = MediaItem.fromUri(videoUri)
//            setMediaItem(mediaItem)
//            prepare()
//        }
//    }
//
//    DisposableEffect(LocalLifecycleOwner.current.lifecycle) {
//        onDispose {
//            exoPlayer.release()
//        }
//    }
//
//    return exoPlayer
//}
//
//@Composable
//fun RangeSlider(
//    modifier: Modifier = Modifier,
//    min: Float,
//    max: Float,
//    start: Float,
//    end: Float,
//    onStartChange: (Float) -> Unit,
//    onEndChange: (Float) -> Unit
//) {
//    Column(modifier = modifier) {
//        Text("Начало: ${start.toInt()} сек")
//        Slider(
//            value = start,
//            onValueChange = { onStartChange(it) },
//            valueRange = min..end,
//            steps = 0
//        )
//        Spacer(modifier = Modifier.height(16.dp))
//        Text("Конец: ${end.toInt()} сек")
//        Slider(
//            value = end,
//            onValueChange = { onEndChange(it) },
//            valueRange = start..max,
//            steps = 0
//        )
//    }
//}
//
//@Composable
//fun FrameSelector(
//    modifier: Modifier = Modifier,
//    start: Float,
//    end: Float,
//    current: Float,
//    onCurrentChange: (Float) -> Unit,
//    previewBitmap: Bitmap?
//) {
//    Column(modifier = modifier) {
//        if (previewBitmap != null) {
//            Image(
//                bitmap = previewBitmap.asImageBitmap(),
//                contentDescription = "Preview",
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .height(200.dp)
//            )
//        }
//        Slider(
//            value = current,
//            onValueChange = { onCurrentChange(it) },
//            valueRange = start..end,
//            steps = 0
//        )
//    }
//}
//
//fun trimVideo(
//    inputPath: String,
//    outputPath: String,
//    startTime: Float,
//    endTime: Float,
//    onComplete: (Boolean) -> Unit
//) {
//    val cmd = "-i \"$inputPath\" -ss $startTime -to $endTime -c copy \"$outputPath\""
//
//    FFmpegKit.executeAsync(cmd) { session ->
//        val returnCode = session.returnCode
//        if (ReturnCode.isSuccess(returnCode)) {
//            onComplete(true)
//        } else {
//            onComplete(false)
//        }
//    }
//}
//
//fun getFrameAtTime(context: Context, videoUri: Uri, timeMs: Long): Bitmap? {
//    val retriever = MediaMetadataRetriever()
//    return try {
//        retriever.setDataSource(context, videoUri)
//        retriever.getFrameAtTime(timeMs * 1000, MediaMetadataRetriever.OPTION_CLOSEST)
//    } catch (e: Exception) {
//        e.printStackTrace()
//        null
//    } finally {
//        retriever.release()
//    }
//}
//
//@Preview
//@Composable
//fun VideoTrimmerScreen(videoUri: Uri = "http://videocdn.bodybuilding.com/video/mp4/62000/62792m.mp4".toUri()) {
//    val context = LocalContext.current
//    val exoPlayer = rememberExoPlayer(videoUri)
//
//    // Получение длительности видео
//    var duration by remember { mutableStateOf(0L) }
//
//    LaunchedEffect(exoPlayer) {
//        exoPlayer.addListener(object : Player.Listener {
//            override fun onPlaybackStateChanged(state: Int) {
//                if (state == Player.STATE_READY) {
//                    duration = exoPlayer.duration
//                }
//            }
//        })
//    }
//
//    var start by remember { mutableStateOf(0f) }
//    var end by remember { mutableStateOf(duration / 1000f) }
//    var currentFrame by remember { mutableStateOf(start) }
//    var previewBitmap by remember { mutableStateOf<Bitmap?>(null) }
//
//    // Обновляем превью
//    LaunchedEffect(currentFrame) {
//        val time = currentFrame
//        val bitmap = withContext(Dispatchers.IO) {
//            getFrameAtTime(context, videoUri, (time * 1000).toLong())
//        }
//        previewBitmap = bitmap
//    }
//
//    Column(modifier = Modifier.fillMaxSize()) {
//        VideoPlayer(
//            modifier = Modifier
//                .fillMaxWidth()
//                .height(300.dp),
//            videoUri = videoUri,
//            player = exoPlayer
//        )
//
//        RangeSlider(
//            modifier = Modifier.padding(16.dp),
//            min = 0f,
//            max = (duration / 1000f).coerceAtLeast(1f),
//            start = start,
//            end = end,
//            onStartChange = { newStart ->
//                start = newStart.coerceAtMost(end - 1) // Минимальный диапазон 1 секунда
//                if (currentFrame < start) currentFrame = start
//            },
//            onEndChange = { newEnd ->
//                end = newEnd.coerceAtLeast(start + 1)
//                if (currentFrame > end) currentFrame = end
//            }
//        )
//
//        FrameSelector(
//            modifier = Modifier.padding(16.dp),
//            start = start,
//            end = end,
//            current = currentFrame,
//            onCurrentChange = { newCurrent ->
//                currentFrame = newCurrent
//                exoPlayer.seekTo((newCurrent * 1000).toLong())
//            },
//            previewBitmap = previewBitmap
//        )
//
//        Button(
//            onClick = {
//                val inputPath = videoUri.path ?: return@Button
//                val outputPath = "${context.cacheDir.absolutePath}/trimmed_video.mp4"
//                trimVideo(inputPath, outputPath, start, end) { success ->
//                    if (success) {
//                        // Обработка успешной обрезки
//                        // Например, показать сообщение или перейти к следующему экрану
//                    } else {
//                        // Обработка ошибки
//                        // Например, показать сообщение об ошибке
//                    }
//                }
//            },
//            modifier = Modifier
//                .padding(16.dp)
//                .fillMaxWidth()
//        ) {
//            Text("Обрезать видео")
//        }
//    }
//}
