package ru.axas.heronic.screens.idea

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ru.axas.heronic.R
import ru.axas.heronic.models.api.idea.IdeaPrinciple
import ru.axas.heronic.ui.theme.AppTheme

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun IdeaPrincipleItem(
    principle: IdeaPrinciple,
    onEdit: (IdeaPrinciple) -> Unit = {}
) {
    var isExpanded by remember { mutableStateOf(false) }
    val rotationAngle by animateFloatAsState(
        targetValue = if (isExpanded) 90f else 0f, label = ""
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = dimensionResource(R.dimen.default_padding))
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
                    onEdit(principle)
                }
            )
            // Анимация изменения высоты при раскрытии
            .animateContentSize()
            .padding(16.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween) {
            // Название принципа
            Text(
                text = principle.name,
                style = AppTheme.typography.titleSmall,
                color = AppTheme.colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Icon(
                painter = painterResource(id = R.drawable.ic_arrow),
                contentDescription = null,
                tint = if(isExpanded) {AppTheme.colors.textPrimary} else {AppTheme.colors.textSecondary},
                modifier = Modifier.size(24.dp).rotate(rotationAngle)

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
}