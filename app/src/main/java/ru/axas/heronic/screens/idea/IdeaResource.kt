package ru.axas.heronic.screens.idea

import android.annotation.SuppressLint
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.webkit.MimeTypeMap
import android.widget.Toast
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import ru.axas.heronic.R
import ru.axas.heronic.base.extensions.asString
import ru.axas.heronic.base.extensions.rememberState
import ru.axas.heronic.models.api.idea.IdeaResource
import ru.axas.heronic.screens.common.FileOrLinkBottomSheet
import ru.axas.heronic.ui.theme.AppTheme
import java.io.File

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun IdeaResourceItem(
    resource: IdeaResource,
    onEdit: (String, String) -> Unit = { _, _ -> },
    uploadResource: (Uri, String) -> Unit,
    token: String
) {
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showBottomSheet by rememberState { false }
    val context = LocalContext.current
    var isExpanded by remember { mutableStateOf(false) }
    val rotationAngle by animateFloatAsState(
        targetValue = if (isExpanded) 90f else 0f, label = ""
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(AppTheme.colors.backgroundSecondary)
            // Важно: combinedClickable позволяет обрабатывать и короткие, и длинные нажатия
            .combinedClickable(
                onClick = {
                    if (resource.mimeType.isNullOrBlank()) {
                        // Переключаем состояние "раскрыт / свернут"
                        isExpanded = !isExpanded
                    } else {
                        downloadFile(context = context, url = resource.link, resource.name, token)
                    }
                },
                onLongClick = {
                    // Запускаем логику редактирования (например, показываем диалог)
                    scope.launch {
                        sheetState.show()
                        showBottomSheet = true
                    }
                }
            )
            // Анимация изменения высоты при раскрытии
            .animateContentSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Название ресурса
            Text(
                modifier = Modifier.weight(1f),
                text = resource.name,
                style = AppTheme.typography.titleSmall,
                color = if (isExpanded) {
                    AppTheme.colors.pink100
                } else {
                    AppTheme.colors.textPrimary
                },
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            Row (modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.End) {
                getFileExtensionFromMimeType(resource.mimeType)?.let {
                    Text(
                        text = ".$it",
                        style = AppTheme.typography.bodyMedium,
                        color = if (isExpanded) {
                            AppTheme.colors.pink100
                        } else {
                            AppTheme.colors.textSecondary
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(8.dp))
                Icon(
                    painter = painterResource(id = R.drawable.ic_arrow),
                    contentDescription = null,
                    tint = if (isExpanded) {
                        AppTheme.colors.textPrimary
                    } else {
                        AppTheme.colors.textSecondary
                    },
                    modifier = Modifier
                        .size(24.dp)
                        .rotate(rotationAngle)

                )
            }
        }

        if (isExpanded) {
            // Описание показываем только если карточка раскрыта
            Spacer(modifier = Modifier.size(8.dp))
            Text(
                text = resource.link,
                style = AppTheme.typography.bodyLarge,
                color = AppTheme.colors.textSecondary
            )
        }
    }
    FileOrLinkBottomSheet(
        show = showBottomSheet,
        sheetState = sheetState,
        headerText = R.string.new_meeting_screen_edit_principle.asString(),
        placeholderTextFirst = R.string.profile_screen_input_new_status.asString(),
        placeholderTextSecond = R.string.profile_screen_input_new_status.asString(),
        uploadButtonText = R.string.idea_screen_upload_resource.asString(),
        doneButtonText = R.string.idea_screen_link_resource.asString(),
        onDismiss = {
            scope.launch {
                sheetState.hide()
                showBottomSheet = false
            }
        },
        onSave = { name, description ->
            onEdit(name, description)
        },
        currentContentFirst = resource.name,
        currentContentSecond = resource.link,
        uploadResource = { path ->
            uploadResource(path, resource.id)
            isExpanded = false
        }
    )
}

@SuppressLint("Range")
fun downloadFile(context: Context, url: String, fileName: String, token: String) {
    CoroutineScope(Dispatchers.IO).launch {
        try {
            val client = OkHttpClient()
            val request = Request.Builder()
                .url(url)
                .header("Authorization", token)
                .build()

            val response = client.newCall(request).execute()
            if (response.isSuccessful) {
                val file = File(
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                    fileName + getFileExtensionFromMimeType(response.header("Content-Type"))
                )
                file.outputStream().use { output ->
                    response.body.byteStream().copyTo(output)
                }

                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Файл успешно загружен: $fileName", Toast.LENGTH_SHORT)
                        .show()
                }
            } else {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Ошибка загрузки: ${response.code}", Toast.LENGTH_SHORT)
                        .show()
                }
            }
        } catch (e: Exception) {
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "Ошибка: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}

fun getFileExtensionFromMimeType(mimeType: String?): String? {
    return MimeTypeMap.getSingleton().getExtensionFromMimeType(mimeType)
}