package com.aarogyam7r.test.api

import com.aarogyam7r.test.helpers.UserDetails
import com.aarogyam7r.test.models.BaseResponse
import com.aarogyam7r.test.models.cards.Card
import com.aarogyam7r.test.models.cards.CardStatusUpdateRequest
import com.aarogyam7r.test.models.cards.CardsCount
import com.aarogyam7r.test.models.cards.CardsDataList
import com.aarogyam7r.test.models.cards.tl_mode.AllCardsDataList
import com.aarogyam7r.test.paging.PagingUtil
import com.aarogyam7r.test.utils.enums.CardsDataType
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.HTTP
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface TLModeApiService {

    @GET("/cards/get-my-team-cards")
    suspend fun getCards(
        @Query("status") status: String?,
        @Query("page") page: Int,
        @Query("token") accessToken: String = UserDetails.getUserToken(),
        @Query("limit") limit: Int = PagingUtil.PAGE_SIZE,
        @Query("listMode") listMode: Boolean = false
    ): CardsDataList

    @GET("/cards/get-my-team-cards")
    suspend fun getPendingCards(
        @Query("status") status: String = CardsDataType.PENDING.name,
        @Query("token") accessToken: String = UserDetails.getUserToken(),
        @Query("listMode") listMode: Boolean = true
    ): Response<AllCardsDataList>
}