package ru.axas.heronic.models.api.idea

data class IdeaRequestBody (
    val name: String,
    val description: String,
    val senseTags: List<String>
)

data class IdeaPrincipleRequestBody(
    val name: String,
    val description: String,
    val position: Int
)

data class IdeaResourceRequestBody(
    val name: String,
    val link: String,
    val mimeType: String?,
    val position: Int
)

data class IdeaContactRequestBody(
    val userId: String,
    val title: String,
    val position: Int
)