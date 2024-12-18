package ru.axas.heronic.domain.use_case

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import ru.axas.heronic.data.api.region.RegionApi
import ru.axas.heronic.models.api.Region
import javax.inject.Inject

class RegionUseCase @Inject constructor(
    private val api: RegionApi,
    @ApplicationContext private val context: Context
) {
    private val TAG = javaClass.simpleName

    suspend fun getRegionsInFilter(
        startFlow: () -> Unit,
        messageFlow: (String) -> Unit,
        errorFlow: () -> Unit,
        successFlow: (List<Region>) -> Unit,
    ) {
        getRequest(
            tag = TAG,
            context = context,
            result = api::getRegionsInFilter,
            startFlow = startFlow,
            messageFlow = messageFlow,
            errorFlow = errorFlow,
            successFlow = successFlow
        )
    }

    suspend fun getRegionsInSenses(
        startFlow: () -> Unit,
        messageFlow: (String) -> Unit,
        errorFlow: () -> Unit,
        successFlow: (List<Region>) -> Unit,
    ) {
        getRequest(
            tag = TAG,
            context = context,
            result = api::getRegionsInSenses,
            startFlow = startFlow,
            messageFlow = messageFlow,
            errorFlow = errorFlow,
            successFlow = successFlow
        )
    }
}