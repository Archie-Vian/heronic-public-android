package ru.axas.heronic.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.scopes.ViewModelScoped
import retrofit2.Retrofit
import ru.axas.heronic.data.api.auth.EntryApi
import ru.axas.heronic.data.api.idea.IdeaApi
import ru.axas.heronic.data.api.media.MediaApi
import ru.axas.heronic.data.api.meeting.MeetingApi
import ru.axas.heronic.data.api.notification.NotificationApi
import ru.axas.heronic.data.api.region.RegionApi
import ru.axas.heronic.data.api.sense.SenseApi
import ru.axas.heronic.data.api.user.ProfileApi
import ru.axas.heronic.data.api.video.RedditApi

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

    @Provides
    @ViewModelScoped
    fun provideMeetingApi(retrofit: Retrofit): MeetingApi =
        retrofit.create(MeetingApi::class.java)

    @Provides
    @ViewModelScoped
    fun provideIdeaApi(retrofit: Retrofit): IdeaApi =
        retrofit.create(IdeaApi::class.java)

    @Provides
    @ViewModelScoped
    fun provideSenseApi(retrofit: Retrofit): SenseApi =
        retrofit.create(SenseApi::class.java)

    @Provides
    @ViewModelScoped
    fun provideMediaApi(retrofit: Retrofit): MediaApi =
        retrofit.create(MediaApi::class.java)
}