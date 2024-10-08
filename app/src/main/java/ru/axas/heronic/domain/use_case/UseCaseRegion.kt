package ru.axas.heronic.domain.use_case

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import ru.axas.heronic.data.api.RegionApi
import ru.axas.heronic.models.api.Region
import javax.inject.Inject

class UseCaseRegion @Inject constructor(
    private val api: RegionApi,
    @ApplicationContext private val context: Context
) {
    private val TAG = javaClass.simpleName

    suspend fun getRegions(
        startFlow: () -> Unit,
        messageFlow: (String) -> Unit,
        errorFlow: () -> Unit,
        successFlow: (List<Region>) -> Unit,
    ) {
        getCommon(
            tag = TAG,
            context = context,
            getResponse = api::getRegions,
            startFlow = startFlow,
            messageFlow = messageFlow,
            errorFlow = errorFlow,
            successFlow = successFlow
        )
    }
}