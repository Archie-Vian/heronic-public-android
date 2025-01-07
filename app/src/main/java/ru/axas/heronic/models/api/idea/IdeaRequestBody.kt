package ru.axas.heronic.models.api.idea

import ru.axas.heronic.models.ui.SenseTag
import java.util.UUID

data class IdeaRequestBody (
    val name: String,
    val description: String,
    val senses: List<SenseTag>,
    val coverId: String?,
)

data class IdeaPrincipleRequestBody(
    val name: String,
    val description: String,
    val position: Int
)

data class IdeaResourceRequestBody(
    val name: String,
    val link: String,
    val mimeType: String,
    val position: Int
)

data class IdeaContactRequestBody(
    val userId: UUID,
    val title: String,
    val position: Int
)