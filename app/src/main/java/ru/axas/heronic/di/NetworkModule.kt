package ru.axas.heronic.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import ru.axas.heronic.data.local.DataStorePrefs
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    private const val CONNECT_TIMEOUT = 20L
    private const val READ_TIMEOUT = 20L
    private const val WRITE_TIMEOUT = 20L
    private val IS_DEBUG = BuildConfig.DEBUG

//    const val BASE_URL = "http://91.210.168.92:99" OLD - TEST
    const val BASE_URL = "http://91.210.168.92/"
//    const val BASE_URL = "http://91.210.168.92:99"

    @Provides
    @Singleton
    fun httpLoggingInterceptor(
    ): HttpLoggingInterceptor = HttpLoggingInterceptor(ApiLogger()).apply {
        this.level = HttpLoggingInterceptor.Level.BODY
    }

    @Singleton
    @Provides
    fun provideOkHttpClient(
        httpLoggingInterceptor: HttpLoggingInterceptor,
        requestInterceptor: RequestInterceptor
    ): OkHttpClient = OkHttpClient.Builder().apply {
        connectTimeout(CONNECT_TIMEOUT, TimeUnit.SECONDS)
        readTimeout(READ_TIMEOUT, TimeUnit.SECONDS)
        writeTimeout(WRITE_TIMEOUT, TimeUnit.SECONDS)
        addInterceptor(requestInterceptor)
        if (IS_DEBUG) addInterceptor(httpLoggingInterceptor)
    }.build()

    @Provides
    fun provideRetrofit(
        okHttpClient: OkHttpClient
    ): Retrofit = Retrofit.Builder().apply {
        baseUrl(BASE_URL)
        client(okHttpClient)
        addConverterFactory(GsonConverterFactory.create())
    }.build()

    @Singleton
    @Provides
    fun provideInterceptor(
        prefs: DataStorePrefs
    ) = RequestInterceptor(prefs)
}