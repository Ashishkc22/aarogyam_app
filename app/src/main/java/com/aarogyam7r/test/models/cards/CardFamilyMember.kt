package com.aarogyam7r.test.models.cards

import java.io.Serializable

data class CardFamilyMember(
    var name: String,
    var birth_year: String,
    var gender: String,
    var relation: String
): Serializable
