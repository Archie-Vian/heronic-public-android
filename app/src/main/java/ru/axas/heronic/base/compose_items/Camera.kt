package ru.axas.heronic.base.compose_items

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import com.canhub.cropper.CropImageContract
import com.canhub.cropper.CropImageContractOptions
import com.canhub.cropper.CropImageOptions
import ru.axas.heronic.base.extensions.rememberState
import ru.axas.heronic.base.utils.logD
import ru.axas.heronic.base.utils.logE
import ru.axas.heronic.base.utils.logV
import ru.axas.video_trimmer.utils.TrimVideo
import java.io.File

@Composable
fun CropCamera(
    onCropBitmap: (ImageBitmap?) -> Unit,
    onCropFilePath: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var bitmap: Bitmap? by remember { mutableStateOf(null) }

    val imageCropLauncher =
        rememberLauncherForActivityResult(contract = CropImageContract()) { result ->
            if (result.isSuccessful) {
                logE("CropCamera [getUriFilePath] = ${result.getUriFilePath(context)}")
                result.uriContent?.let { uri ->
                    //getBitmap method is deprecated in Android SDK 29 or above so we need to do this check here
                    bitmap = if (Build.VERSION.SDK_INT < 28) {
                        MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                    } else {
                        val source = ImageDecoder.createSource(context.contentResolver, uri)
                        ImageDecoder.decodeBitmap(source)
                    }
                    onCropBitmap(bitmap?.asImageBitmap())
                }
                result.getUriFilePath(context)?.let { uriPath ->
                    onCropFilePath(uriPath)
                }
                onDismiss()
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

@Preview
@Composable
fun TrimVideo(
    modifier: Modifier = Modifier,
    onNext: () -> Unit = {},
    onDismiss: () -> Unit = {}
) {
    val context = LocalContext.current
    var uri by rememberState<Uri?> { null }
    val takeOrSelectVideoResultLauncher: ActivityResultLauncher<Intent> =
        rememberLauncherForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            val data = result.data
            if (result.resultCode == Activity.RESULT_OK && data != null) {
                data.data?.let {
                    logV("TrimVideo: Video path:: $it")
                    uri = it
                } ?: Toast.makeText(context, "video uri is null", Toast.LENGTH_SHORT).show()
            } else {
                logE("TrimVideo: takeVideoResultLauncher data is null")
                onDismiss()
            }
        }

    uri?.let {
        OpenTrimActivity(
            videoUri = it.toString(),
            onDismiss = onDismiss,
            onNext = onNext
        )
    }

    LaunchedEffect(Unit) {
        takeOrSelectVideoResultLauncher.launch(Intent(MediaStore.ACTION_VIDEO_CAPTURE))
    }
}

@Composable
private fun OpenTrimActivity(
    videoUri: String,
    onNext: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    val videoTrimResultLauncher: ActivityResultLauncher<Intent> =
        rememberLauncherForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            val data = result.data
            if (result.resultCode == Activity.RESULT_OK && data != null) {
                val uri = Uri.parse(TrimVideo.getTrimmedVideoPath(data))

                val filepath = uri.toString()
                val file = File(filepath)
                val length = file.length()

                logD("TrimVideo [trimmed uri] = $uri")
                logD("TrimVideo: Video size:: ${(length / 1024)}")

                onNext()

                Toast.makeText(
                    context,
                    "Сохранено, размер = ${length / 1024}",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                logV("Не сохранено")
                onDismiss()
            }
        }

    SideEffect {
        TrimVideo
            .activity(videoUri)
            .setTitle("Обработка видео")
            .start(context as Activity, videoTrimResultLauncher)
    }
}