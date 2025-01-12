package ru.axas.heronic.screens.common

import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import ru.axas.heronic.R
import ru.axas.heronic.base.compose_items.ButtonApp
import ru.axas.heronic.base.compose_items.OutlinedTextFieldApp
import ru.axas.heronic.ui.theme.AppTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BottomSheet(
    modifier: Modifier = Modifier,
    sheetState: SheetState,
    headerText: String,
    placeholderText: String,
    doneButtonText: String,
    currentContent: String,
    show: Boolean,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    if (!show) return

    var newStatus by remember { mutableStateOf(TextFieldValue(currentContent)) }

    ModalBottomSheet(
        modifier = modifier,
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = AppTheme.colors.backgroundPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.5f)
                .padding(horizontal = dimensionResource(R.dimen.default_padding))
                .background(AppTheme.colors.backgroundPrimary),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = dimensionResource(R.dimen.default_padding)),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = headerText,
                    style = AppTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,
                    color = AppTheme.colors.textPrimary
                )

                Icon(
                    modifier = Modifier.clickable {
                        onDismiss()
                    },
                    painter = painterResource(R.drawable.ic_cross),
                    contentDescription = "",
                    tint = AppTheme.colors.textPrimary
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(top = 8.dp),
                color = AppTheme.colors.backgroundSecondary
            )

            OutlinedTextFieldApp(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                value = newStatus,
                isEnabledBorder = false,
                onValueChange = { newStatus = it },
                alignmentText = Alignment.Top,
                alignmentTrailingIcon = Alignment.TopEnd,
                containerColor = AppTheme.colors.backgroundPrimary,
                isPlaceholderCollapse = false,
                paddingHorizontalForeText = 0.dp,
                placeholder = {
                    Text(
                        text = placeholderText,
                        color = AppTheme.colors.textSecondary
                    )
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                keyboardActions = KeyboardActions.Default
            )

            ButtonApp(
                text = doneButtonText,
                onClick = {
                    onSave(newStatus.text)
                    onDismiss()
                },
                contentColor = AppTheme.colors.onPink100,
                backgroundColor = AppTheme.colors.pink100,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .fillMaxWidth()
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TwoFieldBottomSheet(
    modifier: Modifier = Modifier,
    sheetState: SheetState,
    headerText: String,
    placeholderTextFirst: String,
    placeholderTextSecond: String,
    doneButtonText: String,
    currentContentFirst: String,
    currentContentSecond: String,
    show: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    if (!show) return

    var newFirstValue by remember { mutableStateOf(TextFieldValue(currentContentFirst)) }
    var newSecondValue by remember { mutableStateOf(TextFieldValue(currentContentSecond)) }

    ModalBottomSheet(
        modifier = modifier,
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = AppTheme.colors.backgroundPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.5f)
                .padding(horizontal = dimensionResource(R.dimen.default_padding))
                .background(AppTheme.colors.backgroundPrimary),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = dimensionResource(R.dimen.default_padding)),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = headerText,
                    style = AppTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,
                    color = AppTheme.colors.textPrimary
                )

                Icon(
                    modifier = Modifier.clickable {
                        onDismiss()
                    },
                    painter = painterResource(R.drawable.ic_cross),
                    contentDescription = "",
                    tint = AppTheme.colors.textPrimary
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(top = 8.dp),
                color = AppTheme.colors.backgroundSecondary
            )

            OutlinedTextFieldApp(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                value = newFirstValue,
                isEnabledBorder = false,
                onValueChange = { newFirstValue = it },
                alignmentText = Alignment.Top,
                alignmentTrailingIcon = Alignment.TopEnd,
                singleLine = true,
                containerColor = AppTheme.colors.backgroundPrimary,
                textStyle = AppTheme.typography.titleMedium,
                isPlaceholderCollapse = false,
                paddingHorizontalForeText = 0.dp,
                placeholder = {
                    Text(
                        text = placeholderTextFirst,
                        color = AppTheme.colors.textSecondary
                    )
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                keyboardActions = KeyboardActions.Default
            )

            OutlinedTextFieldApp(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(5f),
                value = newSecondValue,
                isEnabledBorder = false,
                onValueChange = { newSecondValue = it },
                alignmentText = Alignment.Top,
                alignmentTrailingIcon = Alignment.TopEnd,
                containerColor = AppTheme.colors.backgroundPrimary,
                isPlaceholderCollapse = false,
                paddingHorizontalForeText = 0.dp,
                placeholder = {
                    Text(
                        text = placeholderTextSecond,
                        color = AppTheme.colors.textSecondary
                    )
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                keyboardActions = KeyboardActions.Default
            )

            ButtonApp(
                text = doneButtonText,
                onClick = {
                    onSave(newFirstValue.text, newSecondValue.text)
                    onDismiss()
                },
                contentColor = AppTheme.colors.onPink100,
                backgroundColor = AppTheme.colors.pink100,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .fillMaxWidth()
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FileOrLinkBottomSheet(
    modifier: Modifier = Modifier,
    sheetState: SheetState,
    headerText: String,
    placeholderTextFirst: String,
    placeholderTextSecond: String,
    doneButtonText: String,
    currentContentFirst: String,
    currentContentSecond: String,
    show: Boolean,
    uploadResource: (Uri) -> Unit,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    if (!show) return

    var newFirstValue by remember { mutableStateOf(TextFieldValue(currentContentFirst)) }
    var newSecondValue by remember { mutableStateOf(TextFieldValue(currentContentSecond)) }
    val pickFileLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let {
                // Обработка и загрузка файла
                    CoroutineScope(Dispatchers.IO).launch {
                        uploadResource(it)
                }
            }
        }

    ModalBottomSheet(
        modifier = modifier,
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = AppTheme.colors.backgroundPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.5f)
                .padding(horizontal = dimensionResource(R.dimen.default_padding))
                .background(AppTheme.colors.backgroundPrimary),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = dimensionResource(R.dimen.default_padding)),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = headerText,
                    style = AppTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,
                    color = AppTheme.colors.textPrimary
                )

                Icon(
                    modifier = Modifier.clickable {
                        onDismiss()
                    },
                    painter = painterResource(R.drawable.ic_cross),
                    contentDescription = "",
                    tint = AppTheme.colors.textPrimary
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(top = 8.dp),
                color = AppTheme.colors.backgroundSecondary
            )

            OutlinedTextFieldApp(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                value = newFirstValue,
                isEnabledBorder = false,
                onValueChange = { newFirstValue = it },
                alignmentText = Alignment.Top,
                alignmentTrailingIcon = Alignment.TopEnd,
                singleLine = true,
                containerColor = AppTheme.colors.backgroundPrimary,
                textStyle = AppTheme.typography.titleMedium,
                isPlaceholderCollapse = false,
                paddingHorizontalForeText = 0.dp,
                placeholder = {
                    Text(
                        text = placeholderTextFirst,
                        color = AppTheme.colors.textSecondary
                    )
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                keyboardActions = KeyboardActions.Default
            )

            OutlinedTextFieldApp(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(5f),
                value = newSecondValue,
                isEnabledBorder = false,
                onValueChange = { newSecondValue = it },
                alignmentText = Alignment.Top,
                alignmentTrailingIcon = Alignment.TopEnd,
                containerColor = AppTheme.colors.backgroundPrimary,
                isPlaceholderCollapse = false,
                paddingHorizontalForeText = 0.dp,
                placeholder = {
                    Text(
                        text = placeholderTextSecond,
                        color = AppTheme.colors.textSecondary
                    )
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                keyboardActions = KeyboardActions.Default
            )

            ButtonApp(
                text = doneButtonText,
                onClick = {
                    pickFileLauncher.launch("*/*")
                },
                contentColor = AppTheme.colors.onPink100,
                backgroundColor = AppTheme.colors.pink100,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .fillMaxWidth()
            )

            ButtonApp(
                text = doneButtonText,
                onClick = {
                    onSave(newFirstValue.text, newSecondValue.text)
                    onDismiss()
                },
                contentColor = AppTheme.colors.onPink100,
                backgroundColor = AppTheme.colors.pink100,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .fillMaxWidth()
            )
        }
    }
}

private fun getPathFromUri(context: Context, uri: Uri): String? {
    val filePathColumn = arrayOf(MediaStore.Files.FileColumns.DATA)
    val cursor = context.contentResolver.query(uri, filePathColumn, null, null, null)
    return cursor?.use {
        if (it.moveToFirst()) {
            val columnIndex = it.getColumnIndexOrThrow(filePathColumn[0])
            it.getString(columnIndex)
        } else null
    }
}