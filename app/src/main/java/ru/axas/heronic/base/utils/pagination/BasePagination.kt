package ru.axas.heronic.base.utils.pagination

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.PagingSource
import androidx.paging.PagingState
import androidx.paging.cachedIn
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow

/** Пагинация по айтемам, а не по номерам страниц! */
class BasePagination<DATA_API : Any>(
    private val scope: CoroutineScope? = null,
    private val pageSize: Int = 20,
    private val unit: suspend (
        page: Int,
        listStatus: (
            hasNext: Boolean?,
            total: Int?,
        ) -> Unit
    ) -> List<DATA_API>,
) {
    private var refreshPager: () -> Unit = {}

    private val listPager
        get() = Pager(
            config = PagingConfig(pageSize = pageSize),
            initialKey = 0,
            pagingSourceFactory = {
                object : PagingSource<Int, DATA_API>() {
                    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, DATA_API> {
                        val pageCurrent = params.key ?: 0
                        var nextKey: Int? = null
                        var prevKey: Int? = null

                        return try {
                            val response = unit(pageCurrent) { hasNext, total ->
                                nextKey = if (
                                    total != null &&
                                    hasNext == true
                                ) pageCurrent + 1 else null

                                prevKey = if (pageCurrent > 0) maxOf(0, pageCurrent - 1)
                                else null
                            }

                            LoadResult.Page(
                                data = response,
                                prevKey = prevKey,
                                nextKey = nextKey,
                            )
                        } catch (e: Exception) {
                            LoadResult.Error(e)
                        }
                    }

                    override val keyReuseSupported: Boolean = true

                    override fun getRefreshKey(state: PagingState<Int, DATA_API>): Int {
                        return state.anchorPosition?.let { anchorPosition ->
                            state.closestPageToPosition(anchorPosition)?.prevKey ?: 0
                        } ?: 0
                    }
                }
            }).flow.let { flow -> scope?.let { flow.cachedIn(scope) } }

    private var childFlow: Flow<PagingData<DATA_API>>? = null
        get() {
            if (field == null) field = listPager
            return field
        }

    fun refreshFlow() {
        refreshPager.invoke()
    }

    @Composable
    fun getFlow(): LazyPagingItems<DATA_API> {
        val flow = remember(childFlow) { childFlow!! }
        return flow.collectAsLazyPagingItems().also { paging ->
            refreshPager = { paging.refresh() }
        }
    }

    fun clearFlow() {
        childFlow = null
    }
}