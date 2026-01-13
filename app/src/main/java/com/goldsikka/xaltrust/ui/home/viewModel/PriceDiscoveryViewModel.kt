package com.goldsikka.xaltrust.ui.home.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.monosage.utils.NetworkResult
import com.goldsikka.xaltrust.data.remote.model.home.request.PropertyFormRequest
import com.goldsikka.xaltrust.data.remote.model.home.response.AllCitiesResponse
import com.goldsikka.xaltrust.data.remote.model.home.response.AllCityItem
import com.goldsikka.xaltrust.data.remote.model.home.response.CitiesNameResponse
import com.goldsikka.xaltrust.data.remote.model.home.response.CityItem
import com.goldsikka.xaltrust.data.remote.model.home.response.LocalitiesResponse
import com.goldsikka.xaltrust.data.remote.model.home.response.LocalityItem
import com.goldsikka.xaltrust.data.remote.model.home.response.PriceDiscoveryResponse
import com.goldsikka.xaltrust.data.remote.model.home.response.PropertyFormResponse
import com.goldsikka.xaltrust.data.remote.model.home.response.StateItem
import com.goldsikka.xaltrust.data.remote.model.home.response.StatesNameResponse
import com.goldsikka.xaltrust.ui.home.repository.PriceDiscoveryRepository
import com.goldsikka.xaltrust.ui.home.repository.PropertyFormRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PriceDiscoveryViewModel @Inject constructor(
    private val priceDiscoveryRepository: PriceDiscoveryRepository
) : ViewModel() {

    var cachedAllCities: List<AllCityItem>? = null
    var cachedAllLocalities: List<LocalityItem>? = null

    private val _priceDiscoveryResponse =
        MutableStateFlow<NetworkResult<PriceDiscoveryResponse>>(NetworkResult.Loading())
    val priceDiscoveryResponse: StateFlow<NetworkResult<PriceDiscoveryResponse>> get() = _priceDiscoveryResponse

    private val _allCitiesResponse =
        MutableStateFlow<NetworkResult<AllCitiesResponse>>(NetworkResult.Loading())
    val allCitiesResponse: StateFlow<NetworkResult<AllCitiesResponse>> get() = _allCitiesResponse

    private val _getAllLocalitiesByCityResponse =
        MutableStateFlow<NetworkResult<LocalitiesResponse>>(NetworkResult.Loading())
    val allLocalitiesByCityResponse: StateFlow<NetworkResult<LocalitiesResponse>> get() = _getAllLocalitiesByCityResponse

    fun getPriceDiscovery(
        location: String,
        city: String,
        propertyType: String
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            priceDiscoveryRepository.getPriceDiscovery(location, city, propertyType).collect { result ->
                _priceDiscoveryResponse.value = result
            }
        }
    }

    fun getPriceDiscoveryWithoutLocality(
        city: String,
        propertyType: String
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            priceDiscoveryRepository.getPriceDiscoveryWithoutLocality(city, propertyType).collect { result ->
                _priceDiscoveryResponse.value = result
            }
        }
    }

    fun getAllCities() {
        viewModelScope.launch(Dispatchers.IO) {
            priceDiscoveryRepository.getAllCities().collect { result ->
                _allCitiesResponse.value = result
            }
        }
    }

    fun getAllLocalitiesByCity(city: String){
        viewModelScope.launch(Dispatchers.IO) {
            priceDiscoveryRepository.getAllLocalitiesByCity(city).collect { result ->
                _getAllLocalitiesByCityResponse.value = result
            }
        }
    }

}