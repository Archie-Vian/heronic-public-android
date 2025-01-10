package ru.axas.heronic.base.extensions

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.annotation.DrawableRes
import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisallowComposableCalls
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.IntOffset
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.media3.common.MediaItem
import androidx.navigation.NavHostController
import ru.axas.heronic.base.utils.viewmodel.BaseViewModel
import ru.axas.heronic.models.api.Meeting
import ru.axas.heronic.models.ui.NextDirection
import ru.axas.heronic.screens.meeting.detail.MeetingViewModel
import ru.axas.heronic.screens.profile.detail.ProfileViewModel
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
    owner: ViewModelStoreOwner = checkNotNull(LocalViewModelStoreOwner.current) {
        "No ViewModelStoreOwner was provided via LocalViewModelStoreOwner"
    },
) = hiltViewModel<VM>(owner)

@Composable
fun hiltViewModelProfile(
    userId: String,
    owner: ViewModelStoreOwner = checkNotNull(LocalViewModelStoreOwner.current) {
        "No ViewModelStoreOwner was provided via LocalViewModelStoreOwner"
    },
) = hiltViewModel<ProfileViewModel, ProfileViewModel.Factory>(owner) { factory ->
    factory.create(userId)
}

@Composable
fun hiltViewModelMeeting(
    meetingId: String,
    owner: ViewModelStoreOwner = checkNotNull(LocalViewModelStoreOwner.current) {
        "No ViewModelStoreOwner was provided via LocalViewModelStoreOwner"
    },
) = hiltViewModel<MeetingViewModel, MeetingViewModel.Factory>(owner) { factory ->
    factory.create(meetingId)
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

//fun List<MeetingPromo>.toMediaItems(): List<MediaItem> = map { MediaItem.fromUri(it.videoUrl) }
fun List<Meeting>.toMediaItems(): List<MediaItem> = map { MediaItem.fromUri(it.promoUrl) }

fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
fun @receiver:StringRes Int.asString() = stringResource(this)

@Composable
fun @receiver:StringRes Int.asString(vararg formatArgs: Any) = stringResource(this, *formatArgs)

@Composable
fun @receiver:PluralsRes Int.asPlural(count: Int): String {
    return if (count == 0) {
        ""
    } else {
        pluralStringResource(this, count, count)
    }
}

@Composable
fun @receiver:DrawableRes Int.asPainter() = painterResource(this)

@Composable
fun @receiver:DrawableRes Int.asVector() = ImageVector.vectorResource(this)

/**
 * slideInTransition и slideOutTransition - функции, имитирующие поведение
 * входа и выхода composable как при анимации экранов в навигации
 *
 * NextDirection - направление навигации (RIGHT - вперёд, LEFT - назад)
 */
@Composable
fun slideInTransition(
    nextDirection: NextDirection = NextDirection.RIGHT,
    animationSpec: FiniteAnimationSpec<IntOffset> = tween(300),
    initialOffsetX: (fullWidth: Int) -> Int = {
        when (nextDirection) {
            NextDirection.RIGHT -> it
            NextDirection.LEFT -> -it
        }
    }
) = slideInHorizontally(animationSpec, initialOffsetX)

@Composable
fun slideOutTransition(
    nextDirection: NextDirection = NextDirection.RIGHT,
    animationSpec: FiniteAnimationSpec<IntOffset> = tween(300),
    targetOffsetX: (fullWidth: Int) -> Int = {
        when (nextDirection) {
            NextDirection.RIGHT -> -it
            NextDirection.LEFT -> it
        }
    }
) = slideOutHorizontally(animationSpec, targetOffsetX)

/**
 * Проверка жизненного цикла экрана в navController, чтобы корректно сделать, например, popBackStack
 */
fun NavHostController.checkLifecycleResumed(action: () -> Unit) {
    if (this.currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED) {
        action()
    }
}

/**
 * Show a share sheet for a post
 *
 * @param post to share
 * @param context Android context to show the share sheet in
 */
fun shareData(
    title: String = "Заголовок",
    text: String = "Описание",
    context: Context
) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
//        putExtra(Intent.EXTRA_TITLE, title)
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(
        Intent.createChooser(
            intent,
            "Share title"
        )
    )
}