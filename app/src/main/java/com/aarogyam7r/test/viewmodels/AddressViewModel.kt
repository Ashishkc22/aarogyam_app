package com.aarogyam7r.test.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aarogyam7r.test.models.address.LocationsList
import com.aarogyam7r.test.models.address.MyLocation
import com.aarogyam7r.test.models.cards.Card
import com.aarogyam7r.test.repository.AddressRepository
import com.aarogyam7r.test.repository.ApiResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddressViewModel @Inject constructor(private val repository: AddressRepository) : ViewModel() {

    val statesData: LiveData<ApiResponse<LocationsList>>
        get() = repository.statesData

    fun getStates() {
        viewModelScope.launch {
            repository.getStates()
        }
    }

    val districtsData: LiveData<ApiResponse<LocationsList>>
        get() = repository.districtsData

    fun getDistricts(stateId: String) {
        viewModelScope.launch {
            repository.getDistricts(stateId)
        }
    }

    val tehsilData: LiveData<ApiResponse<LocationsList>>
        get() = repository.tehsilData

    fun getTehsil(districtId: String) {
        viewModelScope.launch {
            repository.getTehsil(districtId)
        }
    }

    val janpadData: LiveData<ApiResponse<LocationsList>>
        get() = repository.janpadData

    fun getJanPanchayat(districtId: String) {
        viewModelScope.launch {
            repository.getJanPanchayat(districtId)
        }
    }

    val gramPanchayatData: LiveData<ApiResponse<LocationsList>>
        get() = repository.gramPanchayatData

    fun getGramPanchayat(janPanchayatId: String) {
        viewModelScope.launch {
            repository.getGramPanchayat(janPanchayatId)
        }
    }

    val gramData: LiveData<ApiResponse<LocationsList>>
        get() = repository.gramData

    fun getGram(gramPanchayatId: String) {
        viewModelScope.launch {
            repository.getGram(gramPanchayatId)
        }
    }


}