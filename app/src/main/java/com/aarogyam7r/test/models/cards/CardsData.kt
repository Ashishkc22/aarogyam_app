package com.aarogyam7r.test.models.cards

data class CardsData(
    val count: Int,
    var `data`: List<Card>,
    val date: String,
    var areCardsHidden: Boolean = false
)