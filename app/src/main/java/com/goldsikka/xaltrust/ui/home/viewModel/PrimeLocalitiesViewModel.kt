package com.goldsikka.xaltrust.ui.home.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.monosage.utils.NetworkResult
import com.goldsikka.xaltrust.data.remote.model.home.request.PropertyFormRequest
import com.goldsikka.xaltrust.data.remote.model.home.response.CitiesNameResponse
import com.goldsikka.xaltrust.data.remote.model.home.response.CityItem
import com.goldsikka.xaltrust.data.remote.model.home.response.LocalitiesResponse
import com.goldsikka.xaltrust.data.remote.model.home.response.LocalityItem
import com.goldsikka.xaltrust.data.remote.model.home.response.PrimeLocalitiesResponse
import com.goldsikka.xaltrust.data.remote.model.home.response.PropertyFormResponse
import com.goldsikka.xaltrust.data.remote.model.home.response.StateItem
import com.goldsikka.xaltrust.data.remote.model.home.response.StatesNameResponse
import com.goldsikka.xaltrust.ui.home.repository.PrimeLocalitiesRepository
import com.goldsikka.xaltrust.ui.home.repository.PropertyFormRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PrimeLocalitiesViewModel @Inject constructor(
    private val primeLocalitiesRepository: PrimeLocalitiesRepository
) : ViewModel() {

    private val _primeLocalitiesResponse =
        MutableStateFlow<NetworkResult<PrimeLocalitiesResponse>>(NetworkResult.Loading())
    val primeLocalitiesResponse: StateFlow<NetworkResult<PrimeLocalitiesResponse>> get() = _primeLocalitiesResponse

    fun getPrimeLocalities() {
        viewModelScope.launch(Dispatchers.IO) {
            primeLocalitiesRepository.getPrimeLocalities().collect { result ->
                _primeLocalitiesResponse.value = result
            }
        }
    }

}