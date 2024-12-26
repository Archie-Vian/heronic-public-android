package ru.axas.heronic.base.compose_items

import androidx.compose.animation.animateContentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.unit.dp
import ru.axas.heronic.base.extensions.rememberState
import kotlin.math.max

@Composable
fun AnimateExpandableFlowRow(
    isSensesExpanded: Boolean,
    content: @Composable () -> Unit
) {
    var firstRowHeight by rememberState { 0 }
    var totalHeight by rememberState { 0 }

    Layout(
        modifier = Modifier.animateContentSize(),
        content = { content() },
    ) { measurables, constraints ->

        val rowSpacing = 4.dp.roundToPx() // Отступ между строками
        val itemSpacing = 4.dp.roundToPx() // Отступ между элементами

        var rowWidth = 0
        var rowHeight = 0
        var totalHeightTmp = 0
        var firstRowHeightTmp = 0
        var currentRowHeight = 0
        val placeables = mutableListOf<Placeable>()
        val rowHeights = mutableListOf<Int>()

        measurables.forEach { measurable ->
            // Измеряем каждый элемент
            val placeable = measurable.measure(constraints)
            val itemWidth = placeable.width
            val itemHeight = placeable.height

            // Если текущий элемент не помещается в строке, переносим на следующую строку
            if (rowWidth + itemWidth > constraints.maxWidth) {
                // Завершаем текущую строку
                totalHeightTmp += rowHeight + rowSpacing
                rowHeights.add(rowHeight)

                // Если это первая строка, запоминаем её высоту
                if (firstRowHeightTmp == 0) {
                    firstRowHeightTmp = rowHeight
                }

                // Начинаем новую строку
                rowWidth = 0
                rowHeight = 0
            }

            // Добавляем ширину текущего элемента к ширине строки
            rowWidth += itemWidth + itemSpacing
            // Обновляем высоту текущей строки
            rowHeight = max(rowHeight, itemHeight)

            // Добавляем элемент в список для размещения
            placeables.add(placeable)
        }

        // Завершаем последнюю строку
        totalHeightTmp += rowHeight
        rowHeights.add(rowHeight)

        // Сохраняем высоты
        totalHeight = totalHeightTmp
        firstRowHeight = firstRowHeightTmp

        layout(
            constraints.maxWidth,
            if (isSensesExpanded) totalHeightTmp else firstRowHeightTmp
        ) {
            var xPosition = 0
            var yPosition = 0

            rowHeight = 0

            // Размещаем каждый элемент на экране
            placeables.forEachIndexed { index, placeable ->
                if (xPosition + placeable.width > constraints.maxWidth) {
                    // Если элемент не помещается, переносим его на новую строку
                    xPosition = 0
                    yPosition += rowHeights.removeFirst() + rowSpacing
                }

                // Размещаем элемент
                placeable.placeRelative(x = xPosition, y = yPosition)
                // Обновляем позицию для следующего элемента
                xPosition += placeable.width + itemSpacing
            }
        }
    }
}