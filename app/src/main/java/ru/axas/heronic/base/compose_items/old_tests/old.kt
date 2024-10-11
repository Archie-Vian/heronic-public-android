package ru.axas.heronic.base.compose_items.old_tests

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Rect
import android.media.MediaMetadataRetriever
import android.net.Uri
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.withContext
import ru.axas.heronic.base.utils.logE

//package ru.axas.heronic.base.compose_items
//
//import android.graphics.Bitmap
//import android.net.Uri
//import android.widget.Toast
//import androidx.activity.compose.rememberLauncherForActivityResult
//import androidx.activity.result.contract.ActivityResultContracts
//import androidx.compose.animation.AnimatedVisibility
//import androidx.compose.foundation.Image
//import androidx.compose.foundation.background
//import androidx.compose.foundation.gestures.Orientation
//import androidx.compose.foundation.layout.Arrangement
//import androidx.compose.foundation.layout.Box
//import androidx.compose.foundation.layout.Column
//import androidx.compose.foundation.layout.Row
//import androidx.compose.foundation.layout.Spacer
//import androidx.compose.foundation.layout.aspectRatio
//import androidx.compose.foundation.layout.fillMaxSize
//import androidx.compose.foundation.layout.fillMaxWidth
//import androidx.compose.foundation.layout.height
//import androidx.compose.foundation.layout.padding
//import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.rounded.Clear
//import androidx.compose.material.icons.rounded.PlayArrow
//import androidx.compose.material3.ButtonDefaults
//import androidx.compose.material3.Checkbox
//import androidx.compose.material3.Icon
//import androidx.compose.material3.LocalContentColor
//import androidx.compose.material3.MaterialTheme
//import androidx.compose.material3.Surface
//import androidx.compose.material3.Text
//import androidx.compose.material3.TextButton
//import androidx.compose.runtime.Composable
//import androidx.compose.runtime.DisposableEffect
//import androidx.compose.runtime.LaunchedEffect
//import androidx.compose.runtime.getValue
//import androidx.compose.runtime.mutableIntStateOf
//import androidx.compose.runtime.mutableLongStateOf
//import androidx.compose.runtime.mutableStateOf
//import androidx.compose.runtime.produceState
//import androidx.compose.runtime.remember
//import androidx.compose.runtime.rememberCoroutineScope
//import androidx.compose.runtime.setValue
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.graphics.asAndroidBitmap
//import androidx.compose.ui.graphics.asImageBitmap
//import androidx.compose.ui.platform.LocalConfiguration
//import androidx.compose.ui.platform.LocalContext
//import androidx.compose.ui.platform.LocalDensity
//import androidx.compose.ui.text.TextStyle
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.unit.sp
//import com.oxy.touchbar.Touchbar
//import com.oxy.touchbar.TouchbarDefaults
//import com.oxy.touchbar.rememberTouchbarState
//import kotlinx.coroutines.Dispatchers
//import kotlinx.coroutines.delay
//import kotlinx.coroutines.launch
//import ru.axas.heronic.base.compose_items.utils.MediaUtils.getDuration
//import ru.axas.heronic.base.compose_items.utils.MediaUtils.loadThumbs
//import ru.axas.heronic.base.compose_items.utils.MediaUtils.merge
//import ru.axas.heronic.base.compose_items.utils.MediaUtils.recycleNullableUseless
//import ru.axas.heronic.base.compose_items.utils.createVideoFile
//import ru.axas.heronic.base.compose_items.utils.getUri
//import ru.axas.heronic.base.utils.logE
//import java.io.File
//import kotlin.math.min
//import kotlin.math.roundToInt
//import kotlin.math.roundToLong
//
//private const val thumbCount = 28
//
//@Composable
//private fun Trim1Video(
//    modifier: Modifier = Modifier,
//    onNext: () -> Unit,
////    saveListener: () -> Unit
////    onTrimResult: (Uri?) -> Unit,
////    onDismiss: () -> Unit
//) {
//    val configuration = LocalConfiguration.current
//    val density = LocalDensity.current
//    val context = LocalContext.current
//    var duration by remember { mutableLongStateOf(-1L) }
//    var enableZHandle by remember { mutableStateOf(false) }
//    val touchBarState = rememberTouchbarState(enabled = duration >= 0L)
//
//    val recordVideoLauncher = rememberLauncherForActivityResult(
//        ActivityResultContracts.CaptureVideo()
//    ) { success ->
//        Toast.makeText(context, "Success: $success", Toast.LENGTH_SHORT).show()
//    }
//    var videoFile by remember {
//        mutableStateOf<File?>(null)
//    }
//    var videoUri by remember {
//        mutableStateOf<Uri?>(null)
//    }
//
//    val thumbWidth = with(density) {
//        configuration.screenWidthDp.dp.toPx().roundToInt()
//    }
//
//    val bitmaps by produceState(
//        emptyList(),
//        videoUri,
//        thumbWidth
//    ) {
//        loadThumbs(
//            context = context,
//            uri = videoUri,
//            totalCount = thumbCount,
//            dstWidth = { w, _ -> min(w, thumbWidth) },
//            dstHeight = { w, h ->
//                val aw = min(w, thumbWidth).toFloat()
//                (aw / w * h).roundToInt()
//            }
//        ).collect { newBitmaps ->
//            recycleNullableUseless(value, newBitmaps)
//            value = newBitmaps
//        }
//    }
//
//    LaunchedEffect(bitmaps) {
//        if (bitmaps.size == thumbCount) {
//            touchBarState.background?.asAndroidBitmap()?.recycle()
//            val merged = merge(bitmaps, Orientation.Horizontal)
//            touchBarState.notifyBackground(merged?.asImageBitmap())
//        }
//    }
//
//    var currentX: Int by remember { mutableIntStateOf(-1) }
//    var currentY: Int by remember { mutableIntStateOf(-1) }
//    var currentZ: Int by remember { mutableIntStateOf(-1) }
//
//    val bitmap by produceState<Bitmap?>(
//        null,
//        enableZHandle,
//        bitmaps,
//        currentX,
//        currentY,
//        currentZ,
//        touchBarState.isXFocus,
//        touchBarState.isYFocus
//    ) {
//        value = bitmaps.getOrNull(
//            if (enableZHandle) {
//                if (touchBarState.isYFocus && touchBarState.isXFocus) currentZ
//                else if (touchBarState.isYFocus) currentY
//                else if (touchBarState.isXFocus) currentX
//                else currentZ
//            } else {
//                if (touchBarState.isYFocus) currentY
//                else currentX
//            }
//        )
//    }
//
//    DisposableEffect(Unit) {
//        onDispose {
//            bitmaps.forEach {
//                it?.recycle()
//            }
//        }
//    }
//
//    LaunchedEffect(videoUri) {
//        duration = if (videoUri == null) -1 else getDuration(context, videoUri)
//    }
//
//    Column(
//        modifier = Modifier
//            .fillMaxSize()
//            .background(MaterialTheme.colorScheme.background)
//            .then(modifier)
//    ) {
//        Row(modifier = Modifier.padding(16.dp)) {
//            Spacer(modifier = Modifier.weight(1f))
//            TextButton(
//                colors = ButtonDefaults.buttonColors(),
//                onClick = {
//                    videoFile = context.createVideoFile()
//                    logE("TrimVideo", videoFile?.absolutePath.toString())
//                    videoUri = videoFile?.getUri(context = context)
//                    videoUri?.let { recordVideoLauncher.launch(it) }
//                }
//            ) {
//                Text(
//                    text = "RECORD",
//                    style = TextStyle(
//                        fontSize = 12.sp,
//                        color = LocalContentColor.current
//                    )
//                )
//            }
//            TextButton(
//                colors = ButtonDefaults.buttonColors(),
//                onClick = {
//                    // сохранить обрезанное видео
//                    onNext()
//                }
//            ) {
//                Text(
//                    text = "SAVE",
//                    style = TextStyle(
//                        fontSize = 12.sp,
//                        color = LocalContentColor.current
//                    )
//                )
//            }
//        }
//        Box(
//            modifier = Modifier
//                .fillMaxWidth()
//                .weight(1f)
//        ) {
//            bitmap?.let {
//                Image(
//                    bitmap = remember(it) { it.asImageBitmap() },
//                    contentDescription = null,
//                    modifier = Modifier.fillMaxSize()
//                )
//            }
//        }
//
//        Row(
//            horizontalArrangement = Arrangement.SpaceBetween,
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(horizontal = 16.dp, vertical = 12.dp)
//        ) {
////            TimeZone(
////                millisecond = remember(duration, touchBarState.x) {
////                    if (duration == -1L) -1L
////                    else (duration * touchBarState.x).roundToLong()
////                }
////            )
////            TimeZone(
////                millisecond = remember(duration, touchBarState.z) {
////                    if (duration == -1L) -1L
////                    else (duration * touchBarState.z).roundToLong()
////                }
////            )
////            TimeZone(
////                millisecond = remember(duration, touchBarState.y) {
////                    if (duration == -1L) -1L
////                    else (duration * touchBarState.y).roundToLong()
////                }
////            )
//        }
//
//        var playing by remember { mutableStateOf(false) }
//        val scope = rememberCoroutineScope()
//
//        DisposableEffect(enableZHandle, playing, duration) {
//            val job = if (enableZHandle && playing) {
//                scope.launch(Dispatchers.IO) {
//                    val delta = 5f / duration
//                    while (true) {
//                        delay(5L)
//                        val target = (touchBarState.z + delta).coerceIn(0f, 1f)
//                        touchBarState.notify(z = target)
//                        if (target == 1f) {
//                            playing = false
//                            touchBarState.notify(z = 0f)
//                        }
//                    }
//                }
//            } else null
//            onDispose {
//                job?.cancel()
//            }
//        }
//
//        Row(
//            verticalAlignment = Alignment.CenterVertically,
//            horizontalArrangement = Arrangement.spacedBy(16.dp),
//            modifier = Modifier.padding(horizontal = 16.dp)
//        ) {
//            AnimatedVisibility(visible = enableZHandle) {
//                Surface(
//                    onClick = { playing = !playing },
//                    color = Color.Transparent,
//                    contentColor = TouchbarDefaults.EdgeColor,
//                    shape = RoundedCornerShape(15),
//                    modifier = Modifier
//                        .height(TouchbarDefaults.HeightDp)
//                        .aspectRatio(4 / 3f)
//                ) {
//                    Icon(
//                        imageVector = if (playing) Icons.Rounded.Clear
//                        else Icons.Rounded.PlayArrow,
//                        contentDescription = null,
//                        modifier = Modifier.padding(8.dp)
//                    )
//                }
//            }
//            Touchbar(
//                state = touchBarState,
//                enableZHandle = enableZHandle,
//                modifier = Modifier.weight(1f)
//            )
//        }
//
//        Row(
//            modifier = Modifier
//                .padding(horizontal = 16.dp)
//                .align(Alignment.End),
//            verticalAlignment = Alignment.CenterVertically
//        ) {
//            Checkbox(
//                checked = enableZHandle,
//                onCheckedChange = { enableZHandle = it }
//            )
//            Text(
//                text = "Z-HANDLE",
//                fontSize = 10.sp,
//            )
//        }
//
//        LaunchedEffect(touchBarState.x) {
//            val target = (touchBarState.x * thumbCount).roundToInt()
//            if (currentX != target) currentX = target
//        }
//        LaunchedEffect(touchBarState.y) {
//            val target = (touchBarState.y * thumbCount).roundToInt()
//            if (currentY != target) currentY = target
//        }
//        LaunchedEffect(touchBarState.z) {
//            val target = (touchBarState.z * thumbCount).roundToInt()
//            if (currentZ != target) currentZ = target
//        }
//    }
//}
//
//object MediaUtils {
//    fun loadThumbs(
//        context: Context,
//        uri: Uri?,
//        totalCount: Int = 28,
//        oneByOne: Boolean = true,
//        dstWidth: (width: Int, height: Int) -> Int = { it, _ -> it },
//        dstHeight: (width: Int, height: Int) -> Int = { _, it -> it }
//    ): Flow<List<Bitmap?>> = channelFlow {
//        try {
//            var bitmaps = emptyList<Bitmap?>()
//            MediaMetadataRetriever().use { retriever ->
//                retriever.setDataSource(context, uri)
//                val duration = retriever.extractMetadata(
//                    MediaMetadataRetriever.METADATA_KEY_DURATION
//                )?.toInt() ?: -1
//
//                val deltaTime = duration / totalCount * 1000
//
//                withContext(Dispatchers.IO) {
//                    repeat(totalCount) { i ->
//                        logE("TrimVideo [deltaTime * i] = ${deltaTime * i}")
//                        val bitmap = retriever.getFrameAtTime(
//                            (deltaTime.toLong() * i),
//                            MediaMetadataRetriever.OPTION_CLOSEST_SYNC
//                        )
//                        bitmaps = bitmaps + bitmap?.let {
//                            Bitmap.createScaledBitmap(
//                                it,
//                                dstWidth(it.width, it.height),
//                                dstHeight(it.width, it.height),
//                                true
//                            )
//                        }
//                        bitmap?.recycle()
//                        if (oneByOne) send(bitmaps)
//                    }
//                }
//                if (!oneByOne) send(bitmaps)
//
//            }
//        } catch (ignored: Exception) {
//
//        }
//    }
//
//    suspend fun getDuration(
//        context: Context,
//        uri: Uri?
//    ): Long = coroutineScope {
//        MediaMetadataRetriever().use { retriever ->
//            withContext(Dispatchers.IO) {
//                retriever.setDataSource(context, uri)
//                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
//                    ?.toLong() ?: -1L
//            }
//        }
//    }
//
//    suspend fun recycleUseless(old: List<Bitmap>, new: List<Bitmap>) = coroutineScope {
//        withContext(Dispatchers.IO) {
//            old.forEach { bitmap ->
//                if (bitmap !in new) bitmap.recycle()
//            }
//        }
//    }
//
//    suspend fun recycleNullableUseless(old: List<Bitmap?>, new: List<Bitmap?>) = coroutineScope {
//        recycleUseless(old.filterNotNull(), new.filterNotNull())
//    }
//
//    suspend fun merge(
//        bitmaps: List<Bitmap?>,
//        orientation: Orientation = Orientation.Horizontal,
//        shortPixel: Int = 48,
//    ): Bitmap? = coroutineScope {
//        if (bitmaps.all { it == null }) null
//        else withContext(Dispatchers.IO) {
//            when (orientation) {
//                Orientation.Vertical -> bitmaps.mergeVertical(shortPixel)
//                Orientation.Horizontal -> bitmaps.mergeHorizontal(shortPixel)
//            }
//        }
//    }
//
//    private fun List<Bitmap?>.mergeHorizontal(shortPixel: Int): Bitmap? {
//        val oh = maxOf { it?.height ?: 0 }
//        val ow = sumOf { it?.width ?: 0 }
//        val h = shortPixel
//        val r = oh / h
//        val w = ow / r
//        val pw = w / size
//        return Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).apply {
//            Canvas(this).apply {
//                var total = 0
//                forEach {
//                    it?.let { drawBitmap(it, null, Rect(total, 0, total + pw, h), null) }
//                    total += pw
//                }
//            }
//        }
//    }
//
//    private fun List<Bitmap?>.mergeVertical(shortPixel: Int): Bitmap? {
//        val ow = maxOf { it?.width ?: 0 }
//        val oh = sumOf { it?.height ?: 0 }
//        val w = shortPixel
//        val r = ow / w
//        val h = oh / r
//        val ph = h / size
//
//        return Bitmap.createBitmap(w, h, Bitmap.Config.RGBA_F16).apply {
//            Canvas(this).apply {
//                var total = 0
//                forEach {
//                    it?.let { drawBitmap(it, null, Rect(0, total, h, total + ph), null) }
//                    total += ph
//                }
//            }
//        }
//    }
//}
//
//@Composable
//private fun TimeZone(
//    millisecond: Long,
//    modifier: Modifier = Modifier,
//    fontSize: TextUnit = 12.sp,
//    color: Color = Color.Unspecified
//) {
//    Text(
//        text = remember(millisecond) {
//            millisecond.mss()
//        },
//        fontSize = fontSize,
//        color = color,
//        modifier = modifier
//    )
//}
//
//private fun Long.mss(): String {
//    if (this < 0L) return "--:--"
//    var seconds = this / 1000
//    var minutes = 0L
//    while (seconds >= 60) {
//        seconds -= 60
//        minutes++
//    }
//    val formattedSeconds = minutes.toString().let {
//        when (it.length) {
//            1 -> "0$it"
//            else -> it
//        }
//    }
//    val formattedMinutes = seconds.toString().let {
//        when (it.length) {
//            1 -> "0$it"
//            else -> it
//        }
//    }
//    return "$formattedSeconds:$formattedMinutes"
//}