package com.aarogyam7r.test.models.cards

import java.io.Serializable

data class CardStatusUpdatedBy(
    val name: String,
    val phone: String,
    val uid: String
): Serializable