package ru.axas.heronic.domain.repository

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import kotlinx.coroutines.flow.Flow
import ru.axas.heronic.main.MainActivity
import ru.axas.heronic.models.api.VideoData

@Module
@InstallIn(MainActivity::class)
interface VideoDataRepository {
    @Binds
    fun fetchData(): Flow<List<VideoData>>
}