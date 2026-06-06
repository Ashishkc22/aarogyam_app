package com.aarogyam7r.test.models.address

import com.aarogyam7r.test.utils.enums.LocationType
import retrofit2.http.Query

//Need to pass ids
data class CityLocationUpdateRequestBody(
    val state: String,
    val district: String,
    val janpad: String,
    val tehsil: String,
    val locationType: LocationType,
    val area: String,
    val pinCode: String?,
    val mapLink: String?,
)