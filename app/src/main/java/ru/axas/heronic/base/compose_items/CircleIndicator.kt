package ru.axas.heronic.base.compose_items

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import ru.axas.heronic.ui.theme.AppTheme

@Preview
@Composable
fun CircleIndicator(
    modifier: Modifier = Modifier,
    color: Color = AppTheme.colors.pink100,
    strokeWidth: Dp = ProgressIndicatorDefaults.CircularStrokeWidth,
    backgroundColor: Color = Color.Transparent,
    strokeCap: StrokeCap = ProgressIndicatorDefaults.CircularIndeterminateStrokeCap,
) {
    CircularProgressIndicator(
        modifier = modifier,
        color = color,
        strokeWidth = strokeWidth,
        trackColor = backgroundColor,
        strokeCap = strokeCap
    )
}

@Composable
fun CircleIndicatorForeground(
    modifier: Modifier = Modifier,
    color: Color = AppTheme.colors.pink100,
    strokeWidth: Dp = ProgressIndicatorDefaults.CircularStrokeWidth,
    backgroundColor: Color = Color.Transparent,
    strokeCap: StrokeCap = ProgressIndicatorDefaults.CircularIndeterminateStrokeCap,
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircleIndicator(
            color = color,
            strokeWidth = strokeWidth,
            backgroundColor = backgroundColor,
            strokeCap = strokeCap
        )
    }
}