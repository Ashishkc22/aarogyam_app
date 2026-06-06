package com.aarogyam7r.test.di

import android.content.Context
import com.aarogyam7r.test.api.AddressApiService
import com.aarogyam7r.test.api.AuthApiService
import com.aarogyam7r.test.api.CardsApiService
import com.aarogyam7r.test.api.FilesApiService
import com.aarogyam7r.test.api.LeaderboardApiService
import com.aarogyam7r.test.api.TLModeApiService
import com.aarogyam7r.test.api.UserApiService
import com.aarogyam7r.test.localdb.AppDatabase
import com.aarogyam7r.test.localdb.dao.CardsCountDao
import com.aarogyam7r.test.localdb.dao.CardsDao
import com.aarogyam7r.test.localdb.dao.MyLocationDao
import com.aarogyam7r.test.network.NetworkConnectionInterceptor
import com.aarogyam7r.test.utils.Constants
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class NetworkModule {

    @Singleton
    @Provides
    fun provideNetworkConnectionInterceptor(
        networkConnectionInterceptor: NetworkConnectionInterceptor
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(networkConnectionInterceptor)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .build()
    }

    @Singleton
    @Provides
    fun provideRetrofit(client: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl(Constants.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(client)
            .build()
    }

    @Singleton
    @Provides
    fun provideCardsApiService(retrofit: Retrofit) : CardsApiService {
        return retrofit.create(CardsApiService::class.java)
    }

    @Singleton
    @Provides
    fun provideFilesApiService(retrofit: Retrofit) : FilesApiService {
        return retrofit.create(FilesApiService::class.java)
    }

    @Singleton
    @Provides
    fun provideAddressApiService(retrofit: Retrofit) : AddressApiService {
        return retrofit.create(AddressApiService::class.java)
    }

    @Singleton
    @Provides
    fun provideLeaderboardApiService(retrofit: Retrofit) : LeaderboardApiService {
        return retrofit.create(LeaderboardApiService::class.java)
    }

    @Singleton
    @Provides
    fun provideTLModeApiService(retrofit: Retrofit) : TLModeApiService {
        return retrofit.create(TLModeApiService::class.java)
    }

    @Singleton
    @Provides
    fun provideAuthApiService(retrofit: Retrofit) : AuthApiService {
        return retrofit.create(AuthApiService::class.java)
    }

    @Singleton
    @Provides
    fun provideUserApiService(retrofit: Retrofit) : UserApiService {
        return retrofit.create(UserApiService::class.java)
    }

    @Singleton
    @Provides
    fun provideAppDatabase(@ApplicationContext appContext: Context): AppDatabase {
        return AppDatabase.getDatabase(appContext)
    }

    @Singleton
    @Provides
    fun provideCardsDao(database: AppDatabase): CardsDao {
        return database.cardsDao()
    }

    @Singleton
    @Provides
    fun provideCardsCountDao(database: AppDatabase): CardsCountDao {
        return database.cardsCountDao()
    }

    @Singleton
    @Provides
    fun provideMyLocationDao(database: AppDatabase): MyLocationDao {
        return database.myLocationDao()
    }
}