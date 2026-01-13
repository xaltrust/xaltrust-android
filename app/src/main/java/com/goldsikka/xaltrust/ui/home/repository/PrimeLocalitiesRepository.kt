package com.goldsikka.xaltrust.ui.home.repository

import com.example.monosage.utils.NetworkResult
import com.goldsikka.xaltrust.data.remote.model.home.request.PropertyFormRequest
import com.goldsikka.xaltrust.data.remote.model.home.response.CitiesNameResponse
import com.goldsikka.xaltrust.data.remote.model.home.response.LocalitiesResponse
import com.goldsikka.xaltrust.data.remote.model.home.response.PrimeLocalitiesResponse
import com.goldsikka.xaltrust.data.remote.model.home.response.PropertyFormResponse
import com.goldsikka.xaltrust.data.remote.model.home.response.StatesNameResponse
import kotlinx.coroutines.flow.Flow

interface PrimeLocalitiesRepository {

    suspend fun getPrimeLocalities(): Flow<NetworkResult<PrimeLocalitiesResponse>>

}