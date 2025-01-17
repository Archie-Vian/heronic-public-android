package ru.axas.heronic.screens.main_home.notification

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingSource
import androidx.paging.PagingState
import androidx.paging.cachedIn
import androidx.paging.compose.collectAsLazyPagingItems
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import ru.axas.heronic.base.utils.viewmodel.BaseViewModel
import ru.axas.heronic.data.api.notification.NotificationApi
import ru.axas.heronic.data.local.DataStorePrefs
import ru.axas.heronic.domain.network.NetworkState
import ru.axas.heronic.domain.use_case.NotificationUseCase
import ru.axas.heronic.models.api.Notification.Info
import ru.axas.heronic.models.api.Notification.Invite
import ru.axas.heronic.models.local.gDLoaderStart
import ru.axas.heronic.models.local.gDLoaderStop
import ru.axas.heronic.models.local.gDMessage
import javax.inject.Inject

data class NotificationScreenState(
    val notifications: List<Info> = emptyList(),
    val invites: List<Invite> = emptyList(),
    val token: String = ""
)

@HiltViewModel
class NotificationViewModel @Inject constructor(
    private val notificationUseCase: NotificationUseCase,
    private val notificationApi: NotificationApi,
    prefs: DataStorePrefs
) : BaseViewModel() {

    private var _viewState = MutableStateFlow(
        NotificationScreenState(
            token = prefs.TokenData().getToken() ?: ""
        )
    )
    val viewState = _viewState.asStateFlow()

    private var refresh: () -> Unit = {}

    val removedInvites = mutableListOf<String>()

    val removedNotifications = mutableListOf<String>()

    private val invitesFlow =
        Pager(PagingConfig(pageSize = 20, enablePlaceholders = true)) {
            object : PagingSource<Int, Invite>() {
                override val keyReuseSupported = true

                override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Invite> {
                    val pageCurrent = params.key ?: 0
                    delay(1000)
                    return runCatching {
                        notificationApi.getInvites(
                            page = pageCurrent
                        )
                    }.mapCatching { response ->
                        if (response.isSuccessful) {
                            val faqList = response.body()?.data as List<Invite>
                            val nextKey =
                                response.body()?.meta?.paginator?.hasNext?.let { hasNext ->
                                    if (hasNext) pageCurrent + 1 else null
                                }
                            val prevKey = if (pageCurrent == 0) null else pageCurrent - 1
                            LoadResult.Page(faqList, prevKey, nextKey)
                        } else {
                            LoadResult.Error(HttpException(response))
                        }
                    }.getOrElse { LoadResult.Error(it) }
                }

                override fun getRefreshKey(state: PagingState<Int, Invite>): Int {
                    return state.anchorPosition?.let { anchorPosition ->
                        state.closestPageToPosition(anchorPosition)?.prevKey ?: 0
                    } ?: 0
                }
            }
        }.flow.cachedIn(viewModelScope)

    private val notificationsFlow =
        Pager(PagingConfig(pageSize = 20, enablePlaceholders = true)) {
            object : PagingSource<Int, Info>() {
                override val keyReuseSupported = true

                override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Info> {
                    val pageCurrent = params.key ?: 0
                    delay(1000)
                    return runCatching {
                        notificationApi.getNotifications(
                            page = pageCurrent
                        )
                    }.mapCatching { response ->
                        if (response.isSuccessful) {
                            val faqList = response.body()?.data as List<Info>
                            val nextKey =
                                response.body()?.meta?.paginator?.hasNext?.let { hasNext ->
                                    if (hasNext) pageCurrent + 1 else null
                                }
                            val prevKey = if (pageCurrent == 0) null else pageCurrent - 1
                            LoadResult.Page(faqList, prevKey, nextKey)
                        } else {
                            LoadResult.Error(HttpException(response))
                        }
                    }.getOrElse { LoadResult.Error(it) }
                }

                override fun getRefreshKey(state: PagingState<Int, Info>): Int {
                    return state.anchorPosition?.let { anchorPosition ->
                        state.closestPageToPosition(anchorPosition)?.prevKey ?: 1
                    } ?: 1
                }
            }
        }.flow.cachedIn(viewModelScope)

    @Composable
    fun getInvitesFlow() = invitesFlow.collectAsLazyPagingItems().also { paging ->
        refresh = {
            removedInvites.clear()
            paging.refresh()
        }
    }

    @Composable
    fun getNotificationsFlow() = notificationsFlow.collectAsLazyPagingItems().also { paging ->
        refresh = {
            removedNotifications.clear()
            paging.refresh()
        }
    }

    fun dismissInvite(inviteId: String) = viewModelScope.launch {
        when (val response = notificationUseCase.dismissInvite(inviteId)) {
            is NetworkState.Error -> {}
            is NetworkState.ServerError -> gDMessage(response.descriptionError)
            is NetworkState.Success<*> -> {
                message("Вы отклонили приглашение")
                removedInvites.add(inviteId)
            }
        }
    }

    fun acceptInvite(inviteId: String) = viewModelScope.launch {
        when (val response = notificationUseCase.acceptInvite(inviteId)) {
            is NetworkState.Error -> {}
            is NetworkState.ServerError -> gDMessage(response.descriptionError)
            is NetworkState.Success<*> -> {
                message("Вы приняли приглашение")
                removedInvites.add(inviteId)
            }
        }
    }

//    suspend fun getNotifications() {
//        notificationUseCase.getNotifications(
//            startFlow = ::gDLoaderStart,
//            messageFlow = ::message,
//            errorFlow = ::gDLoaderStop,
//            successFlow = { value ->
//                _viewState.update { it.copy(notifications = value) }
//            }
//        )
//        notificationUseCase.getInvites(
//            startFlow = ::gDLoaderStart,
//            messageFlow = ::message,
//            errorFlow = ::gDLoaderStop,
//            successFlow = { value ->
//                _viewState.update { it.copy(invites = value) }
//            }
//        )
//    }

//    fun dismissInvite(inviteId: String) {
//        viewModelScope.launch {
//            notificationUseCase.dismissInvite(
//                inviteId = inviteId,
//                startFlow = ::gDLoaderStart,
//                messageFlow = ::message,
//                errorFlow = ::gDLoaderStop,
//                successFlow = {
//                    message("Вы отклонили приглашение")
//                    val state = viewState.value
//                    val newNotifications = state.notifications
//                        .toMutableList()
//                        .apply { removeIf { it.id == inviteId } }
//                        .toList()
//                    _viewState.update { it.copy(notifications = newNotifications) }
//                }
//            )
////            getNotifications()
//        }
//    }

//    fun acceptInvite(inviteId: String) {
//        viewModelScope.launch {
//            notificationUseCase.acceptInvite(
//                inviteId = inviteId,
//                startFlow = ::gDLoaderStart,
//                messageFlow = ::message,
//                errorFlow = ::gDLoaderStop,
//                successFlow = {
//                    message("Вы приняли приглашение")
//                    val state = viewState.value
//                    val newNotifications = state.notifications
//                        .toMutableList()
//                        .apply { removeIf { it.id == inviteId } }
//                        .toList()
//                    _viewState.update { it.copy(notifications = newNotifications) }
//                }
//            )
////            getNotifications()
//        }
//    }
}