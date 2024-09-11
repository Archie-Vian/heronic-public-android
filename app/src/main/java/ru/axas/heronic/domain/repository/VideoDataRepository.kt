package ru.axas.heronic.domain.repository

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import kotlinx.coroutines.flow.Flow
import ru.axas.heronic.main.MainActivity
import ru.axas.heronic.models.api.VideoData
import javax.inject.Inject

interface VideoDataRepository {
    fun fetchData(): Flow<List<VideoData>>
}
