package com.aarogyam7r.test.models.leaderboard

data class MemberLeaderboardData(
    val claim_enabled: Boolean,
    val location: String,
    val name: String,
    val rank: Int,
    val ratio: Int,
    val score: Int,
    val uid: String
)