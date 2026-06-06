package com.aarogyam7r.test.models.leaderboard

data class MembersLeaderboardDataList(
    val `data`: List<MemberLeaderboardData>,
    val status: String,
    val message: String?
)