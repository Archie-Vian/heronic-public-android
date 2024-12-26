package ru.axas.heronic.models.ui

import ru.axas.heronic.models.api.Participant
import ru.axas.heronic.models.api.sense.Sense

data class MeetingModelUi(
    val id: String,
    val name: String,
    val description: String,
    val author: Participant,
    val currentParticipants: Int,
    val maxParticipants: Int,
    val contactParticipants: Int,
    val isValidated: Boolean,
    val isContribution: Boolean,
    val senseTags: List<Sense>,
    val coverUrl: String,
    val promoUrl: String,
    val startDate: String,
    val avatarPreviewUrls: List<String>
)
