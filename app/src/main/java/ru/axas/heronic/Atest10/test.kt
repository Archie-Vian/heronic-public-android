package ru.axas.heronic.Atest10

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Preview
@Composable
private fun Test10() {
    Column {
        Text(
            modifier = Modifier.blur(3.dp).blur(3f.dp),
            text = "blur",
            fontSize = 30.sp,
        )
        Text(
            text = "graphicsLayer",
            fontSize = 30.sp,
            modifier = Modifier.graphicsLayer {
                renderEffect = BlurEffect(6f, 6f)
            }
        )
    }
}