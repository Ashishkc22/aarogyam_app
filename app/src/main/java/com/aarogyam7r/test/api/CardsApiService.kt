package com.aarogyam7r.test.api

import com.aarogyam7r.test.helpers.UserDetails
import com.aarogyam7r.test.models.BaseResponse
import com.aarogyam7r.test.models.cards.Card
import com.aarogyam7r.test.models.cards.CardDetailsData
import com.aarogyam7r.test.models.cards.CardStatusUpdateRequest
import com.aarogyam7r.test.models.cards.CardUpdateData
import com.aarogyam7r.test.models.cards.CardsCount
import com.aarogyam7r.test.models.cards.CardsDataList
import com.aarogyam7r.test.paging.PagingUtil
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.HTTP
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface CardsApiService {

    @GET("/cards/get-my-cards")
    suspend fun getCards(
        @Query("status") status: String,
        @Query("page") page: Int,
        @Query("token") accessToken: String = UserDetails.getUserToken(),
        @Query("limit") limit: Int = PagingUtil.PAGE_SIZE
    ): CardsDataList

    @GET("/cards/get-my-cards")
    suspend fun getAllCards(
        @Query("token") accessToken: String = UserDetails.getUserToken()
    ): Response<CardsDataList>

    @GET("/cards/get-my-cards")
    suspend fun getCardsByStatus(
        @Query("token") accessToken: String = UserDetails.getUserToken(),
        @Query("status") status: String,
        @Query("limit") limit: Int
    ): Response<CardsDataList>

    @GET("/cards/get-my-cards")
    suspend fun getCardByUniqueNumber(
        @Query("token") accessToken: String = UserDetails.getUserToken(),
        @Query("q") uniqueNumber: String
    ): Response<CardsDataList>

    @GET("/cards/get-my-cards")
    suspend fun getCardsCount(
        @Query("token") accessToken: String = UserDetails.getUserToken(),
        @Query("responseType") responseType: String = "COUNT"
    ): Response<CardsCount>

    @PATCH("/cards/update-card-status-by-id")
    suspend fun updateCardStatus(
        @Body requestBody: CardStatusUpdateRequest
    ): Response<CardUpdateData>

    @PATCH("/cards/update-card-by-id")
    suspend fun resubmitCard(
        @Body requestBody: RequestBody
    ): Response<BaseResponse>

    @POST("/cards/add-card")
    suspend fun submitCard(
        @Body cardData: RequestBody
    ): Response<BaseResponse>

    @HTTP(method = "DELETE", path = "/bin/card", hasBody = true)
    suspend fun deleteCard(
        @Query("token") accessToken: String,
        @Body data: RequestBody
    ): Response<BaseResponse>

    @GET("/cards/get-card-by-id")
    suspend fun getCardById(
        @Query("id") id: String
    ): Response<CardDetailsData>
}