package com.aarogyam7r.test.models.cards

data class CardsDataList(
    val `data`: ArrayList<CardsData>,
    val page_number: String,
    val total_pages: Int?,
    val status: String,
    val message: String? = null
)