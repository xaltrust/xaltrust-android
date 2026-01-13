package com.goldsikka.xaltrust.ui.home.repository

import com.example.monosage.utils.NetworkResult
import com.goldsikka.xaltrust.data.remote.model.home.response.AllCitiesResponse
import com.goldsikka.xaltrust.data.remote.model.home.response.LocalitiesResponse
import com.goldsikka.xaltrust.data.remote.model.home.response.PriceDiscoveryResponse
import kotlinx.coroutines.flow.Flow

interface PriceDiscoveryRepository {

    suspend fun getPriceDiscovery(
        location: String,
        city: String,
        propertyType: String
    ): Flow<NetworkResult<PriceDiscoveryResponse>>

    suspend fun getPriceDiscoveryWithoutLocality(
        city: String,
        propertyType: String
    ): Flow<NetworkResult<PriceDiscoveryResponse>>


    suspend fun getAllCities(): Flow<NetworkResult<AllCitiesResponse>>

    suspend fun getAllLocalitiesByCity(
        city: String,
    ): Flow<NetworkResult<LocalitiesResponse>>
}