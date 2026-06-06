package com.aarogyam7r.test.models.address

data class SelectedAddress(
    var state: String?,
    var district: String?,
    var janpad: String?,
    var gramPanchayat: String?,
    var tehsil: String?,
    var isVillage: Boolean?,
    var city: String?,
    var mapLink: String?,
    var pincode: String?,
    var districtId: String?,
    var janpadId: String?
) {
    constructor() : this(null, null, null, null, null, null, null, null, null, null, null)

    fun clear() {
        state = null
        district = null
        janpad = null
        gramPanchayat = null
        tehsil = null
        isVillage = null
        city = null
        mapLink = null
        pincode = null
        districtId = null
        janpadId = null
    }
}