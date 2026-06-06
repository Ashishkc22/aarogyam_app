package com.aarogyam7r.test.models.cards

import androidx.room.ColumnInfo
import java.io.Serializable

data class CardPlanValidity(
    @ColumnInfo("plan_validity_type")
    val type: String,
    @ColumnInfo("plan_validity_value")
    val value: Int
): Serializable