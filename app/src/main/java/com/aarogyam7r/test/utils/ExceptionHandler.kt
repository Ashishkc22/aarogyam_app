package com.aarogyam7r.test.utils

import com.aarogyam7r.test.network.NoInternetException

object ExceptionHandler {

    fun handleRetrofitException(e: Exception) : String {
        e.printStackTrace()
        return if (e is NoInternetException) {
            e.message!!
        } else {
            Constants.ERROR_MSG
        }
    }
}