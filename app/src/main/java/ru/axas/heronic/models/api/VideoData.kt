package ru.axas.heronic.models.api

data class VideoData(
    val id: String,
    val mediaUri: String,
    val previewImageUri: String,
    val aspectRatio: Float? = null
)

data class MeetingPromo(
    val id: String,
    val videoUrl: String,
    val videoPreviewUrl: String? = null
)