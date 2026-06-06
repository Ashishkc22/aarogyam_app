package com.aarogyam7r.test.api

import com.aarogyam7r.test.models.address.LocationsList
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface AddressApiService {

    @GET("/address/get-address-by-type?=")
    suspend fun getStates(): Response<LocationsList>

    @GET("/address/get-address-by-type?type=district")
    suspend fun getDistricts(
        @Query("refId") stateId: String
    ): Response<LocationsList>

    @GET("/address/get-address-by-type?type=tehsil")
    suspend fun getTehsil(
        @Query("refId") districtId: String
    ): Response<LocationsList>

    @GET("/address/get-address-by-type?type=janPanchayat")
    suspend fun getJanPanchayat(
        @Query("refId") districtId: String
    ): Response<LocationsList>

    @GET("/address/get-address-by-type?type=gramPanchayat")
    suspend fun getGramPanchayat(
        @Query("refId") janPanchayatId: String
    ): Response<LocationsList>

    @GET("/address/get-address-by-type?type=gram")
    suspend fun getGram(
        @Query("refId") gramPanchayatId: String
    ): Response<LocationsList>
}