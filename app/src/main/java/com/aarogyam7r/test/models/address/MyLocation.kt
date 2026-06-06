package com.aarogyam7r.test.models.address

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.aarogyam7r.test.utils.enums.LocationType
import java.io.Serializable

@Entity(tableName = "my_location")
data class MyLocation(
    @Embedded(prefix = "district_") var current_district: Location?,
    @Embedded(prefix = "gram_panchayat_") var current_gram_panchayat: Location?,
    @Embedded(prefix = "gram_") var current_gram: Location?,
    @Embedded(prefix = "janpad_") var current_janpad: Location?,
    @Embedded(prefix = "tehsil_") var current_tehsil: Location?,
    var current_location_type: LocationType?,
    var current_maplink: String?,
    var current_pincode: String?,
    var current_area: String?,
    var current_state: String,
    @PrimaryKey
    val id: Int = 1
): Serializable {
    fun toAddress(): String {
        if (current_district == null) {
            return ""
        }
        val state = "MP"

        return if (current_location_type == LocationType.Village) {
            current_gram?.name + ", \n" + current_tehsil?.name + ", " + current_district?.name + ", " + state
        } else {
            if (current_area.isNullOrBlank()) {
                current_tehsil?.name + ", " + current_district?.name + ", " + state
            } else {
                current_area + ", \n" + current_tehsil?.name + ", " + current_district?.name + ", " + state
            }
        }
    }

    fun isAddressSelected(): Boolean {
        return !toAddress().isBlank()
    }
}