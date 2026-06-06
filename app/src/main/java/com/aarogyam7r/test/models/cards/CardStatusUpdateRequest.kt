package com.aarogyam7r.test.models.cards

data class CardStatusUpdateRequest(
    val id: String,
    val status: String,
    val discard_reason: String?,
)

