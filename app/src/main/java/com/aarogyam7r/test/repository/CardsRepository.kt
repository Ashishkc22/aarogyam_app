package com.aarogyam7r.test.repository

import android.os.Handler
import android.os.Looper
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.paging.Pager
import com.aarogyam7r.test.R
import com.aarogyam7r.test.api.CardsApiService
import com.aarogyam7r.test.helpers.Common
import com.aarogyam7r.test.helpers.UserDetails
import com.aarogyam7r.test.localdb.dao.CardsCountDao
import com.aarogyam7r.test.localdb.dao.CardsDao
import com.aarogyam7r.test.models.BaseResponse
import com.aarogyam7r.test.models.address.LocationsList
import com.aarogyam7r.test.models.cards.Card
import com.aarogyam7r.test.models.cards.CardDetailsData
import com.aarogyam7r.test.models.cards.CardStatusUpdateRequest
import com.aarogyam7r.test.models.cards.CardUpdateData
import com.aarogyam7r.test.models.cards.CardsCount
import com.aarogyam7r.test.models.cards.CardsDataList
import com.aarogyam7r.test.paging.PagingUtil
import com.aarogyam7r.test.paging.cards.CardsPagingSource
import com.aarogyam7r.test.utils.ApiUtils
import com.aarogyam7r.test.utils.Constants
import com.aarogyam7r.test.utils.ExceptionHandler
import com.aarogyam7r.test.utils.IncompleteCardsHelper
import com.aarogyam7r.test.utils.IncompleteCardsHelper.calculateTotalPages
import com.aarogyam7r.test.utils.enums.CardsDataType
import com.google.android.gms.common.api.Api
import com.google.gson.Gson
import okhttp3.MediaType
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import javax.inject.Inject

class CardsRepository @Inject constructor(private val apiService: CardsApiService, private val cardsDao: CardsDao, private val cardsCountDao: CardsCountDao) {

    fun getCards(dataType: CardsDataType) = Pager(
        config = PagingUtil.getPagingConfig(),
        pagingSourceFactory = {
            CardsPagingSource(
                cardsDao,
                apiService,
                dataType
            )
        }
    ).flow

    val cardsCountData: LiveData<ApiResponse<CardsCount>>
        get() = cardsCountLiveData

    private val cardsCountLiveData = MutableLiveData<ApiResponse<CardsCount>>()

    suspend fun getCardsCount() {
        val cardsCountList = cardsCountDao.getCardsCount()
        Handler(Looper.getMainLooper()).postDelayed({
            if (cardsCountList.isNotEmpty()) {
                val lastCardsCount = cardsCountList.last()
                lastCardsCount.textAlpha = 0.5F
                cardsCountLiveData.postValue(ApiResponse.Success(cardsCountList.last()))
            }
        },100)
        cardsCountLiveData.postValue(ApiResponse.Loading())
        try {
            val result = apiService.getCardsCount()
            println("Cards Count: " + result.body())
            if (result.body() != null) {
                result.body()!!.incomplete = cardsDao.getTotalCount()
                result.body()!!.textAlpha = 1F
                cardsCountDao.insert(result.body()!!)
                cardsCountLiveData.postValue(ApiResponse.Success(result.body()))
            } else {
                cardsCountLiveData.postValue(ApiResponse.Error(ApiUtils.getMessageFromErrorBody(result.errorBody())))
            }
        } catch (e : Exception) {
            e.printStackTrace()
            cardsCountLiveData.postValue(ApiResponse.Error(ExceptionHandler.handleRetrofitException(e)))
        }
    }

    val cardInsertData: LiveData<ApiResponse<String>>
        get() = cardInsertLiveData

    private val cardInsertLiveData = MutableLiveData<ApiResponse<String>>()

    suspend fun insertIncompleteCard(card: Card) {
        cardInsertLiveData.postValue(ApiResponse.Loading())
        try {
            cardsDao.insert(card)
            cardInsertLiveData.postValue(ApiResponse.Success("Success"))
        } catch (e : Exception) {
            cardInsertLiveData.postValue(ApiResponse.Error(ExceptionHandler.handleRetrofitException(e)))
        }
    }

    val cardUpdateData: LiveData<ApiResponse<String>>
        get() = cardUpdateLiveData

    private val cardUpdateLiveData = MutableLiveData<ApiResponse<String>>()

    suspend fun updateIncompleteCard(card: Card) {
        cardUpdateLiveData.postValue(ApiResponse.Loading())
        try {
            cardsDao.update(card)
            cardUpdateLiveData.postValue(ApiResponse.Success("Success"))
        } catch (e : Exception) {
            cardUpdateLiveData.postValue(ApiResponse.Error(ExceptionHandler.handleRetrofitException(e)))
        }
    }

    suspend fun checkIncompleteCardExists(card: Card): Boolean {
        val getCard = cardsDao.getCardByIdProof(card.id_proof!!.value) ?: return false

        if (getCard.created_at == card.created_at) {
            return false
        }

        return getCard.id_proof!!.value == card.id_proof.value
    }

    val cardStatusUpdateData: LiveData<ApiResponse<CardUpdateData>>
        get() = cardStatusUpdateLiveData

    private val cardStatusUpdateLiveData = MutableLiveData<ApiResponse<CardUpdateData>>()

    suspend fun updateCardStatus(
        cardId: String,
        newStatus: String,
        discardReason: String?
    ) {
        cardStatusUpdateLiveData.postValue(ApiResponse.Loading())
        try {
            val requestBody = CardStatusUpdateRequest(cardId, newStatus, discardReason)
            println(Gson().toJson(requestBody))
            val result = apiService.updateCardStatus(requestBody)
            println(result.body())
            if (result.body() != null) {
                cardStatusUpdateLiveData.postValue(ApiResponse.Success(result.body()))
            } else {
                cardStatusUpdateLiveData.postValue(ApiResponse.Error(ApiUtils.getMessageFromErrorBody(result.errorBody())))
            }
        } catch (e : Exception) {
            e.printStackTrace()
            cardStatusUpdateLiveData.postValue(ApiResponse.Error(ExceptionHandler.handleRetrofitException(e)))
        }
    }

    val incompleteCardDeleteData: LiveData<ApiResponse<String>>
        get() = incompleteCardDeleteLiveData

    private val incompleteCardDeleteLiveData = MutableLiveData<ApiResponse<String>>()

    suspend fun deleteIncompleteCard(card: Card) {
        incompleteCardDeleteLiveData.postValue(ApiResponse.Loading())
        try {
            cardsDao.deleteCardById(card.created_at)
            incompleteCardDeleteLiveData.postValue(ApiResponse.Success("Card deleted successfully"))
        } catch (e : Exception) {
            incompleteCardDeleteLiveData.postValue(ApiResponse.Error(ExceptionHandler.handleRetrofitException(e)))
        }
    }

    val cardSubmitData: LiveData<ApiResponse<BaseResponse>>
        get() = cardSubmitLiveData

    private val cardSubmitLiveData = MutableLiveData<ApiResponse<BaseResponse>>()

    suspend fun submitCard(cardData: RequestBody) {
        cardSubmitLiveData.postValue(ApiResponse.Loading())
        try {
            val result = apiService.submitCard(cardData)
            println(result)
            println(result.body())
            if (result.body() != null) {
                cardSubmitLiveData.postValue(ApiResponse.Success(result.body()))
            } else {
                cardSubmitLiveData.postValue(ApiResponse.Error(ApiUtils.getMessageFromErrorBody(result.errorBody())))
            }
        } catch (e : Exception) {
            e.printStackTrace()
            cardSubmitLiveData.postValue(ApiResponse.Error(ExceptionHandler.handleRetrofitException(e)))
        }
    }

    val cardDeleteData: LiveData<ApiResponse<BaseResponse>>
        get() = cardDeleteLiveData

    private val cardDeleteLiveData = MutableLiveData<ApiResponse<BaseResponse>>()

    suspend fun deleteCard(card: Card) {
        cardDeleteLiveData.postValue(ApiResponse.Loading())
        try {
            val postParam = JSONObject()
            postParam.put("id", card._id)
            val JSON: MediaType = "application/json; charset=utf-8".toMediaType()
            val body: RequestBody = postParam.toString().toRequestBody(JSON)

            val result = apiService.deleteCard(UserDetails.getUserToken(), body)
            println(result)
            if (result.body() != null) {
                cardDeleteLiveData.postValue(ApiResponse.Success(result.body()))
            } else {
                cardDeleteLiveData.postValue(ApiResponse.Error(ApiUtils.getMessageFromErrorBody(result.errorBody())))
            }
        } catch (e : Exception) {
            e.printStackTrace()
            cardDeleteLiveData.postValue(ApiResponse.Error(ExceptionHandler.handleRetrofitException(e)))
        }
    }

    val allCardsData: LiveData<ApiResponse<CardsDataList>>
        get() = allCardsLiveData

    private val allCardsLiveData = MutableLiveData<ApiResponse<CardsDataList>>()

    suspend fun getAllCards() {
        allCardsLiveData.postValue(ApiResponse.Loading())
        try {
            val result = apiService.getAllCards()
            val incompleteCards = IncompleteCardsHelper.transformToCardsDataList(cardsDao.getAllCards(), calculateTotalPages(cardsDao.getTotalCount(), PagingUtil.PAGE_SIZE), 0)

            if (result.body() != null) {
                result.body()?.data?.addAll(incompleteCards.data)
                allCardsLiveData.postValue(ApiResponse.Success(result.body()))
            } else {
                allCardsLiveData.postValue(ApiResponse.Error(ApiUtils.getMessageFromErrorBody(result.errorBody())))
            }
        } catch (e : Exception) {
            allCardsLiveData.postValue(ApiResponse.Error(ExceptionHandler.handleRetrofitException(e)))
        }
    }

    val queriedCardsData: LiveData<ApiResponse<CardsDataList>>
        get() = queriedCardsLiveData

    private val queriedCardsLiveData = MutableLiveData<ApiResponse<CardsDataList>>()

    suspend fun getCardByUniqueNumber(uNumber: String) {
        queriedCardsLiveData.postValue(ApiResponse.Loading())
        try {
            val result = apiService.getCardByUniqueNumber(UserDetails.getUserToken(), uNumber)
            if (result.body() != null) {
                queriedCardsLiveData.postValue(ApiResponse.Success(result.body()))
            } else {
                queriedCardsLiveData.postValue(ApiResponse.Error(ApiUtils.getMessageFromErrorBody(result.errorBody())))
            }
        } catch (e : Exception) {
            queriedCardsLiveData.postValue(ApiResponse.Error(ExceptionHandler.handleRetrofitException(e)))
        }
    }

    val byStatusCardsData: LiveData<ApiResponse<CardsDataList>>
        get() = byStatusCardsLiveData

    private val byStatusCardsLiveData = MutableLiveData<ApiResponse<CardsDataList>>()

    suspend fun getCardsByStatus(status: String, limit: Int) {
        byStatusCardsLiveData.postValue(ApiResponse.Loading())
        try {
            val result = apiService.getCardsByStatus(UserDetails.getUserToken(), status, limit)
            if (result.body() != null) {
                byStatusCardsLiveData.postValue(ApiResponse.Success(result.body()))
            } else {
                byStatusCardsLiveData.postValue(ApiResponse.Error(ApiUtils.getMessageFromErrorBody(result.errorBody())))
            }
        } catch (e : Exception) {
            byStatusCardsLiveData.postValue(ApiResponse.Error(ExceptionHandler.handleRetrofitException(e)))
        }
    }

    val cardResubmitData: LiveData<ApiResponse<BaseResponse>>
        get() = cardResubmitLiveData

    private val cardResubmitLiveData = MutableLiveData<ApiResponse<BaseResponse>>()

    suspend fun resubmitCard(requestBody: RequestBody) {
        cardResubmitLiveData.postValue(ApiResponse.Loading())
        try {
            val result = apiService.resubmitCard(requestBody)
            println(result)
            if (result.body() != null) {
                cardResubmitLiveData.postValue(ApiResponse.Success(result.body()))
            } else {
                cardResubmitLiveData.postValue(ApiResponse.Error(ApiUtils.getMessageFromErrorBody(result.errorBody())))
            }
        } catch (e : Exception) {
            e.printStackTrace()
            cardResubmitLiveData.postValue(ApiResponse.Error(ExceptionHandler.handleRetrofitException(e)))
        }
    }

    suspend fun getIncompletePreviousCardsCount(): Int {
        return cardsDao.getPreviousCardsCount(Common.getTodayDate())
    }

    val cardDetailsData: LiveData<ApiResponse<CardDetailsData>>
        get() = _cardDetailsData

    private val _cardDetailsData = MutableLiveData<ApiResponse<CardDetailsData>>()

    suspend fun getCardById(id: String) {
        _cardDetailsData.postValue(ApiResponse.Loading())
        try {
            val result = apiService.getCardById(id)
            val body = result.body()
            println(body)
            if (body != null) {
                if (body.status == Constants.STATUS_SUCCESS) {
                    _cardDetailsData.postValue(ApiResponse.Success(body))
                } else {
                    _cardDetailsData.postValue(ApiResponse.Error(body.message.toString()))
                }
            } else {
                _cardDetailsData.postValue(ApiResponse.Error(ApiUtils.getMessageFromErrorBody(result.errorBody())))
            }
        } catch (e : Exception) {
            _cardDetailsData.postValue(ApiResponse.Error(ExceptionHandler.handleRetrofitException(e)))
        }
    }
}