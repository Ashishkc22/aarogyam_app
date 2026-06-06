package com.aarogyam7r.test.paging.cards

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.aarogyam7r.test.api.CardsApiService
import com.aarogyam7r.test.helpers.UserDetails
import com.aarogyam7r.test.localdb.dao.CardsDao
import com.aarogyam7r.test.models.cards.CardsData
import com.aarogyam7r.test.paging.PagingUtil
import com.aarogyam7r.test.utils.IncompleteCardsHelper.calculateTotalPages
import com.aarogyam7r.test.utils.IncompleteCardsHelper.transformToCardsDataList
import com.aarogyam7r.test.utils.enums.CardsDataType

class CardsPagingSource(
    private val cardsDao: CardsDao,
    private val apiService: CardsApiService,
    private val dataType: CardsDataType
) : PagingSource<Int, CardsData>() {

    override fun getRefreshKey(state: PagingState<Int, CardsData>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            state.closestPageToPosition(anchorPosition)?.prevKey?.plus(1) ?: state.closestPageToPosition(anchorPosition)?.nextKey?.minus(1)
        }
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, CardsData> {
        return try {
            val position = params.key ?: 0

            val response = if (dataType != CardsDataType.INCOMPLETE) {
                apiService.getCards(dataType.name, position)
            } else {
                val cards = cardsDao.getCards(position * PagingUtil.PAGE_SIZE, PagingUtil.PAGE_SIZE)
                transformToCardsDataList(cards, calculateTotalPages(cardsDao.getTotalCount(), PagingUtil.PAGE_SIZE), position)
            }

            println("Cards Response: $response")

            LoadResult.Page(
                data = response.data,
                prevKey = if (position == 0) null else position - 1,
                nextKey = if (response.data.isEmpty()) null else position + 1
            )
        } catch (e: Exception) {
            println(e.message)
            e.printStackTrace()
            LoadResult.Error(e)
        }
    }


}