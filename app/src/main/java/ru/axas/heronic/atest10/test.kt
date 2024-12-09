package ru.axas.heronic.atest10

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.Fragment

@Preview
@Composable
fun HomeScreen() {
    Fragment()
    val logs = remember { mutableStateListOf<String>() }
    Column {
        Box(
            modifier = Modifier
                .size(300.dp)
                .background(Color.LightGray)
                .inputA(logs)
        ) {
            Text("A")
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .background(Color.Gray)
                    .align(Alignment.Center)
                    .inputB(logs)
            ) {
                Text("B")
            }
        }
        Text(
            text = logs.takeLast(12).joinToString("\n"),
            fontSize = 14.sp
        )
    }
}

fun Modifier.myClickable(onClick: () -> Unit): Modifier {
    return this.pointerInput(Unit) {
        awaitEachGesture {
            val firstDown = awaitFirstDown()
            firstDown.consume()
            val lastUp = waitForUpOrCancellation()
            lastUp?.consume()
            if (lastUp != null) onClick()
        }
    }
}

fun Modifier.inputB(logs: SnapshotStateList<String>): Modifier {
    return this.myClickable { logs.add("B click") }
}

fun Modifier.inputA(logs: SnapshotStateList<String>): Modifier {
    return this.myClickable { logs.add("A click") }
}