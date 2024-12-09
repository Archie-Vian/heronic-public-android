package ru.axas.heronic.base.extensions

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.net.Uri
import android.provider.OpenableColumns
import androidx.annotation.DrawableRes
import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisallowComposableCalls
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.media3.common.MediaItem
import androidx.navigation.NavHostController
import ru.axas.heronic.base.utils.viewmodel.BaseViewModel
import ru.axas.heronic.models.api.MeetingPromo
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlin.jvm.internal.ClassBasedDeclarationContainer
import kotlin.reflect.KClass

@Suppress("UPPER_BOUND_VIOLATED")
val <T> KClass<T>.getQualifiedName: String
    @JvmName("getJavaClass")
    get() = ((this as ClassBasedDeclarationContainer).jClass).enclosingClass?.kotlin?.qualifiedName
        ?: UUID.randomUUID().toString()

@Composable
inline fun <T> rememberState(crossinline producer: @DisallowComposableCalls () -> T) =
    remember { mutableStateOf(producer()) }

@Composable
inline fun <reified VM : BaseViewModel> hiltViewModelApp(
    navController: NavHostController,
    viewModelStoreOwner: ViewModelStoreOwner = checkNotNull(LocalViewModelStoreOwner.current) {
        "No ViewModelStoreOwner was provided via LocalViewModelStoreOwner"
    }
): VM {
    val viewModel = hiltViewModel<VM>(viewModelStoreOwner)
    LaunchedEffect(key1 = Unit, block = {
        viewModel.initNavController(navController)
    })
    return viewModel
}

fun Context.getFileRealPatch(documentUri: Uri): File {
    val inputStream = contentResolver?.openInputStream(documentUri)
//    val tika = Tika()
    val file: File
    inputStream.use { input ->
        val extension = getExtensionFromUri(this, documentUri)
        file = File(cacheDir, System.currentTimeMillis().toString() + ".${extension ?: "jpeg"}")
        FileOutputStream(file).use { output ->
            val buffer = ByteArray(4 * 1024)
            var read: Int = -1
            while (input?.read(buffer).also {
                    if (it != null) {
                        read = it
                    }
                } != -1) {
                output.write(buffer, 0, read)
            }
            output.flush()
        }
    }

    inputStream?.close()
    return file
}

fun getExtensionFromUri(context: Context, uri: Uri): String? {
    val cursor = context.contentResolver.query(uri, null, null, null, null)
    cursor?.use {
        val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (cursor.moveToFirst()) {
            val fileName = cursor.getString(nameIndex)
            val dotIndex = fileName.lastIndexOf('.')
            if (dotIndex >= 0) {
                cursor.close()
                return fileName.substring(dotIndex + 1)
            }
        }
    }
    cursor?.close()
    return null
}

//fun List<VideoData>.toMediaItems(): List<MediaItem> {
//    return map {
//        MediaItem.fromUri(it.mediaUri)
//    }
//}

fun List<MeetingPromo>.toMediaItems(): List<MediaItem> = map { MediaItem.fromUri(it.videoUrl) }

fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun Boolean.ifTrue(run: () -> Unit) = if (this) run() else Unit

@Composable
fun @receiver:StringRes Int.asString() = stringResource(this)

@Composable
fun @receiver:StringRes Int.asString(vararg formatArgs: Any) = stringResource(this, *formatArgs)

@Composable
fun @receiver:PluralsRes Int.asPlural(count: Int) = pluralStringResource(this, count, count)

@Composable
fun @receiver:DrawableRes Int.asPainter() = painterResource(this)