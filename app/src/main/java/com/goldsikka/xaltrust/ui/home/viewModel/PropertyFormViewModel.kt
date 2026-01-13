package com.goldsikka.xaltrust.ui.home.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.monosage.utils.NetworkResult
import com.goldsikka.xaltrust.data.remote.model.home.request.PropertyFormRequest
import com.goldsikka.xaltrust.data.remote.model.home.response.CitiesNameResponse
import com.goldsikka.xaltrust.data.remote.model.home.response.CityItem
import com.goldsikka.xaltrust.data.remote.model.home.response.LocalitiesResponse
import com.goldsikka.xaltrust.data.remote.model.home.response.LocalityItem
import com.goldsikka.xaltrust.data.remote.model.home.response.PropertyFormResponse
import com.goldsikka.xaltrust.data.remote.model.home.response.StateItem
import com.goldsikka.xaltrust.data.remote.model.home.response.StatesNameResponse
import com.goldsikka.xaltrust.ui.home.repository.PropertyFormRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PropertyFormViewModel @Inject constructor(
    private val propertyFormRepository: PropertyFormRepository
) : ViewModel() {

    var cachedStates: List<StateItem>? = null
    var cachedCities: List<CityItem>? = null
    var cachedLocalities: ArrayList<LocalityItem>? = null

    private val _propertyFormResponse =
        MutableStateFlow<NetworkResult<PropertyFormResponse>>(NetworkResult.Loading())
    val propertyFormResponse: StateFlow<NetworkResult<PropertyFormResponse>> get() = _propertyFormResponse

    private val _statesNameResponse =
        MutableStateFlow<NetworkResult<StatesNameResponse>>(NetworkResult.Loading())
    val statesNameResponse: StateFlow<NetworkResult<StatesNameResponse>> get() = _statesNameResponse

    private val _citiesNameByStateResponse =
        MutableStateFlow<NetworkResult<CitiesNameResponse>>(NetworkResult.Loading())
    val citiesNameByStateResponse: StateFlow<NetworkResult<CitiesNameResponse>> get() = _citiesNameByStateResponse

    private val _localitiesNameByCityResponse =
        MutableStateFlow<NetworkResult<LocalitiesResponse>>(NetworkResult.Loading())
    val localitiesNameByCityResponse: StateFlow<NetworkResult<LocalitiesResponse>> get() = _localitiesNameByCityResponse

    fun submitPropertyForm(propertyFormRequest: PropertyFormRequest) {
        viewModelScope.launch(Dispatchers.IO) {
            propertyFormRepository.submitForm(propertyFormRequest).collect { result ->
                _propertyFormResponse.value = result
            }
        }
    }

    fun getStatesName() {
        viewModelScope.launch(Dispatchers.IO) {
            propertyFormRepository.getStatesName().collect { result ->
                _statesNameResponse.value = result
            }
        }
    }

    fun getCitiesNameByState(stateName: String) {
        viewModelScope.launch(Dispatchers.IO) {
            propertyFormRepository.getCitiesNameByState(stateName).collect { result ->
                _citiesNameByStateResponse.value = result
            }
        }
    }

    fun getLocalitiesByCity(cityName: String, propertyType: String) {
        viewModelScope.launch(Dispatchers.IO) {
            propertyFormRepository.getLocalitiesByCity(cityName, propertyType).collect { result ->
                _localitiesNameByCityResponse.value = result
            }
        }
    }

}