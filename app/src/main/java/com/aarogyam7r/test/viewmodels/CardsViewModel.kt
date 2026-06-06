package com.aarogyam7r.test.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.aarogyam7r.test.models.BaseResponse
import com.aarogyam7r.test.models.cards.Card
import com.aarogyam7r.test.models.cards.CardDetailsData
import com.aarogyam7r.test.models.cards.CardUpdateData
import com.aarogyam7r.test.models.cards.CardsCount
import com.aarogyam7r.test.models.cards.CardsData
import com.aarogyam7r.test.models.cards.CardsDataList
import com.aarogyam7r.test.paging.cards.CardsPagingSource
import com.aarogyam7r.test.repository.ApiResponse
import com.aarogyam7r.test.repository.CardsRepository
import com.aarogyam7r.test.utils.enums.CardsDataType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.RequestBody
import javax.inject.Inject

@HiltViewModel
class CardsViewModel @Inject constructor(private val repository: CardsRepository) : ViewModel() {

    fun getCards(dataType: CardsDataType): Flow<PagingData<CardsData>> {
        return repository.getCards(dataType)
            .cachedIn(viewModelScope)
    }

    val cardsCountData: LiveData<ApiResponse<CardsCount>>
        get() = repository.cardsCountData

    fun getCardsCount() {
        viewModelScope.launch {
            repository.getCardsCount()
        }
    }

    val cardInsertData: LiveData<ApiResponse<String>>
        get() = repository.cardInsertData

    fun insertIncompleteCard(card: Card) {
        viewModelScope.launch {
            repository.insertIncompleteCard(card)
        }
    }

    val cardUpdateData: LiveData<ApiResponse<String>>
        get() = repository.cardUpdateData

    fun updateIncompleteCard(card: Card) {
        viewModelScope.launch {
            repository.updateIncompleteCard(card)
        }
    }

    suspend fun isIncompleteCardExists(card: Card): Boolean {
        if (card.id_proof!!.value.isBlank()) {
            return false
        }
        return repository.checkIncompleteCardExists(card)
    }

    val cardStatusUpdateData: LiveData<ApiResponse<CardUpdateData>>
        get() = repository.cardStatusUpdateData

    fun updateCardStatus(cardId: String, newStatus: String, discardReason: String? = null) {
        viewModelScope.launch {
            repository.updateCardStatus(cardId, newStatus, discardReason)
        }
    }

    val incompleteCardDeleteData: LiveData<ApiResponse<String>>
        get() = repository.incompleteCardDeleteData

    fun deleteIncompleteCard(card: Card) {
        viewModelScope.launch {
            repository.deleteIncompleteCard(card)
        }
    }

    val cardSubmitData: LiveData<ApiResponse<BaseResponse>>
        get() = repository.cardSubmitData

    fun submitCard(cardData: RequestBody) {
        viewModelScope.launch {
            repository.submitCard(cardData)
        }
    }

    val cardDeleteData: LiveData<ApiResponse<BaseResponse>>
        get() = repository.cardDeleteData

    fun deleteCard(card: Card) {
        viewModelScope.launch {
            repository.deleteCard(card)
        }
    }

    val allCardsData: LiveData<ApiResponse<CardsDataList>>
        get() = repository.allCardsData

    fun getAllCards() {
        viewModelScope.launch {
            repository.getAllCards()
        }
    }

    val queriedCardsData: LiveData<ApiResponse<CardsDataList>>
        get() = repository.queriedCardsData

    fun getCardByUniqueNumber(uNumber: String) {
        viewModelScope.launch {
            repository.getCardByUniqueNumber(uNumber)
        }
    }

    val byStatusCardsData: LiveData<ApiResponse<CardsDataList>>
        get() = repository.byStatusCardsData

    fun getCardsByStatus(status: String, limit: Int) {
        viewModelScope.launch {
            repository.getCardsByStatus(status, limit)
        }
    }

    val cardResubmitData: LiveData<ApiResponse<BaseResponse>>
        get() = repository.cardResubmitData

    fun resubmitCard(cardData: RequestBody) {
        viewModelScope.launch {
            repository.resubmitCard(cardData)
        }
    }

    fun getIncompletePreviousCardsCount(callback: (Int) -> Unit) {
        viewModelScope.launch {
            val result = repository.getIncompletePreviousCardsCount()

            withContext(Dispatchers.Main) {
                callback(result)
            }
        }
    }

    val cardDetailsData: LiveData<ApiResponse<CardDetailsData>>
        get() = repository.cardDetailsData

    fun getCardById(id: String) {
        viewModelScope.launch {
            repository.getCardById(id)
        }
    }
}