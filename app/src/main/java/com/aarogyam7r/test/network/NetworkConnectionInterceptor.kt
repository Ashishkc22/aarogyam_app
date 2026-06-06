package com.aarogyam7r.test.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.aarogyam7r.test.helpers.UserDetails
import dagger.hilt.android.qualifiers.ApplicationContext
import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException
import javax.inject.Inject

class NetworkConnectionInterceptor @Inject constructor(
    @ApplicationContext private val context: Context
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        if (!isInternetAvailable()) {
            throw NoInternetException("No Internet Connection!")
        }

        val requestBuilder = chain.request().newBuilder()
        requestBuilder.header("Authorization", UserDetails.getUserToken())

        val response = chain.proceed(requestBuilder.build())

        println(response)
//        println(response.body?.string())

        return response
    }

    private fun isInternetAvailable(): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val activeNetwork = connectivityManager.activeNetwork ?: return false
        val networkCapabilities = connectivityManager.getNetworkCapabilities(activeNetwork) ?: return false
        return networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
    }
}

class NoInternetException(message: String) : IOException(message)
