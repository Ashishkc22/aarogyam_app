package com.aarogyam7r.test.models.cards

data class CardUpdateData(
    val `data`: Data,
    val message: String,
    val status: String
) {
    data class Data(
        val __v: Int,
        val _id: String,
        val area: String,
        val birth_year: String,
        val card_type: String,
        val created_at: Long,
        val created_by: String,
        val created_by_name: String,
        val created_by_uid: String,
        val district: String,
        val emergency_contact: String,
        val expiry_date: Long,
        val expiry_years: Int,
        val family_members: List<Any>,
        val father_husband_name: String,
        val gender: String,
        val gram: String,
        val gramPanchayat: String,
        val id_proof: CardIdProof,
        val image: String,
        val issue_date: String,
        val janpad: String,
        val name: String,
        val phone: String,
        val plan_validity: CardPlanValidity,
        val pwd: Boolean,
        val received_amount: Int,
        val remaining_amount: Int,
        val s_no: String,
        val state: String,
        val status: String,
        val status_history: List<CardStatusHistory>,
        val status_updated_at: String,
        val tehsil: String,
        val total_price_after_discount: Int,
        val total_price_before_discount: Int,
        val unique_number: String
    )
}