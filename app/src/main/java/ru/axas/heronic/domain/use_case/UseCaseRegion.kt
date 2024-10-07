package ru.axas.heronic.domain.use_case

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import ru.axas.heronic.R
import ru.axas.heronic.base.extensions.errorBodyToMap
import ru.axas.heronic.base.utils.logE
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
        startFlow.invoke()
        val response = try {
            api.getRegions()
        } catch (e: Exception) {
            logE(TAG, e.message.toString())
            e.printStackTrace()
            errorFlow.invoke()
            messageFlow.invoke(context.getString(R.string.text_something_wrong))
            return
        }

        if (!response.isSuccessful) {
            val errorMessage = response.errorBodyToMap()
            logE(TAG, errorMessage.toString())
            val errorFlowMessage = errorMessage.description ?: response.code().toString()
            errorFlow.invoke()
            messageFlow.invoke(errorFlowMessage)
            return
        }

        if (response.body()?.status != "SUCCESS") {
            logE(TAG, response.body()?.description)
            errorFlow.invoke()
            messageFlow.invoke(
                response.body()?.description ?: context.getString(R.string.text_something_wrong)
            )
        } else {
            response.body()?.data?.let {
                successFlow(it)
            }
        }
    }
}