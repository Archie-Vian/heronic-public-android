package ru.axas.heronic.domain.use_case

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import ru.axas.heronic.data.api.notification.NotificationApi
import ru.axas.heronic.models.api.Notification.NotificationInfo
import ru.axas.heronic.models.api.Notification.NotificationInvite
import javax.inject.Inject

class UseCaseNotification @Inject constructor(
    private val api: NotificationApi,
    @ApplicationContext private val context: Context
) {
    private val TAG = javaClass.simpleName

    suspend fun getNotifications(
        startFlow: () -> Unit,
        messageFlow: (String) -> Unit,
        errorFlow: () -> Unit,
        successFlow: (List<NotificationInfo>) -> Unit,
    ) {
        getRequest(
            tag = TAG,
            context = context,
            result = api::getNotifications,
            startFlow = startFlow,
            messageFlow = messageFlow,
            errorFlow = errorFlow,
            successFlow = successFlow
        )
    }

    suspend fun getInvites(
        startFlow: () -> Unit,
        messageFlow: (String) -> Unit,
        errorFlow: () -> Unit,
        successFlow: (List<NotificationInvite>) -> Unit,
    ) {
        getRequest(
            tag = TAG,
            context = context,
            result = api::getInvites,
            startFlow = startFlow,
            messageFlow = messageFlow,
            errorFlow = errorFlow,
            successFlow = successFlow
        )
    }

    suspend fun dismissNotification(
        notificationId: String,
        startFlow: () -> Unit,
        messageFlow: (String) -> Unit,
        errorFlow: () -> Unit,
        successFlow: () -> Unit,
    ) {
        patchRequest(
            tag = TAG,
            context = context,
            result = { api.dismissNotification(notificationId) },
            startFlow = startFlow,
            messageFlow = messageFlow,
            errorFlow = errorFlow,
            successFlow = successFlow
        )
    }

    suspend fun dismissInvite(
        inviteId: String,
        startFlow: () -> Unit,
        messageFlow: (String) -> Unit,
        errorFlow: () -> Unit,
        successFlow: () -> Unit,
    ) {
        patchRequest(
            tag = TAG,
            context = context,
            result = { api.dismissInvite(inviteId) },
            startFlow = startFlow,
            messageFlow = messageFlow,
            errorFlow = errorFlow,
            successFlow = successFlow
        )
    }

    suspend fun acceptInvite(
        inviteId: String,
        startFlow: () -> Unit,
        messageFlow: (String) -> Unit,
        errorFlow: () -> Unit,
        successFlow: () -> Unit,
    ) {
        patchRequest(
            tag = TAG,
            context = context,
            result = { api.acceptInvite(inviteId) },
            startFlow = startFlow,
            messageFlow = messageFlow,
            errorFlow = errorFlow,
            successFlow = successFlow
        )
    }
}