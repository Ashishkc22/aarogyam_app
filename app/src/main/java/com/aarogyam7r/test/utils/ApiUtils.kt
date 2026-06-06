package com.aarogyam7r.test.utils

import com.aarogyam7r.test.models.BaseResponse
import com.google.gson.Gson
import okhttp3.ResponseBody

object ApiUtils {

    @JvmStatic
    fun getMessageFromErrorBody(errorBody: ResponseBody?): String {
        try {
            val bodyString = errorBody?.string()
            return Gson().fromJson(bodyString, BaseResponse::class.java).message
        } catch (e: Exception) {
            e.printStackTrace()
            return Constants.ERROR_MSG
        }
    }

}