package ru.axas.heronic.screens.meeting.create.content

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import ru.axas.heronic.base.compose_items.TrimVideo

@Preview
@Composable
fun NewMeetingPromoScreen(
    onNext: (videoPath: String) -> Unit = {},
    onDismiss: () -> Unit = {}
) {
    TrimVideo(onNext = onNext, onDismiss = onDismiss)
}