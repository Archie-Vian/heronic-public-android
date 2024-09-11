package ru.axas.heronic.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.scopes.ViewModelScoped
import retrofit2.Retrofit
import ru.axas.heronic.data.api.EntryApi
import ru.axas.heronic.data.api.RedditApi

@Module
@InstallIn(ViewModelComponent::class)
class ProvideApiModule {

    @Provides
    @ViewModelScoped
    fun provideEntryApi(retrofit: Retrofit)
            : EntryApi = retrofit.create(EntryApi::class.java)

    @Provides
    @ViewModelScoped
    fun provideRedditApi(retrofit: Retrofit)
            : RedditApi = retrofit.create(RedditApi::class.java)

//    @Provides
//    @ViewModelScoped
//    fun provideCategoriesApi(retrofit: Retrofit)
//            : CategoriesApi = retrofit.create(CategoriesApi::class.java)
//
//    @Provides
//    @ViewModelScoped
//    fun provideAdsApi(retrofit: Retrofit)
//            : AdApi = retrofit.create(AdApi::class.java)
//
//    @Provides
//    @ViewModelScoped
//    fun provideWeatherApi(retrofit: Retrofit)
//            : WeatherApi = retrofit.create(WeatherApi::class.java)
//
//    @Provides
//    @ViewModelScoped
//    fun provideCommentsApi(retrofit: Retrofit)
//            : CommentsApi = retrofit.create(CommentsApi::class.java)
//
//    @Provides
//    @ViewModelScoped
//    fun provideComplaintsApi(retrofit: Retrofit)
//            : ComplaintsApi = retrofit.create(ComplaintsApi::class.java)
//
//    @Provides
//    @ViewModelScoped
//    fun provideHashtagsApi(retrofit: Retrofit)
//            : HashtagsApi = retrofit.create(HashtagsApi::class.java)
//
//    @Provides
//    @ViewModelScoped
//    fun provideInformationBlocksApi(retrofit: Retrofit)
//            : InformationBlocksApi = retrofit.create(InformationBlocksApi::class.java)
////
////    @Provides
////    @ViewModelScoped
////    fun provideOrdersApi(retrofit: Retrofit)
////            : OrdersApi = retrofit.create(OrdersApi::class.java)
//
//    @Provides
//    @ViewModelScoped
//    fun provideProfileApi(retrofit: Retrofit)
//            : ProfileApi = retrofit.create(ProfileApi::class.java)
//
//    @Provides
//    @ViewModelScoped
//    fun provideStoriesApi(retrofit: Retrofit)
//            : StoriesApi = retrofit.create(StoriesApi::class.java)
//
////    @Provides
////    @ViewModelScoped
////    fun provideSubcategoriesApi(retrofit: Retrofit)
////            : SubcategoriesApi = retrofit.create(SubcategoriesApi::class.java)
////
//    @Provides
//    @ViewModelScoped
//    fun provideUsersApi(retrofit: Retrofit)
//            : UsersApi = retrofit.create(UsersApi::class.java)
//
//    @Provides
//    @ViewModelScoped
//    fun provideReviewsApi(retrofit: Retrofit)
//            : ReviewsApi = retrofit.create(ReviewsApi::class.java)
////
////    @Provides
////    @ViewModelScoped
////    fun provideResponsesApi(retrofit: Retrofit)
////            : OffersApi = retrofit.create(OffersApi::class.java)
//
//    @Provides
//    @ViewModelScoped
//    fun provideEventsApi(retrofit: Retrofit)
//            : EventsApi = retrofit.create(EventsApi::class.java)

//    @Provides
//    @ViewModelScoped
//    fun provideFormsApi(retrofit: Retrofit)
//            : FormsApi = retrofit.create(FormsApi::class.java)

//    @Provides
//    @ViewModelScoped
//    fun provideChatApi(retrofit: Retrofit)
//            : ChatApi = retrofit.create(ChatApi::class.java)
}