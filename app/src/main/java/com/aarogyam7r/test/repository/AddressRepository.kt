package com.aarogyam7r.test.repository

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.aarogyam7r.test.api.AddressApiService
import com.aarogyam7r.test.localdb.dao.MyLocationDao
import com.aarogyam7r.test.models.address.LocationsList
import com.aarogyam7r.test.models.address.MyLocation
import com.aarogyam7r.test.models.cards.Card
import com.aarogyam7r.test.utils.ApiUtils
import com.aarogyam7r.test.utils.Constants
import com.aarogyam7r.test.utils.ExceptionHandler
import javax.inject.Inject

class AddressRepository @Inject constructor(private val apiService: AddressApiService) {

    val statesData: LiveData<ApiResponse<LocationsList>>
        get() = statesLiveData

    private val statesLiveData = MutableLiveData<ApiResponse<LocationsList>>()

    suspend fun getStates() {
        statesLiveData.postValue(ApiResponse.Loading())
        try {
            val result = apiService.getStates()
            if (result.body() != null) {
                statesLiveData.postValue(ApiResponse.Success(result.body()))
            } else {
                statesLiveData.postValue(ApiResponse.Error(ApiUtils.getMessageFromErrorBody(result.errorBody())))
            }
        } catch (e : Exception) {
            statesLiveData.postValue(ApiResponse.Error(ExceptionHandler.handleRetrofitException(e)))
        }
    }

    val districtsData: LiveData<ApiResponse<LocationsList>>
        get() = districtsLiveData

    private val districtsLiveData = MutableLiveData<ApiResponse<LocationsList>>()

    suspend fun getDistricts(stateId: String) {
        districtsLiveData.postValue(ApiResponse.Loading())
        try {
            val result = apiService.getDistricts(stateId)
            if (result.body() != null) {
                districtsLiveData.postValue(ApiResponse.Success(result.body()))
            } else {
                districtsLiveData.postValue(ApiResponse.Error(ApiUtils.getMessageFromErrorBody(result.errorBody())))
            }
        } catch (e : Exception) {
            districtsLiveData.postValue(ApiResponse.Error(ExceptionHandler.handleRetrofitException(e)))
        }
    }

    val tehsilData: LiveData<ApiResponse<LocationsList>>
        get() = tehsilLiveData

    private val tehsilLiveData = MutableLiveData<ApiResponse<LocationsList>>()

    suspend fun getTehsil(districtId: String) {
        tehsilLiveData.postValue(ApiResponse.Loading())
        try {
            val result = apiService.getTehsil(districtId)
            if (result.body() != null) {
                tehsilLiveData.postValue(ApiResponse.Success(result.body()))
            } else {
                tehsilLiveData.postValue(ApiResponse.Error(ApiUtils.getMessageFromErrorBody(result.errorBody())))
            }
        } catch (e : Exception) {
            tehsilLiveData.postValue(ApiResponse.Error(ExceptionHandler.handleRetrofitException(e)))
        }
    }

    val janpadData: LiveData<ApiResponse<LocationsList>>
        get() = janpadLiveData

    private val janpadLiveData = MutableLiveData<ApiResponse<LocationsList>>()

    suspend fun getJanPanchayat(districtId: String) {
        janpadLiveData.postValue(ApiResponse.Loading())
        try {
            val result = apiService.getJanPanchayat(districtId)
            if (result.body() != null) {
                janpadLiveData.postValue(ApiResponse.Success(result.body()))
            } else {
                janpadLiveData.postValue(ApiResponse.Error(ApiUtils.getMessageFromErrorBody(result.errorBody())))
            }
        } catch (e : Exception) {
            janpadLiveData.postValue(ApiResponse.Error(ExceptionHandler.handleRetrofitException(e)))
        }
    }

    val gramPanchayatData: LiveData<ApiResponse<LocationsList>>
        get() = gramPanchayatLiveData

    private val gramPanchayatLiveData = MutableLiveData<ApiResponse<LocationsList>>()

    suspend fun getGramPanchayat(janPanchayatId: String) {
        gramPanchayatLiveData.postValue(ApiResponse.Loading())
        try {
            val result = apiService.getGramPanchayat(janPanchayatId)
            if (result.body() != null) {
                gramPanchayatLiveData.postValue(ApiResponse.Success(result.body()))
            } else {
                gramPanchayatLiveData.postValue(ApiResponse.Error(ApiUtils.getMessageFromErrorBody(result.errorBody())))
            }
        } catch (e : Exception) {
            e.printStackTrace()
            gramPanchayatLiveData.postValue(ApiResponse.Error(ExceptionHandler.handleRetrofitException(e)))
        }
    }

    val gramData: LiveData<ApiResponse<LocationsList>>
        get() = gramLiveData

    private val gramLiveData = MutableLiveData<ApiResponse<LocationsList>>()

    suspend fun getGram(gramPanchayatId: String) {
        gramLiveData.postValue(ApiResponse.Loading())
        try {
            val result = apiService.getGram(gramPanchayatId)
            if (result.body() != null) {
                gramLiveData.postValue(ApiResponse.Success(result.body()))
            } else {
                gramLiveData.postValue(ApiResponse.Error(ApiUtils.getMessageFromErrorBody(result.errorBody())))
            }
        } catch (e : Exception) {
            gramLiveData.postValue(ApiResponse.Error(ExceptionHandler.handleRetrofitException(e)))
        }
    }


}