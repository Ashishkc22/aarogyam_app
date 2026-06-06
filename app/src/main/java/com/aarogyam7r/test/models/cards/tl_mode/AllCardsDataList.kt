package com.aarogyam7r.test.models.cards.tl_mode

import com.aarogyam7r.test.models.cards.Card

data class AllCardsDataList(
    val `data`: List<Card>,
    val status: String,
    val message: String?
)