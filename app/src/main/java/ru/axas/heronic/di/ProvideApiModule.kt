package ru.axas.heronic.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.scopes.ViewModelScoped
import retrofit2.Retrofit
import ru.axas.heronic.data.api.EntryApi
import ru.axas.heronic.data.api.NotificationApi
import ru.axas.heronic.data.api.ProfileApi
import ru.axas.heronic.data.api.RedditApi
import ru.axas.heronic.data.api.RegionApi

@Module
@InstallIn(ViewModelComponent::class)
class ProvideApiModule {
    @Provides
    @ViewModelScoped
    fun provideEntryApi(retrofit: Retrofit): EntryApi = retrofit.create(EntryApi::class.java)

    @Provides
    @ViewModelScoped
    fun provideRedditApi(retrofit: Retrofit): RedditApi = retrofit.create(RedditApi::class.java)

    @Provides
    @ViewModelScoped
    fun provideProfileApi(retrofit: Retrofit): ProfileApi = retrofit.create(ProfileApi::class.java)

    @Provides
    @ViewModelScoped
    fun provideRegionApi(retrofit: Retrofit): RegionApi = retrofit.create(RegionApi::class.java)

    @Provides
    @ViewModelScoped
    fun provideNotificationApi(retrofit: Retrofit): NotificationApi =
        retrofit.create(NotificationApi::class.java)
}