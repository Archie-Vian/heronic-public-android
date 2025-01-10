package ru.axas.heronic.domain.use_case

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import ru.axas.heronic.data.api.sense.SenseApi
import ru.axas.heronic.models.api.sense.CreateSenseBody
import ru.axas.heronic.models.api.sense.Ideolog
import ru.axas.heronic.models.api.sense.MarketSense
import ru.axas.heronic.models.api.sense.Sense
import javax.inject.Inject

class SenseUseCase @Inject constructor(
    private val api: SenseApi,
    @ApplicationContext private val context: Context
) {
    private val TAG = javaClass.simpleName

    suspend fun getSenses(
        name: String,
        startFlow: () -> Unit,
        messageFlow: (String) -> Unit,
        errorFlow: () -> Unit,
        successFlow: (List<Sense>) -> Unit,
    ) {
        getRequest(
            tag = TAG,
            context = context,
            result = { api.getSenses(name) },
            startFlow = startFlow,
            messageFlow = messageFlow,
            errorFlow = errorFlow,
            successFlow = successFlow
        )
    }


    suspend fun createSense(
        body: CreateSenseBody,
        startFlow: () -> Unit,
        messageFlow: (String) -> Unit,
        errorFlow: () -> Unit,
        successFlow: (Sense) -> Unit
    ) {
        postRequest(
            tag = TAG,
            context = context,
            result = { api.createSense(body) },
            startFlow = startFlow,
            messageFlow = messageFlow,
            errorFlow = errorFlow,
            successFlow = successFlow
        )
    }

    suspend fun getMarketSenses(
        name: String,
        regionCode: String,
        startFlow: () -> Unit,
        messageFlow: (String) -> Unit,
        errorFlow: () -> Unit,
        successFlow: (List<MarketSense>) -> Unit,
    ) {
        getRequest(
            tag = TAG,
            context = context,
            result = { api.getMarketSenses(name, regionCode) },
            startFlow = startFlow,
            messageFlow = messageFlow,
            errorFlow = errorFlow,
            successFlow = successFlow
        )
    }

    suspend fun getIdeologs(
        region: String,
        code: String,
        startFlow: () -> Unit,
        messageFlow: (String) -> Unit,
        errorFlow: () -> Unit,
        successFlow: (List<Ideolog>) -> Unit,
    ) {
        getRequest(
            tag = TAG,
            context = context,
            result = { api.getIdeologs(region, code) },
            startFlow = startFlow,
            messageFlow = messageFlow,
            errorFlow = errorFlow,
            successFlow = successFlow
        )
    }
}