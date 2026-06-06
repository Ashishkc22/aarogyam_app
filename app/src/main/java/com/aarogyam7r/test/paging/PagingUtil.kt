package com.aarogyam7r.test.paging

import androidx.paging.PagingConfig

object PagingUtil {

    const val PAGE_SIZE = 10

    fun getPagingConfig() = PagingConfig(
        pageSize = PAGE_SIZE,
        prefetchDistance = 3* PAGE_SIZE,
        initialLoadSize = 2* PAGE_SIZE
    )
}