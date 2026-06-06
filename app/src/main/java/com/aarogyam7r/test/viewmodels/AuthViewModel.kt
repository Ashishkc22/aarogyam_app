package com.aarogyam7r.test.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aarogyam7r.test.models.leaderboard.MembersLeaderboardDataList
import com.aarogyam7r.test.models.leaderboard.TeamsLeaderboardDataList
import com.aarogyam7r.test.models.reset_password.CodeSentData
import com.aarogyam7r.test.models.reset_password.CodeVerifyData
import com.aarogyam7r.test.models.reset_password.PasswordChangeData
import com.aarogyam7r.test.repository.ApiResponse
import com.aarogyam7r.test.repository.AuthRepository
import com.aarogyam7r.test.repository.LeaderboardRepository
import com.aarogyam7r.test.repository.LeaderboardRepository.Period
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(private val repository: AuthRepository) : ViewModel() {

    val passwordResetCodeSendData: LiveData<ApiResponse<CodeSentData>>
        get() = repository.passwordResetCodeSendData

    fun sendPasswordResetCode(email: String) {
        viewModelScope.launch {
            repository.sendPasswordResetCode(email)
        }
    }

    val passwordResetCodeVerifyData: LiveData<ApiResponse<CodeVerifyData>>
        get() = repository.passwordResetCodeVerifyData

    fun verifyPasswordResetCode(email: String, otp: String) {
        viewModelScope.launch {
            repository.verifyPasswordResetCode(email, otp)
        }
    }

    val passwordChangeData: LiveData<ApiResponse<PasswordChangeData>>
        get() = repository.passwordChangeData

    fun changePassword(password: String, token: String) {
        viewModelScope.launch {
            repository.changePassword(password, token)
        }
    }
}