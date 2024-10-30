package ru.axas.heronic.screens.meeting.new_.content

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import ru.axas.heronic.base.compose_items.TrimVideo

@Preview
@Composable
private fun MeetingPromoScreen(
    onNext: () -> Unit = {},
    onDismiss: () -> Unit = {}
) {
    TrimVideo(onNext = onNext, onDismiss = onDismiss)
}