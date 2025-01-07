package ru.axas.heronic.models.api.idea

import ru.axas.heronic.models.api.ContactUser
import ru.axas.heronic.models.ui.SenseTag
import java.util.UUID

data class Idea(
    val code: String,
    val name: String,
    val description: String,
    val principles: List<IdeaPrinciple>,
    val resources: List<IdeaResource>,
    val contacts: List<IdeaContact>,
    val senses: List<SenseTag>,
    val coverId: String?
)

data class IdeaPrinciple(
    val id: UUID? = null,
    val name: String,
    val description: String,
    val position: Int
)

data class IdeaResource(
    val id: UUID,
    val name: String,
    val link: String,
    val mimeType: String,
    val position: Int
)

data class IdeaContact(
    val user: ContactUser,
    val title: String,
    val position: Int
)