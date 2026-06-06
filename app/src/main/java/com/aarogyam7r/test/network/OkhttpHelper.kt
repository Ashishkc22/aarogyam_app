package com.aarogyam7r.test.network

import android.content.Context
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

object OkhttpHelper {

    private var okHttpClient: OkHttpClient? = null

    fun init(context: Context) {
        okHttpClient = OkHttpClient.Builder()
            .connectTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .addInterceptor(NetworkConnectionInterceptor(context))
            .build()
    }

    @JvmStatic
    fun getClient(): OkHttpClient {
        return okHttpClient!!
    }

}