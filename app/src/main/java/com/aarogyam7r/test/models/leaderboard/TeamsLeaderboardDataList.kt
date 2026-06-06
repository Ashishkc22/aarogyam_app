package com.aarogyam7r.test.models.leaderboard

data class TeamsLeaderboardDataList(
    val `data`: List<Data>,
    val status: String
) {
    data class Id(
        val district: String,
        val team_leader_id: String
    )

    data class Data(
        val _id: Id,
        val card: Card,
        val userIds: List<String>
    )

    data class Card(
        val _id: String?,
        val deliveredCount: Int,
        val ratio: Double,
        val totalCount: Int
    )
}