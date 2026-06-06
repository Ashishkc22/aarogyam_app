package com.aarogyam7r.test.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aarogyam7r.test.models.BaseResponse
import com.aarogyam7r.test.models.address.Location
import com.aarogyam7r.test.models.address.MyLocation
import com.aarogyam7r.test.models.leaderboard.MembersLeaderboardDataList
import com.aarogyam7r.test.models.leaderboard.TeamsLeaderboardDataList
import com.aarogyam7r.test.models.reset_password.CodeSentData
import com.aarogyam7r.test.models.reset_password.CodeVerifyData
import com.aarogyam7r.test.models.reset_password.PasswordChangeData
import com.aarogyam7r.test.models.user.UserData
import com.aarogyam7r.test.repository.ApiResponse
import com.aarogyam7r.test.repository.AuthRepository
import com.aarogyam7r.test.repository.LeaderboardRepository
import com.aarogyam7r.test.repository.LeaderboardRepository.Period
import com.aarogyam7r.test.repository.UserRepository
import com.aarogyam7r.test.utils.enums.LocationType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UserViewModel @Inject constructor(private val repository: UserRepository) : ViewModel() {

    val userData: LiveData<ApiResponse<UserData>>
        get() = repository.userData

    fun getDetails() {
        viewModelScope.launch {
            repository.getDetails()
        }
    }

    val updateLocationData: LiveData<ApiResponse<BaseResponse>>
        get() = repository.updateLocationData

    fun updateLocation(
        state: String,
        district: Location,
        janpad: Location,
        gramPanchayat: Location?,
        gram: Location?,
        tehsil: Location,
        locationType: LocationType,
        area: String,
        pinCode: String?,
        mapLink: String?,
    ) {
        viewModelScope.launch {
            repository.updateLocation(state, district, janpad, gramPanchayat, gram, tehsil, locationType, area, pinCode, mapLink)
        }
    }

    fun getMyLocationLocal(callback: (MyLocation?) -> Unit) {
        viewModelScope.launch {
            callback(repository.getMyLocationLocal())
        }
    }

    fun updateMyLocationLocal(myLocation: MyLocation, callback: () -> Unit) {
        viewModelScope.launch {
            repository.updateMyLocationLocal(myLocation)
            callback()
        }
    }
}