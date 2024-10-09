package ru.axas.heronic.base.compose_items

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import com.canhub.cropper.CropImageContract
import ru.axas.heronic.base.utils.logE
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.canhub.cropper.CropImageContractOptions
import com.canhub.cropper.CropImageOptions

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