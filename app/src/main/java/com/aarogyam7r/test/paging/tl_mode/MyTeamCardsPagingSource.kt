package com.aarogyam7r.test.paging.tl_mode

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.aarogyam7r.test.api.TLModeApiService
import com.aarogyam7r.test.models.cards.CardsData
import com.aarogyam7r.test.utils.enums.CardsDataType

class MyTeamCardsPagingSource(
    private val apiService: TLModeApiService,
    private val cardsDataType: CardsDataType
) : PagingSource<Int, CardsData>() {

    override fun getRefreshKey(state: PagingState<Int, CardsData>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            state.closestPageToPosition(anchorPosition)?.prevKey?.plus(1) ?: state.closestPageToPosition(anchorPosition)?.nextKey?.minus(1)
        }
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, CardsData> {
        return try {
            val page = params.key ?: 1

            val response = if (cardsDataType == CardsDataType.ALL) {
                apiService.getCards(null, page)
            } else {
                apiService.getCards(cardsDataType.name, page)
            }

            LoadResult.Page(
                data = response.data,
                prevKey = if (page == 1) null else page - 1,
                nextKey = if (response.data.isEmpty()) null else page + 1
            )
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }


}