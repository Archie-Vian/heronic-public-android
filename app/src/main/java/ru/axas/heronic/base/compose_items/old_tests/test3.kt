package ru.axas.heronic.base.compose_items.old_tests

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlin.random.Random

@Composable
fun FlowRow(
    modifier: Modifier = Modifier,
    maxLines: Int = Int.MAX_VALUE, // Максимальное количество строк
    isExpanded: Boolean,           // Управление состоянием сворачивания/разворачивания
    content: @Composable () -> Unit
) {
    var currentMaxLines by remember { mutableStateOf(maxLines) }

    // Анимация для количества строк
    val animatedMaxLines by animateIntAsState(
        targetValue = if (isExpanded) Int.MAX_VALUE else maxLines,
        finishedListener = { newValue ->
            if (newValue == Int.MAX_VALUE) {
                currentMaxLines = Int.MAX_VALUE // После завершения анимации показываем все строки
            }
        }, label = ""
    )

    // Анимация изменения размеров контента
    Layout(
        modifier = modifier.animateContentSize(), // Анимация изменения размеров
        content = content,
        measurePolicy = { measurables, constraints ->

            val placeables = measurables.map { it.measure(constraints) }

            val groupedPlaceables = mutableListOf<List<Placeable>>()
            var currentRow = mutableListOf<Placeable>()
            var currentRowWidth = 0
            var totalHeight = 0
            var lineCount = 0

            // Группировка элементов по строкам
            placeables.forEach { placeable ->
                if (currentRowWidth + placeable.width > constraints.maxWidth) {
                    // Начинаем новую строку
                    groupedPlaceables.add(currentRow)
                    totalHeight += currentRow.maxOf { it.height }
                    lineCount++

                    // Если превышено количество строк — прекращаем добавление
                    if (lineCount >= animatedMaxLines) {
                        return@forEach
                    }

                    // Начинаем новую строку с текущего элемента
                    currentRow = mutableListOf(placeable)
                    currentRowWidth = placeable.width
                } else {
                    // Продолжаем текущую строку
                    currentRow.add(placeable)
                    currentRowWidth += placeable.width
                }
            }

            if (currentRow.isNotEmpty()) {
                groupedPlaceables.add(currentRow)
                totalHeight += currentRow.maxOf { it.height }
            }

            // Устанавливаем размеры контейнера по ограничениям
            layout(
                width = constraints.maxWidth,
                height = totalHeight
            ) {
                var yPosition = 0
                groupedPlaceables.forEach { row ->
                    var xPosition = 0
                    row.forEach { placeable ->
                        placeable.place(x = xPosition, y = yPosition)
                        xPosition += placeable.width
                    }
                    yPosition += row.maxOf { it.height }
                }
            }
        }
    )
}

@Preview
@Composable
private fun Test() {
    var isExpanded by remember { mutableStateOf(true) }
    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
        Button(
            shape = RectangleShape,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            onClick = {
                isExpanded = !isExpanded
            }
        ) {
            Text("Нажать")
        }
        FlowRow(isExpanded = isExpanded) {
            repeat(10) {
                Box(
                    modifier = Modifier
                        .width(Random.nextInt(50, 200).dp)
                        .height(100.dp)
                        .background(Color(Random.nextLong(0xFFFFFFFF)))
                )
            }
        }
    }
}