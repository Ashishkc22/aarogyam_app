package com.aarogyam7r.test.repository

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.aarogyam7r.test.api.AuthApiService
import com.aarogyam7r.test.models.BaseResponse
import com.aarogyam7r.test.models.reset_password.CodeSentData
import com.aarogyam7r.test.models.reset_password.CodeVerifyData
import com.aarogyam7r.test.models.reset_password.PasswordChangeData
import com.aarogyam7r.test.utils.ApiUtils
import com.aarogyam7r.test.utils.Constants
import com.aarogyam7r.test.utils.ExceptionHandler
import com.google.gson.Gson
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import javax.inject.Inject

class AuthRepository @Inject constructor(private val apiService: AuthApiService) {

    val passwordResetCodeSendData: LiveData<ApiResponse<CodeSentData>>
        get() = passwordResetCodeSendLiveData

    private val passwordResetCodeSendLiveData = MutableLiveData<ApiResponse<CodeSentData>>()

    suspend fun sendPasswordResetCode(email: String) {
        passwordResetCodeSendLiveData.postValue(ApiResponse.Loading())
        try {
            val json = JSONObject()
            json.put("email", email)

            val result = apiService.sendPasswordResetCode(json.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
            val body = result.body()

            if (body != null) {
                if (body.status == Constants.STATUS_SUCCESS) {
                    passwordResetCodeSendLiveData.postValue(ApiResponse.Success(body))
                } else {
                    passwordResetCodeSendLiveData.postValue(ApiResponse.Error(body.message))
                }
            } else {
                passwordResetCodeSendLiveData.postValue(ApiResponse.Error(ApiUtils.getMessageFromErrorBody(result.errorBody())))
            }
        } catch (e : Exception) {
            passwordResetCodeSendLiveData.postValue(ApiResponse.Error(ExceptionHandler.handleRetrofitException(e)))
        }
    }

    val passwordResetCodeVerifyData: LiveData<ApiResponse<CodeVerifyData>>
        get() = passwordResetCodeVerifyLiveData

    private val passwordResetCodeVerifyLiveData = MutableLiveData<ApiResponse<CodeVerifyData>>()

    suspend fun verifyPasswordResetCode(email: String, otp: String) {
        passwordResetCodeVerifyLiveData.postValue(ApiResponse.Loading())
        try {
            val json = JSONObject()
            json.put("email", email)
            json.put("otp", otp)

            val result = apiService.verifyPasswordResetCode(json.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
            val body = result.body()

            if (body != null) {
                if (body.status == Constants.STATUS_SUCCESS) {
                    passwordResetCodeVerifyLiveData.postValue(ApiResponse.Success(body))
                } else {
                    passwordResetCodeVerifyLiveData.postValue(ApiResponse.Error(body.message.toString()))
                }
            } else {
                passwordResetCodeVerifyLiveData.postValue(ApiResponse.Error(ApiUtils.getMessageFromErrorBody(result.errorBody())))
            }
        } catch (e : Exception) {
            passwordResetCodeVerifyLiveData.postValue(ApiResponse.Error(ExceptionHandler.handleRetrofitException(e)))
        }
    }

    val passwordChangeData: LiveData<ApiResponse<PasswordChangeData>>
        get() = passwordChangeLiveData

    private val passwordChangeLiveData = MutableLiveData<ApiResponse<PasswordChangeData>>()

    suspend fun changePassword(password: String, token: String) {
        passwordChangeLiveData.postValue(ApiResponse.Loading())
        try {
            val json = JSONObject()
            json.put("password", password)
            json.put("token", token)

            val result = apiService.changePassword(json.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
            val body = result.body()

            if (body != null) {
                if (body.status == Constants.STATUS_SUCCESS) {
                    passwordChangeLiveData.postValue(ApiResponse.Success(body))
                } else {
                    passwordChangeLiveData.postValue(ApiResponse.Error(body.message.toString()))
                }
            } else {
                passwordChangeLiveData.postValue(ApiResponse.Error(ApiUtils.getMessageFromErrorBody(result.errorBody())))
            }
        } catch (e : Exception) {
            passwordChangeLiveData.postValue(ApiResponse.Error(ExceptionHandler.handleRetrofitException(e)))
        }
    }
}