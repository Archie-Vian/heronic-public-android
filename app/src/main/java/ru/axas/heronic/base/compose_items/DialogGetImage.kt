package ru.axas.heronic.base.compose_items

import android.content.res.Resources
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.nicos.imagepickerandroid.image_picker.PickMultipleImages
import com.nicos.imagepickerandroid.image_picker.PickSingleImage
import com.nicos.imagepickerandroid.image_picker.PickSingleVideo
import com.nicos.imagepickerandroid.image_picker.TakeSingleCameraImage
import com.nicos.imagepickerandroid.image_picker.pickMultipleImages
import com.nicos.imagepickerandroid.image_picker.pickSingleImage
import com.nicos.imagepickerandroid.image_picker.pickSingleVideo
import com.nicos.imagepickerandroid.image_picker.takeSingleCameraImage
import ru.axas.heronic.R
import ru.axas.heronic.base.compose_items.utils.PermissionsModule
import ru.axas.heronic.base.utils.logD
import ru.axas.heronic.models.local.gDMessage
import ru.axas.heronic.ui.theme.ThemeHeronic


//@Composable
//fun DialogGetImage(
//    onDismiss: () -> Unit,
//    uploadPhoto: (Uri) -> Unit,
//) {
//    var isViewDialog by remember { mutableStateOf(false) }
//    val permission = PermissionsModule.launchPermissionCameraAndGallery { permition ->
//        if (permition) {
//            isViewDialog = true
//        } else {
//            isViewDialog = false
//            onDismiss.invoke()
//            gDMessage(Resources.getSystem().getString(R.string.text_missing_permission))
//        }
//    }
//
//    LaunchedEffect(key1 = Unit, block = {
//        permission.invoke()
//    })
//
//
//    if (isViewDialog) {
//        Dialog(onDismissRequest = onDismiss) {
//            val gallerySecondStep =
//                PermissionsModule.galleryLauncher { uri ->
//                    uploadPhoto(uri)
//                    onDismiss()
//                }
//            val cameraLauncherStep =
//                PermissionsModule.cameraLauncher { uri ->
//                    uploadPhoto(uri)
//                    onDismiss()
//                }
//            Column(
//                modifier = Modifier
//                    .wrapContentHeight()
//                    .clip(ThemeHeronic.shape.mediumAll)
//                    .background(ThemeHeronic.colors.primary)
//                    .padding(dimensionResource(R.dimen.default_padding))
//            ) {
//                ButtonRowOutLine(
//                    modifier = Modifier
//                        .fillMaxWidth(),
//                    onClick = {
//                        cameraLauncherStep.invoke()
//                    },
//                    text = stringResource(R.string.button_open_camera)
//                )
//
//                ButtonRowOutLine(
//                    modifier = Modifier
//                        .padding(top = dimensionResource(R.dimen.default_padding) / 2)
//                        .fillMaxWidth(),
//                    onClick = {
//                        gallerySecondStep.invoke()
//
//                    },
//                    text = stringResource(R.string.button_open_galery)
//                )
//
//                ButtonApp(
//                    modifier = Modifier
//                        .padding(top = dimensionResource(R.dimen.default_padding) / 2)
//                        .fillMaxWidth(),
//                    text = stringResource(R.string.button_cancel), onClick = onDismiss
//                )
//
//            }
//        }
//    }
//}

@Composable
fun DialogGetImageNew(
    onDismiss: () -> Unit,
    uploadPhoto: (Bitmap,  Uri) -> Unit
) {
    var isViewDialog by remember { mutableStateOf(false) }
    val permission = PermissionsModule.launchPermissionCameraAndGallery { permition ->
        if (permition) {
            isViewDialog = true
        } else {
            isViewDialog = false
            onDismiss.invoke()
            gDMessage(Resources.getSystem().getString(R.string.text_missing_permission))
        }
    }

    val uriValue = remember {
        mutableStateOf(Uri.EMPTY)
    }

    //Initialize the call back
    PickSingleImage(scaleBitmapModel = null, listener = { bitmap, uri ->
        if (bitmap != null) {
            uriValue.value = uri
            uploadPhoto(bitmap, uriValue.value)
            onDismiss.invoke()
            logD("image uri: ${uriValue.value}")
        }
    }
    )

    TakeSingleCameraImage(scaleBitmapModel = null) {bitmap, uri ->
        if (bitmap != null) {
            uriValue.value = uri
            uploadPhoto(bitmap, uriValue.value)
            onDismiss.invoke()
            logD("image uri: ${uriValue.value}")
        }
    }

    PickSingleVideo {

    }



    LaunchedEffect(key1 = Unit, block = {
        permission.invoke()
    })


    if (isViewDialog) {
        Dialog(onDismissRequest = onDismiss) {
            Column(
                modifier = Modifier
                    .wrapContentHeight()
                    .clip(ThemeHeronic.shape.mediumAll)
                    .background(ThemeHeronic.colors.primary)
                    .padding(dimensionResource(R.dimen.default_padding))
            ) {
                ButtonRowOutLine(
                    modifier = Modifier
                        .fillMaxWidth(),
                    onClick = {
//                        cameraLauncherStep.invoke()
                        takeSingleCameraImage()
                    },
                    text = stringResource(R.string.button_open_camera)
                )

                ButtonRowOutLine(
                    modifier = Modifier
                        .padding(top = dimensionResource(R.dimen.default_padding) / 2)
                        .fillMaxWidth(),
                    onClick = {
//                        gallerySecondStep.invoke()
                        pickSingleVideo()
                    },
                    text = stringResource(R.string.button_open_galery)
                )

                ButtonApp(
                    modifier = Modifier
                        .padding(top = dimensionResource(R.dimen.default_padding) / 2)
                        .fillMaxWidth(),
                    text = stringResource(R.string.button_cancel), onClick = onDismiss
                )

            }
        }
    }
}

@Composable
fun DialogGetMultiImageNew(
    onDismiss: () -> Unit,
    uploadPhoto: (MutableList<Bitmap>, MutableList<Uri>) -> Unit,
) {
    var isViewDialog by remember { mutableStateOf(false) }
    val permission = PermissionsModule.launchPermissionCameraAndGallery { permition ->
        if (permition) {
            isViewDialog = true
        } else {
            isViewDialog = false
            onDismiss.invoke()
            gDMessage(Resources.getSystem().getString(R.string.text_missing_permission))
        }
    }

//    val uriValue = remember {
//        mutableStateOf(Uri.EMPTY)
//    }

    PickMultipleImages(scaleBitmapModel = null) { bitmaps, uris ->
            if (!bitmaps.isNullOrEmpty()){
                    uploadPhoto(bitmaps, uris!!)
                onDismiss.invoke()
            }
    }

    TakeSingleCameraImage(scaleBitmapModel = null) {bitmap, uri ->
        if (bitmap != null) {
            uploadPhoto(mutableListOf(bitmap) ,mutableListOf(uri!!))
            onDismiss.invoke()
//            uriValue.value = uri
//            logD("image uri: ${uriValue.value}")
        }
    }


    LaunchedEffect(key1 = Unit, block = {
        permission.invoke()
    })


    if (isViewDialog) {
        Dialog(onDismissRequest = onDismiss) {
            Column(
                modifier = Modifier
                    .wrapContentHeight()
                    .clip(ThemeHeronic.shape.mediumAll)
                    .background(ThemeHeronic.colors.primary)
                    .padding(dimensionResource(R.dimen.default_padding))
            ) {
                ButtonRowOutLine(
                    modifier = Modifier
                        .fillMaxWidth(),
                    onClick = {
//                        cameraLauncherStep.invoke()
                        takeSingleCameraImage()
                    },
                    text = stringResource(R.string.button_open_camera)
                )

                ButtonRowOutLine(
                    modifier = Modifier
                        .padding(top = dimensionResource(R.dimen.default_padding) / 2)
                        .fillMaxWidth(),
                    onClick = {
//                        gallerySecondStep.invoke()
                        pickMultipleImages()
                    },
                    text = stringResource(R.string.button_open_galery)
                )

                ButtonApp(
                    modifier = Modifier
                        .padding(top = dimensionResource(R.dimen.default_padding) / 2)
                        .fillMaxWidth(),
                    text = stringResource(R.string.button_cancel), onClick = onDismiss
                )

            }
        }
    }
}

