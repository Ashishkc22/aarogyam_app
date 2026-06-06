package com.aarogyam7r.test.localdb

import androidx.room.TypeConverter
import com.aarogyam7r.test.models.address.Location
import com.aarogyam7r.test.models.cards.CardFamilyMember
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class DbConverters {

    private val gson = Gson()

    @TypeConverter
    fun fromFamilyMembersList(familyMembers: List<CardFamilyMember>?): String? {
        return gson.toJson(familyMembers)
    }

    @TypeConverter
    fun toFamilyMembersList(familyMembersString: String?): List<CardFamilyMember>? {
        return if (familyMembersString.isNullOrEmpty()) {
            emptyList()
        } else {
            val listType = object : TypeToken<List<CardFamilyMember>>() {}.type
            gson.fromJson(familyMembersString, listType)
        }
    }

    @TypeConverter
    fun fromGramList(value: List<Location>?): String {
        return Gson().toJson(value)
    }

    @TypeConverter
    fun toGramList(value: String): List<Location>? {
        val listType = object : TypeToken<List<Location>>() {}.type
        return Gson().fromJson(value, listType)
    }
}
