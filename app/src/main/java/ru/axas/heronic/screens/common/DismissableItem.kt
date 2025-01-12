package ru.axas.heronic.screens.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import ru.axas.heronic.R
import ru.axas.heronic.ui.theme.AppTheme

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
                    .padding(horizontal = dimensionResource(R.dimen.default_padding) * 2),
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