package ru.axas.heronic.domain.use_case

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import ru.axas.heronic.data.api.idea.IdeaApi
import ru.axas.heronic.models.api.idea.Idea
import ru.axas.heronic.models.api.idea.IdeaContact
import ru.axas.heronic.models.api.idea.IdeaContactRequestBody
import ru.axas.heronic.models.api.idea.IdeaPrinciple
import ru.axas.heronic.models.api.idea.IdeaPrincipleRequestBody
import ru.axas.heronic.models.api.idea.IdeaRequestBody
import ru.axas.heronic.models.api.idea.IdeaResource
import ru.axas.heronic.models.api.idea.IdeaResourceRequestBody
import java.util.UUID
import javax.inject.Inject

class IdeaUseCase @Inject constructor(
    private val api: IdeaApi,
    @ApplicationContext private val context: Context
) {

    private val TAG = javaClass.simpleName

    suspend fun ideaDetails(
        id: String,
        startFlow: () -> Unit,
        messageFlow: (String) -> Unit,
        errorFlow: () -> Unit,
        successFlow: (Idea) -> Unit,
    ) {
        postRequest(
            tag = TAG,
            context = context,
            result = { api.getIdea(id) },
            startFlow = startFlow,
            messageFlow = messageFlow,
            errorFlow = errorFlow,
            successFlow = successFlow
        )
    }

    suspend fun createIdea(
        body: IdeaRequestBody,
        startFlow: () -> Unit,
        messageFlow: (String) -> Unit,
        errorFlow: () -> Unit,
        successFlow: (Idea) -> Unit,
    ) {
        postRequest(
            tag = TAG,
            context = context,
            result = { api.createIdea(body) },
            startFlow = startFlow,
            messageFlow = messageFlow,
            errorFlow = errorFlow,
            successFlow = successFlow
        )
    }

    suspend fun updateIdea(
        ideaId: String,
        body: IdeaRequestBody,
        startFlow: () -> Unit,
        messageFlow: (String) -> Unit,
        errorFlow: () -> Unit,
        successFlow: (Idea) -> Unit,
    ) {
        postRequest(
            tag = TAG,
            context = context,
            result = { api.updateIdea(ideaId, body) },
            startFlow = startFlow,
            messageFlow = messageFlow,
            errorFlow = errorFlow,
            successFlow = successFlow
        )
    }

    // ===============================
    //   Principles
    // ===============================

    suspend fun addPrinciple(
        ideaId: String,
        body: IdeaPrincipleRequestBody,
        startFlow: () -> Unit,
        messageFlow: (String) -> Unit,
        errorFlow: () -> Unit,
        successFlow: (IdeaPrinciple) -> Unit,
    ) {
        postRequest(
            tag = TAG,
            context = context,
            result = { api.addPrinciple(ideaId, body) },
            startFlow = startFlow,
            messageFlow = messageFlow,
            errorFlow = errorFlow,
            successFlow = successFlow
        )
    }

    suspend fun updatePrinciple(
        ideaId: String,
        principleId: UUID,
        body: IdeaPrincipleRequestBody,
        startFlow: () -> Unit,
        messageFlow: (String) -> Unit,
        errorFlow: () -> Unit,
        successFlow: (IdeaPrinciple) -> Unit,
    ) {
        postRequest(
            tag = TAG,
            context = context,
            result = { api.updatePrinciple(ideaId, principleId, body) },
            startFlow = startFlow,
            messageFlow = messageFlow,
            errorFlow = errorFlow,
            successFlow = successFlow
        )
    }

    suspend fun deletePrinciple(
        ideaId: String,
        principleId: UUID,
        startFlow: () -> Unit,
        messageFlow: (String) -> Unit,
        errorFlow: () -> Unit,
        successFlow: (Unit) -> Unit,
    ) {
        postRequest(
            tag = TAG,
            context = context,
            result = { api.removePrinciple(ideaId, principleId) },
            startFlow = startFlow,
            messageFlow = messageFlow,
            errorFlow = errorFlow,
            successFlow = successFlow
        )
    }

    // ===============================
    //   Resources
    // ===============================

    suspend fun addResource(
        ideaId: String,
        body: IdeaResourceRequestBody,
        startFlow: () -> Unit,
        messageFlow: (String) -> Unit,
        errorFlow: () -> Unit,
        successFlow: (IdeaResource) -> Unit,
    ) {
        postRequest(
            tag = TAG,
            context = context,
            result = { api.addResource(ideaId, body) },
            startFlow = startFlow,
            messageFlow = messageFlow,
            errorFlow = errorFlow,
            successFlow = successFlow
        )
    }

    suspend fun updateResource(
        ideaId: String,
        resourceId: UUID,
        body: IdeaResourceRequestBody,
        startFlow: () -> Unit,
        messageFlow: (String) -> Unit,
        errorFlow: () -> Unit,
        successFlow: (IdeaResource) -> Unit,
    ) {
        postRequest(
            tag = TAG,
            context = context,
            result = { api.updateResource(ideaId, resourceId, body) },
            startFlow = startFlow,
            messageFlow = messageFlow,
            errorFlow = errorFlow,
            successFlow = successFlow
        )
    }

    suspend fun deleteResource(
        ideaId: String,
        resourceId: UUID,
        startFlow: () -> Unit,
        messageFlow: (String) -> Unit,
        errorFlow: () -> Unit,
        successFlow: (Unit) -> Unit,
    ) {
        postRequest(
            tag = TAG,
            context = context,
            result = { api.removeResource(ideaId, resourceId) },
            startFlow = startFlow,
            messageFlow = messageFlow,
            errorFlow = errorFlow,
            successFlow = successFlow
        )
    }

    // ===============================
    //   Contacts
    // ===============================

    suspend fun addContact(
        ideaId: String,
        body: IdeaContactRequestBody,
        startFlow: () -> Unit,
        messageFlow: (String) -> Unit,
        errorFlow: () -> Unit,
        successFlow: (IdeaContact) -> Unit,
    ) {
        postRequest(
            tag = TAG,
            context = context,
            result = { api.addContact(ideaId, body) },
            startFlow = startFlow,
            messageFlow = messageFlow,
            errorFlow = errorFlow,
            successFlow = successFlow
        )
    }

    suspend fun updateContact(
        ideaId: String,
        userId: UUID,
        body: IdeaContactRequestBody,
        startFlow: () -> Unit,
        messageFlow: (String) -> Unit,
        errorFlow: () -> Unit,
        successFlow: (IdeaContact) -> Unit,
    ) {
        postRequest(
            tag = TAG,
            context = context,
            result = { api.updateContact(ideaId, userId, body) },
            startFlow = startFlow,
            messageFlow = messageFlow,
            errorFlow = errorFlow,
            successFlow = successFlow
        )
    }

    suspend fun deleteContact(
        ideaId: String,
        userId: UUID,
        startFlow: () -> Unit,
        messageFlow: (String) -> Unit,
        errorFlow: () -> Unit,
        successFlow: (Unit) -> Unit,
    ) {
        postRequest(
            tag = TAG,
            context = context,
            result = { api.removeContact(ideaId, userId) },
            startFlow = startFlow,
            messageFlow = messageFlow,
            errorFlow = errorFlow,
            successFlow = successFlow
        )
    }

}