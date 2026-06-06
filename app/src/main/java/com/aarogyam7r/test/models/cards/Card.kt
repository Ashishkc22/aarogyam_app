package com.aarogyam7r.test.models.cards

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey
import com.aarogyam7r.test.models.address.Location
import com.aarogyam7r.test.utils.enums.LocationType
import java.io.Serializable

@Entity(tableName = "cards")
data class Card(
    val __v: Int,
    val _id: String,
    val address: String,
    val area: String?,
    val birth_year: String,
    val blood_group: String,
    @PrimaryKey val created_at: Long,
    val created_by_uid: String,
    val discard_reason: String,
    @Embedded(prefix = "district_") val district: Location?,
    @Embedded(prefix = "gram_") val gram: Location?,
    @Embedded(prefix = "gramPanchayat_") val gramPanchayat: Location?,
    val emergency_contact: String,
    val expiry: String,
    val expiry_date: Long,
    val expiry_years: Int,
    val father_husband_name: String,
    val gender: String,
    @Embedded val id_proof: CardIdProof?,
    val image: String,
    val uncropped_adhar_image: String = "",
    val issue_date: String,
    val name: String,
    val phone: String,
    val s_no: String,
    @Embedded(prefix = "state_") val state: Location?,
    val status: String,
    @Embedded(prefix = "tehsil_") val tehsil: Location?,
    val unique_number: String,
    @Embedded(prefix = "janpad_") val janpad: Location?,
    val villOrCity: LocationType?,
    val date: String? = null,
    val family_members: List<CardFamilyMember>? = null,
    val total_price_before_discount: Int? = null,
    val total_price_after_discount: Int? = null,
    val received_amount: Int? = null,
    val remaining_amount: Int? = null,
    val card_type: String? = null,
    @Embedded val plan_validity: CardPlanValidity? = null,
    val abha_id: String? = null,
    val notes: String? = null,
    val pwd: Boolean? = null,
    val view_type: String? = null,
) : Serializable {
    @Ignore
    val status_history: List<CardStatusHistory>? = null
    @Ignore
    var delivery_date: String? = null
    @Ignore
    val created_by: Any? = null
}

