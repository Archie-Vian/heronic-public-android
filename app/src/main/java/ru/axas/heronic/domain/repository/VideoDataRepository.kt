package ru.axas.heronic.domain.repository

import kotlinx.coroutines.flow.Flow
import ru.axas.heronic.models.api.VideoData

interface VideoDataRepository {
    fun fetchData(): Flow<List<VideoData>>
}
