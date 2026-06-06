package com.aarogyam7r.test.models.address

import androidx.room.ColumnInfo
import java.io.Serializable

data class Location(
    @ColumnInfo("location__v")
    val __v: Int,
    @ColumnInfo("location_id")
    val _id: String,
    @ColumnInfo("location_active")
    val active: Boolean,
    @ColumnInfo("location_name")
    val name: String,
    val grams: List<Location>?,
    @ColumnInfo("location_gram_id")
    val gram_id: String?,
): Serializable {
    constructor(
        _id: String,
    ) : this(-1, _id, true, "", null, "")
}