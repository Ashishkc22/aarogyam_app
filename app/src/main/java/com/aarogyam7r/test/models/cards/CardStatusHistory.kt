package com.aarogyam7r.test.models.cards

import java.io.Serializable

data class CardStatusHistory(
    val created_at: Long,
    val previous_status: String,
    val updated_by: CardStatusUpdatedBy,
    val updated_status: String
): Serializable