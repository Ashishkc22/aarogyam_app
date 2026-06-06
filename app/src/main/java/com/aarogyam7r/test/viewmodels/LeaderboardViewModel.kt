package com.aarogyam7r.test.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aarogyam7r.test.models.leaderboard.MembersLeaderboardDataList
import com.aarogyam7r.test.models.leaderboard.TeamsLeaderboardDataList
import com.aarogyam7r.test.repository.ApiResponse
import com.aarogyam7r.test.repository.LeaderboardRepository
import com.aarogyam7r.test.repository.LeaderboardRepository.Period
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LeaderboardViewModel @Inject constructor(private val repository: LeaderboardRepository) : ViewModel() {

    val membersLeaderboardData: LiveData<ApiResponse<MembersLeaderboardDataList>>
        get() = repository.membersLeaderboardData

    fun getMembersLeaderboard(period: Period) {
        viewModelScope.launch {
            repository.getMembersLeaderboard(period)
        }
    }

    val teamsLeaderboardData: LiveData<ApiResponse<TeamsLeaderboardDataList>>
        get() = repository.teamsLeaderboardData

    fun getOtherTeamsLeaderboard(period: Period) {
        viewModelScope.launch {
            repository.getOtherTeamsLeaderboard(period)
        }
    }
}