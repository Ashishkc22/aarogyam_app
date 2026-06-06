package com.aarogyam7r.test.models.address

import com.aarogyam7r.test.utils.enums.LocationType

//Need to pass ids
data class VillageLocationUpdateRequestBody(
    val state: String,
    val district: String,
    val janpad: String,
    val gramPanchayat: String,
    val gram: String,
    val tehsil: String,
    val locationType: LocationType,
    val pinCode: String?,
    val mapLink: String?,
)