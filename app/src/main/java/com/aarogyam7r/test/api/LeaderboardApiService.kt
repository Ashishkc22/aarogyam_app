package com.aarogyam7r.test.api

import com.aarogyam7r.test.models.leaderboard.MembersLeaderboardDataList
import com.aarogyam7r.test.models.leaderboard.TeamsLeaderboardDataList
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface LeaderboardApiService {

    @GET("/dashboard/get-my-leaderboard")
    suspend fun getMembersLeaderboard(
        @Query("period") period: String,
        @Query("isTeam") isTeam: Boolean = true
    ): Response<MembersLeaderboardDataList>

    @GET("/dashboard/get-my-leaderboard")
    suspend fun getOtherTeamsLeaderboard(
        @Query("period") period: String
    ): Response<TeamsLeaderboardDataList>
}