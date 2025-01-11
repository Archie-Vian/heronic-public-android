package ru.axas.heronic.screens.idea

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import ru.axas.heronic.R
import ru.axas.heronic.base.extensions.asString
import ru.axas.heronic.base.extensions.rememberState
import ru.axas.heronic.models.api.idea.IdeaPrinciple
import ru.axas.heronic.screens.common.TwoFieldBottomSheet
import ru.axas.heronic.ui.theme.AppTheme

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun IdeaPrincipleItem(
    principle: IdeaPrinciple,
    onEdit: (String, String) -> Unit = { _, _ ->}
) {
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showBottomSheet by rememberState { false }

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
                    // Переключаем состояние "раскрыт / свернут"
                    isExpanded = !isExpanded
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
            // Название принципа
            Text(
                modifier = Modifier.weight(1f),
                text = principle.name,
                style = AppTheme.typography.titleSmall,
                color = if (isExpanded) {
                    AppTheme.colors.pink100
                } else {
                    AppTheme.colors.textPrimary
                },
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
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

        if (isExpanded) {
            // Описание показываем только если карточка раскрыта
            Spacer(modifier = Modifier.size(8.dp))
            Text(
                text = principle.description,
                style = AppTheme.typography.bodyLarge,
                color = AppTheme.colors.textSecondary
            )
        }
    }
    TwoFieldBottomSheet(
        show = showBottomSheet,
        sheetState = sheetState,
        headerText = R.string.new_meeting_screen_edit_principle.asString(),
        placeholderTextFirst = R.string.profile_screen_input_new_status.asString(),
        placeholderTextSecond = R.string.profile_screen_input_new_status.asString(),
        doneButtonText = R.string.profile_screen_done_status.asString(),
        onDismiss = {
            scope.launch {
                sheetState.hide()
                showBottomSheet = false
            }
        },
        onSave = {name, description ->
            onEdit(name, description)
        },
        currentContentFirst = principle.name,
        currentContentSecond = principle.description
    )
}


@Composable
fun <T> DismissibleItem(
    item: T,
    onDelete: (T) -> Unit,
    content: @Composable () -> Unit,
) {
    val swipeState = rememberSwipeToDismissBoxState(
        // Настраиваем порог свайпа
        positionalThreshold = { totalDistance ->
            totalDistance * 0.7f // Требуется свайпнуть на 70% ширины элемента
        }
    )
    SwipeToDismissBox(
        state = swipeState,
        modifier = Modifier.padding(vertical = 4.dp),
        enableDismissFromStartToEnd = true, // Разрешаем свайп слева-направо
        enableDismissFromEndToStart = false, // Разрешаем свайп справа-налево
        backgroundContent = {
            // Фон при свайпе
            val direction = swipeState.dismissDirection
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        if (direction == SwipeToDismissBoxValue.StartToEnd) AppTheme.colors.pink100
                        else if (direction == SwipeToDismissBoxValue.EndToStart) AppTheme.colors.pink100
                        else Color.Transparent
                    )
                    .padding(dimensionResource(R.dimen.default_padding) * 2),
                contentAlignment = Alignment.CenterStart
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_trashcan),
                    contentDescription = "",
                    tint = AppTheme.colors.onPink100
                )
            }
        },
        content = {
            content.invoke()
        }
    )

    // Следим за состоянием через dismissDirection
    LaunchedEffect(swipeState.currentValue) {
        if (swipeState.currentValue == SwipeToDismissBoxValue.StartToEnd ||
            swipeState.currentValue == SwipeToDismissBoxValue.EndToStart
        ) {
            // Если элемент был свайпнут, удаляем его
            onDelete(item)
        }
    }
}