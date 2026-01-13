package com.goldsikka.xaltrust.ui.home.repository

import com.example.monosage.utils.NetworkResult
import com.goldsikka.xaltrust.data.remote.model.home.request.PropertyFormRequest
import com.goldsikka.xaltrust.data.remote.model.home.response.CitiesNameResponse
import com.goldsikka.xaltrust.data.remote.model.home.response.LocalitiesResponse
import com.goldsikka.xaltrust.data.remote.model.home.response.PropertyFormResponse
import com.goldsikka.xaltrust.data.remote.model.home.response.StatesNameResponse
import kotlinx.coroutines.flow.Flow

interface PropertyFormRepository {

    suspend fun submitForm(propertyFormRequest: PropertyFormRequest): Flow<NetworkResult<PropertyFormResponse>>

    suspend fun getStatesName(): Flow<NetworkResult<StatesNameResponse>>

    suspend fun getCitiesNameByState(stateName: String): Flow<NetworkResult<CitiesNameResponse>>

    suspend fun getLocalitiesByCity(cityName: String, propertyType: String): Flow<NetworkResult<LocalitiesResponse>>


}