package com.aarogyam7r.test.api

import com.aarogyam7r.test.models.BaseResponse
import com.aarogyam7r.test.models.address.CityLocationUpdateRequestBody
import com.aarogyam7r.test.models.address.VillageLocationUpdateRequestBody
import com.aarogyam7r.test.models.user.UserData
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH

interface UserApiService {

    @GET("/user/get-my-details")
    suspend fun getDetails(
    ): Response<UserData>

    @PATCH("/user/update-my-location")
    suspend fun updateVillageLocation(
        @Body requestBody: VillageLocationUpdateRequestBody,
    ): Response<BaseResponse>

    @PATCH("/user/update-my-location")
    suspend fun updateCityLocation(
        @Body requestBody: CityLocationUpdateRequestBody,
    ): Response<BaseResponse>
}