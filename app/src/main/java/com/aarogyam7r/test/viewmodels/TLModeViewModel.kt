package com.aarogyam7r.test.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.aarogyam7r.test.models.cards.CardsData
import com.aarogyam7r.test.models.cards.tl_mode.AllCardsDataList
import com.aarogyam7r.test.repository.ApiResponse
import com.aarogyam7r.test.repository.TLModeRepository
import com.aarogyam7r.test.utils.enums.CardsDataType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TLModeViewModel @Inject constructor(private val repository: TLModeRepository) : ViewModel() {

    fun getCards(cardsDataType: CardsDataType): Flow<PagingData<CardsData>> {
        return repository.getCards(cardsDataType)
            .cachedIn(viewModelScope)
    }

    val pendingCardsData: LiveData<ApiResponse<AllCardsDataList>>
        get() = repository.pendingCardsData

    fun getPendingCards() {
        viewModelScope.launch {
            repository.getPendingCards()
        }
    }
}