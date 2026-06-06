package com.aarogyam7r.test.repository

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.aarogyam7r.test.api.UserApiService
import com.aarogyam7r.test.localdb.dao.MyLocationDao
import com.aarogyam7r.test.models.BaseResponse
import com.aarogyam7r.test.models.address.CityLocationUpdateRequestBody
import com.aarogyam7r.test.models.address.Location
import com.aarogyam7r.test.models.address.MyLocation
import com.aarogyam7r.test.models.address.VillageLocationUpdateRequestBody
import com.aarogyam7r.test.models.user.UserData
import com.aarogyam7r.test.utils.ApiUtils
import com.aarogyam7r.test.utils.Constants
import com.aarogyam7r.test.utils.ExceptionHandler
import com.aarogyam7r.test.utils.enums.LocationType
import javax.inject.Inject

class UserRepository @Inject constructor(
    private val apiService: UserApiService,
    private val myLocationDao: MyLocationDao,
) {

    val userData: LiveData<ApiResponse<UserData>>
        get() = userLiveData

    private val userLiveData = MutableLiveData<ApiResponse<UserData>>()

    suspend fun getDetails() {
        userLiveData.let { liveData ->
            liveData.postValue(ApiResponse.Loading())
            try {
                val result = apiService.getDetails()
                val body = result.body()

                if (body != null) {
                    if (body.status == Constants.STATUS_SUCCESS) {
                        liveData.postValue(ApiResponse.Success(body))
                    } else {
                        liveData.postValue(ApiResponse.Error(body.message.toString()))
                    }
                } else {
                    liveData.postValue(ApiResponse.Error(ApiUtils.getMessageFromErrorBody(result.errorBody())))
                }
            } catch (e: Exception) {
                liveData.postValue(ApiResponse.Error(ExceptionHandler.handleRetrofitException(e)))
            }
        }
    }

    val updateLocationData: LiveData<ApiResponse<BaseResponse>>
        get() = _updateLocationData

    private val _updateLocationData = MutableLiveData<ApiResponse<BaseResponse>>()

    suspend fun updateLocation(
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
        _updateLocationData.let { liveData ->
            liveData.postValue(ApiResponse.Loading())
            try {
                val result = if (locationType == LocationType.Village) {
                    apiService.updateVillageLocation(
                        VillageLocationUpdateRequestBody(
                            state,
                            district._id,
                            janpad._id,
                            gramPanchayat!!._id,
                            gramPanchayat.gram_id.toString(),
                            tehsil._id,
                            locationType,
                            pinCode,
                            mapLink
                        )
                    )
                } else {
                    apiService.updateCityLocation(
                        CityLocationUpdateRequestBody(
                            state,
                            district._id,
                            janpad._id,
                            tehsil._id,
                            locationType,
                            area,
                            pinCode,
                            mapLink
                        )
                    )
                }
                val body = result.body()

                if (body != null) {
                    myLocationDao.insert(
                        MyLocation(
                            current_district = district,
                            current_area = area,
                            current_gram = gram,
                            current_state = state,
                            current_maplink = mapLink,
                            current_janpad = janpad,
                            current_tehsil = tehsil,
                            current_pincode = pinCode,
                            current_location_type = locationType,
                            current_gram_panchayat = gramPanchayat
                        )
                    )
                    liveData.postValue(ApiResponse.Success(body))
                } else {
                    liveData.postValue(ApiResponse.Error(ApiUtils.getMessageFromErrorBody(result.errorBody())))
                }
            } catch (e: Exception) {
                liveData.postValue(ApiResponse.Error(ExceptionHandler.handleRetrofitException(e)))
            }
        }
    }

    suspend fun getMyLocationLocal(): MyLocation? {
        return myLocationDao.getMyLocation()
    }

    suspend fun updateMyLocationLocal(myLocation: MyLocation) {
        return myLocationDao.update(myLocation)
    }
}