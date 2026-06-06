package com.aarogyam7r.test.models.cards

import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey
import com.aarogyam7r.test.R
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "cards_count")
data class CardsCount(
    val delivered: Int,
    val others: Int,
    val status: String,
    val submitted: Int,
    val total: Int,
    var incomplete: Int = 0,
    val received: Int = 0,
    val discarded: Int = 0,
    @PrimaryKey
    val static_id: Int = 0
) {
    @Ignore
    var textAlpha: Float = 1.0F
}