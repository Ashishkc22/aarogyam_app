package com.aarogyam7r.test.utils

import android.util.Log
import com.aarogyam7r.test.BuildConfig

object Logger {

    const val enableLogging = true
    private const val defaultTag = "Aarogyam7R"

    @JvmStatic
    fun d(tag: String, value: String) {
        if (enableLogging) {
            if (BuildConfig.DEBUG) {
                Log.d(tag, value)
            }
        }
    }

    @JvmStatic
    fun d(tag: String, value: String, e: Exception) {
        if (enableLogging) {
            if (BuildConfig.DEBUG) {
                Log.d(tag, value, e)
            }
        }
    }

    @JvmStatic
    fun d(value: String?) {
        if (enableLogging) {
            if (BuildConfig.DEBUG) {
                Log.d(defaultTag, value.toString())
            }
        }
    }

//    @JvmStatic
//    fun d(tag: String, vararg value: String) {
//        if (enableLogging) {
//            if (BuildConfig.DEBUG) {
//                Log.d(tag, value.joinToString(" "))
//            }
//        }
//    }
}