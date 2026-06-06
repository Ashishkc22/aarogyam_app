package com.aarogyam7r.test.repository

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.aarogyam7r.test.api.AddressApiService
import com.aarogyam7r.test.api.LeaderboardApiService
import com.aarogyam7r.test.models.address.LocationsList
import com.aarogyam7r.test.models.leaderboard.MembersLeaderboardDataList
import com.aarogyam7r.test.models.leaderboard.TeamsLeaderboardDataList
import com.aarogyam7r.test.utils.ApiUtils
import com.aarogyam7r.test.utils.Constants
import com.aarogyam7r.test.utils.ExceptionHandler
import javax.inject.Inject

class LeaderboardRepository @Inject constructor(private val apiService: LeaderboardApiService) {

    enum class Period {
        TODAY,
        WEEK,
        MONTH,
        ALL_TIME
    }

    val membersLeaderboardData: LiveData<ApiResponse<MembersLeaderboardDataList>>
        get() = membersLeaderboardLiveData

    private val membersLeaderboardLiveData = MutableLiveData<ApiResponse<MembersLeaderboardDataList>>()

    suspend fun getMembersLeaderboard(period: Period) {
        membersLeaderboardLiveData.postValue(ApiResponse.Loading())
        try {
            val result = apiService.getMembersLeaderboard(period.name)
            if (result.body() != null) {
                membersLeaderboardLiveData.postValue(ApiResponse.Success(result.body()))
            } else {
                membersLeaderboardLiveData.postValue(ApiResponse.Error(ApiUtils.getMessageFromErrorBody(result.errorBody())))
            }
        } catch (e : Exception) {
            membersLeaderboardLiveData.postValue(ApiResponse.Error(ExceptionHandler.handleRetrofitException(e)))
        }
    }

    val teamsLeaderboardData: LiveData<ApiResponse<TeamsLeaderboardDataList>>
        get() = teamsLeaderboardLiveData

    private val teamsLeaderboardLiveData = MutableLiveData<ApiResponse<TeamsLeaderboardDataList>>()

    suspend fun getOtherTeamsLeaderboard(period: Period) {
        teamsLeaderboardLiveData.postValue(ApiResponse.Loading())
        try {
            val result = apiService.getOtherTeamsLeaderboard(period.name)
            if (result.body() != null) {
                teamsLeaderboardLiveData.postValue(ApiResponse.Success(result.body()))
            } else {
                teamsLeaderboardLiveData.postValue(ApiResponse.Error(ApiUtils.getMessageFromErrorBody(result.errorBody())))
            }
        } catch (e : Exception) {
            teamsLeaderboardLiveData.postValue(ApiResponse.Error(ExceptionHandler.handleRetrofitException(e)))
        }
    }
}