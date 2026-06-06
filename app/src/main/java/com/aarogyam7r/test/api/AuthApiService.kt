package com.aarogyam7r.test.api

import com.aarogyam7r.test.models.reset_password.CodeSentData
import com.aarogyam7r.test.models.reset_password.CodeVerifyData
import com.aarogyam7r.test.models.reset_password.PasswordChangeData
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApiService {

    @POST("/auth/sendCode")
    suspend fun sendPasswordResetCode(
        @Body body: RequestBody
    ): Response<CodeSentData>

    @POST("/auth/verifyCode")
    suspend fun verifyPasswordResetCode(
        @Body body: RequestBody
    ): Response<CodeVerifyData>

    @POST("/auth/submitPassword")
    suspend fun changePassword(
        @Body body: RequestBody
    ): Response<PasswordChangeData>
}