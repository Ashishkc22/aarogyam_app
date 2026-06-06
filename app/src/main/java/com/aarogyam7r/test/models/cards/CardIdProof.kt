package com.aarogyam7r.test.models.cards

import androidx.room.ColumnInfo
import java.io.Serializable

data class CardIdProof(
    @ColumnInfo("id_proof_type")
    val type: String,
    @ColumnInfo("id_proof_value")
    val value: String
): Serializable