package com.aarogyam7r.test.repository

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.paging.Pager
import com.aarogyam7r.test.api.TLModeApiService
import com.aarogyam7r.test.models.cards.tl_mode.AllCardsDataList
import com.aarogyam7r.test.paging.PagingUtil
import com.aarogyam7r.test.paging.tl_mode.MyTeamCardsPagingSource
import com.aarogyam7r.test.utils.ApiUtils
import com.aarogyam7r.test.utils.Constants
import com.aarogyam7r.test.utils.ExceptionHandler
import com.aarogyam7r.test.utils.Logger
import com.aarogyam7r.test.utils.enums.CardsDataType
import javax.inject.Inject

class TLModeRepository @Inject constructor(private val apiService: TLModeApiService) {

    fun getCards(cardsDataType: CardsDataType) = Pager(
        config = PagingUtil.getPagingConfig(),
        pagingSourceFactory = {
            MyTeamCardsPagingSource(
                apiService, cardsDataType
            )
        }
    ).flow

    val pendingCardsData: LiveData<ApiResponse<AllCardsDataList>>
        get() = pendingCardsLiveData

    private val pendingCardsLiveData = MutableLiveData<ApiResponse<AllCardsDataList>>()

    suspend fun getPendingCards() {
        pendingCardsLiveData.postValue(ApiResponse.Loading())
        try {
            val result = apiService.getPendingCards()
            val body = result.body()

            if (body != null) {
                if (body.status == Constants.STATUS_SUCCESS) {
                    pendingCardsLiveData.postValue(ApiResponse.Success(body))
                } else {
                    pendingCardsLiveData.postValue(ApiResponse.Error(body.message.toString()))
                }
            } else {
                pendingCardsLiveData.postValue(ApiResponse.Error(ApiUtils.getMessageFromErrorBody(result.errorBody())))
            }
        } catch (e : Exception) {
            e.printStackTrace()
            pendingCardsLiveData.postValue(ApiResponse.Error(ExceptionHandler.handleRetrofitException(e)))
        }
    }
}