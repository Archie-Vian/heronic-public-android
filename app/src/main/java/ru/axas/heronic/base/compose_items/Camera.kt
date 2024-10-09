package ru.axas.heronic.base.compose_items

import android.Manifest
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.canhub.cropper.CropImageContract
import com.canhub.cropper.CropImageContractOptions
import com.canhub.cropper.CropImageOptions
import com.oxy.touchbar.Touchbar
import com.oxy.touchbar.TouchbarDefaults
import com.oxy.touchbar.rememberTouchbarState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import ru.axas.heronic.base.compose_items.utils.MediaUtils.getDuration
import ru.axas.heronic.base.compose_items.utils.MediaUtils.loadThumbs
import ru.axas.heronic.base.compose_items.utils.MediaUtils.merge
import ru.axas.heronic.base.compose_items.utils.MediaUtils.recycleNullableUseless
import ru.axas.heronic.base.compose_items.utils.createVideoFile
import ru.axas.heronic.base.utils.logE
import java.io.File
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.roundToLong

//private const val MIME_VIDEO = "video/*"
private const val thumbCount = 28

@Composable
fun CropCamera(
    onCropResult: (ImageBitmap?) -> Unit,
    onDismiss: () -> Unit
) {
    var bitmap: Bitmap? by remember { mutableStateOf(null) }
    val context = LocalContext.current

    val imageCropLauncher =
        rememberLauncherForActivityResult(contract = CropImageContract()) { result ->
            if (result.isSuccessful) {
                result.uriContent?.let { uri ->
                    //getBitmap method is deprecated in Android SDK 29 or above so we need to do this check here
                    bitmap = if (Build.VERSION.SDK_INT < 28) {
                        MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                    } else {
                        val source = ImageDecoder.createSource(context.contentResolver, uri)
                        ImageDecoder.decodeBitmap(source)
                    }
                    onCropResult(bitmap?.asImageBitmap())
                    onDismiss()
                }
            } else {
                //If something went wrong you can handle the error here
                logE("EditProfileScreen", "${result.error}")
                onDismiss()
            }
        }

    SideEffect {
        val cropOptions = CropImageContractOptions(
            null,
            CropImageOptions(imageSourceIncludeGallery = false)
        )
        imageCropLauncher.launch(cropOptions)
    }
}

@Composable
private fun TimeZone(
    millisecond: Long,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 12.sp,
    color: Color = Color.Unspecified
) {
    Text(
        text = remember(millisecond) {
            millisecond.mss()
        },
        fontSize = fontSize,
        color = color,
        modifier = modifier
    )
}

private fun Long.mss(): String {
    if (this < 0L) return "--:--"
    var seconds = this / 1000
    var minutes = 0L
    while (seconds >= 60) {
        seconds -= 60
        minutes++
    }
    val formattedSeconds = minutes.toString().let {
        when (it.length) {
            1 -> "0$it"
            else -> it
        }
    }
    val formattedMinutes = seconds.toString().let {
        when (it.length) {
            1 -> "0$it"
            else -> it
        }
    }
    return "$formattedSeconds:$formattedMinutes"
}

@Composable
fun TrimVideo(
    modifier: Modifier = Modifier,
    onNext: () -> Unit,
//    saveListener: () -> Unit
//    onTrimResult: (Uri?) -> Unit,
//    onDismiss: () -> Unit
) {
    val videoName = "video_${System.currentTimeMillis()}.mp4"
    val configuration = LocalConfiguration.current
    val density = LocalDensity.current
    var duration by remember { mutableLongStateOf(-1L) }
    val context = LocalContext.current
    var videoUri: Uri? by remember { mutableStateOf(null) }

    var enableZHandle by remember { mutableStateOf(false) }

    val touchBarState = rememberTouchbarState(enabled = duration >= 0L)

    val captureVideoLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CaptureVideo()
    ) { captured ->
        if (captured) {
            println("TrimVideo. Uri = $videoUri")
        } else {
            println("TrimVideo. Uri = $videoUri")
//            videoUri = null
        }
    }

//    val selectFileLauncher =
//        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("video/mp4")) { uri ->
//            if (uri != null) {
//                println("TrimVideo: $uri")
//                videoUri = uri
//                captureVideoLauncher.launch(uri)
//                println("TrimVideo: capture launched")
//            }
//        }
//
//    val permissionLauncher =
//        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
//            if (granted) {
//                selectFileLauncher.launch(videoName)
//            }
//        }

    val thumbWidth = with(density) {
        configuration.screenWidthDp.dp.toPx().roundToInt()
    }

    val bitmaps by produceState(
        emptyList(),
        videoUri,
        thumbWidth
    ) {
        loadThumbs(
            context = context,
            uri = videoUri,
            totalCount = thumbCount,
            dstWidth = { w, _ -> min(w, thumbWidth) },
            dstHeight = { w, h ->
                val aw = min(w, thumbWidth).toFloat()
                (aw / w * h).roundToInt()
            }
        ).collect { newBitmaps ->
            recycleNullableUseless(value, newBitmaps)
            value = newBitmaps
        }
    }

    LaunchedEffect(bitmaps) {
        if (bitmaps.size == thumbCount) {
            touchBarState.background?.asAndroidBitmap()?.recycle()
            val merged = merge(bitmaps, Orientation.Horizontal)
            touchBarState.notifyBackground(merged?.asImageBitmap())
        }
    }

    var currentX: Int by remember { mutableIntStateOf(-1) }
    var currentY: Int by remember { mutableIntStateOf(-1) }
    var currentZ: Int by remember { mutableIntStateOf(-1) }

    val bitmap by produceState<Bitmap?>(
        null,
        enableZHandle,
        bitmaps,
        currentX,
        currentY,
        currentZ,
        touchBarState.isXFocus,
        touchBarState.isYFocus
    ) {
        value = bitmaps.getOrNull(
            if (enableZHandle) {
                if (touchBarState.isYFocus && touchBarState.isXFocus) currentZ
                else if (touchBarState.isYFocus) currentY
                else if (touchBarState.isXFocus) currentX
                else currentZ
            } else {
                if (touchBarState.isYFocus) currentY
                else currentX
            }
        )
    }

    DisposableEffect(Unit) {
        onDispose {
            bitmaps.forEach {
                it?.recycle()
            }
        }
    }

    LaunchedEffect(videoUri) {
        duration = if (videoUri == null) -1 else getDuration(context, videoUri)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .then(modifier)
    ) {
        Row(modifier = Modifier.padding(16.dp)) {
            Spacer(modifier = Modifier.weight(1f))
            TextButton(
                colors = ButtonDefaults.buttonColors(),
                onClick = {
                    println("TrimVideo [external path]: ${context.getExternalFilesDir("heronic")}")
                    val contentUri = FileProvider.getUriForFile(
                        context,
                        context.applicationContext.packageName + ".fileprovider",
                        context.getExternalFilesDir("file229.mp4")!!
                    )
                    // TODO - из-за videoUri всё ломается (setDataSource failed)
                    // кста там новая 0x80000000
                    // если videoUri = contentUri ЗДЕСЬ
                    println("TrimVideo [uri]: $contentUri")
                    captureVideoLauncher.launch(contentUri)
//                    permissionLauncher.launch(Manifest.permission.CAMERA)
                }
            ) {
                Text(
                    text = "CAPTURE",
                    style = TextStyle(
                        fontSize = 12.sp,
                        color = LocalContentColor.current
                    )
                )
            }
            TextButton(
                colors = ButtonDefaults.buttonColors(),
                onClick = {
                    // сохранить обрезанное видео
                    onNext()
                }
            ) {
                Text(
                    text = "SAVE",
                    style = TextStyle(
                        fontSize = 12.sp,
                        color = LocalContentColor.current
                    )
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            bitmap?.let {
                Image(
                    bitmap = remember(it) { it.asImageBitmap() },
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            TimeZone(
                millisecond = remember(duration, touchBarState.x) {
                    if (duration == -1L) -1L
                    else (duration * touchBarState.x).roundToLong()
                }
            )
            TimeZone(
                millisecond = remember(duration, touchBarState.z) {
                    if (duration == -1L) -1L
                    else (duration * touchBarState.z).roundToLong()
                }
            )
            TimeZone(
                millisecond = remember(duration, touchBarState.y) {
                    if (duration == -1L) -1L
                    else (duration * touchBarState.y).roundToLong()
                }
            )
        }

        var playing by remember { mutableStateOf(false) }
        val scope = rememberCoroutineScope()

        DisposableEffect(enableZHandle, playing, duration) {
            val job = if (enableZHandle && playing) {
                scope.launch(Dispatchers.IO) {
                    val delta = 5f / duration
                    while (true) {
                        delay(5L)
                        val target = (touchBarState.z + delta).coerceIn(0f, 1f)
                        touchBarState.notify(z = target)
                        if (target == 1f) {
                            playing = false
                            touchBarState.notify(z = 0f)
                        }
                    }
                }
            } else null
            onDispose {
                job?.cancel()
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            AnimatedVisibility(visible = enableZHandle) {
                Surface(
                    onClick = { playing = !playing },
                    color = Color.Transparent,
                    contentColor = TouchbarDefaults.EdgeColor,
                    shape = RoundedCornerShape(15),
                    modifier = Modifier
                        .height(TouchbarDefaults.HeightDp)
                        .aspectRatio(4 / 3f)
                ) {
                    Icon(
                        imageVector = if (playing) Icons.Rounded.Clear
                        else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }
            Touchbar(
                state = touchBarState,
                enableZHandle = enableZHandle,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .align(Alignment.End),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = enableZHandle,
                onCheckedChange = { enableZHandle = it }
            )
            Text(
                text = "Z-HANDLE",
                fontSize = 10.sp,
            )
        }

        LaunchedEffect(touchBarState.x) {
            val target = (touchBarState.x * thumbCount).roundToInt()
            if (currentX != target) currentX = target
        }
        LaunchedEffect(touchBarState.y) {
            val target = (touchBarState.y * thumbCount).roundToInt()
            if (currentY != target) currentY = target
        }
        LaunchedEffect(touchBarState.z) {
            val target = (touchBarState.z * thumbCount).roundToInt()
            if (currentZ != target) currentZ = target
        }
    }
}