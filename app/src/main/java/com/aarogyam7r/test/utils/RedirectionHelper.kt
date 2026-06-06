package com.aarogyam7r.test.utils

import com.aarogyam7r.test.models.cards.Card
import com.aarogyam7r.test.paging.cards.CardsPagingSource
import com.aarogyam7r.test.utils.enums.CardsDataType

object RedirectionHelper {

    var printReceipt = false
    var cardToPrint: Card? = null
    var currentCardsDataType: CardsDataType = CardsDataType.SUBMITTED
    var refreshCards = false
    var refreshLeaderboardData = false
}