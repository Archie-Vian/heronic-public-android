package ru.axas.heronic.domain.use_case

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import ru.axas.heronic.base.extensions.errorBodyParsing
import ru.axas.heronic.data.api.notification.NotificationApi
import ru.axas.heronic.domain.network.NetworkState
import ru.axas.heronic.models.api.Notification.Info
import ru.axas.heronic.models.api.Notification.Invite
import javax.inject.Inject

class NotificationUseCase @Inject constructor(
    private val api: NotificationApi,
    @ApplicationContext private val context: Context
) {
    private val TAG = javaClass.simpleName

//    @Deprecated("не надо")
//    suspend fun getNotifications(
//        page: Int? = null,
//        listStatus: (hasNext: Boolean?, total: Int?) -> Unit
//    ): List<Info> {
//        val response = api.getNotifications(
//            page = page
//        ).body() ?: return emptyList()
//
//        listStatus.invoke(
//            response.meta?.paginator?.hasNext,
//            response.meta?.paginator?.total
//        )
//
//        return response.data ?: emptyList()
//    }

//    suspend fun getNotifications(
//        startFlow: () -> Unit,
//        messageFlow: (String) -> Unit,
//        errorFlow: () -> Unit,
//        successFlow: (List<Info>) -> Unit,
//    ) {
//        getRequest(
//            tag = TAG,
//            context = context,
//            result = api::getNotifications,
//            startFlow = startFlow,
//            messageFlow = messageFlow,
//            errorFlow = errorFlow,
//            successFlow = successFlow
//        )
//    }

//    suspend fun getInvites(
//        startFlow: () -> Unit,
//        messageFlow: (String) -> Unit,
//        errorFlow: () -> Unit,
//        successFlow: (List<Invite>) -> Unit,
//    ) {
//        getRequest(
//            tag = TAG,
//            context = context,
//            result = api::getInvites,
//            startFlow = startFlow,
//            messageFlow = messageFlow,
//            errorFlow = errorFlow,
//            successFlow = successFlow
//        )
//    }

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
        inviteId: String
    ): NetworkState = runCatching {
        api.dismissInvite(inviteId)
    }.mapCatching { response ->
        if (response.isSuccessful) {
            NetworkState.Success(response.body()?.data)
        } else {
            NetworkState.ServerError(
                response.errorBodyParsing()?.description ?: ""
            )
        }
    }.getOrElse(NetworkState::Error)

    suspend fun acceptInvite(
        inviteId: String
    ): NetworkState = runCatching {
        api.acceptInvite(inviteId)
    }.mapCatching { response ->
        if (response.isSuccessful) {
            NetworkState.Success(response.body()?.data)
        } else {
            NetworkState.ServerError(
                response.errorBodyParsing()?.description ?: ""
            )
        }
    }.getOrElse(NetworkState::Error)

//    suspend fun dismissInvite(
//        inviteId: String,
//        startFlow: () -> Unit,
//        messageFlow: (String) -> Unit,
//        errorFlow: () -> Unit,
//        successFlow: () -> Unit,
//    ) {
//        patchRequest(
//            tag = TAG,
//            context = context,
//            result = { api.dismissInvite(inviteId) },
//            startFlow = startFlow,
//            messageFlow = messageFlow,
//            errorFlow = errorFlow,
//            successFlow = successFlow
//        )
//    }

//    suspend fun acceptInvite(
//        inviteId: String,
//        startFlow: () -> Unit,
//        messageFlow: (String) -> Unit,
//        errorFlow: () -> Unit,
//        successFlow: () -> Unit,
//    ) {
//        patchRequest(
//            tag = TAG,
//            context = context,
//            result = { api.acceptInvite(inviteId) },
//            startFlow = startFlow,
//            messageFlow = messageFlow,
//            errorFlow = errorFlow,
//            successFlow = successFlow
//        )
//    }
}