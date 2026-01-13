package com.goldsikka.xaltrust.data.repository.home

import android.content.Context
import com.example.monosage.utils.NetworkResult
import com.goldsikka.xaltrust.data.remote.api.home.PropertyFormApi
import com.goldsikka.xaltrust.data.remote.model.home.request.PropertyFormRequest
import com.goldsikka.xaltrust.data.remote.model.home.response.CitiesNameResponse
import com.goldsikka.xaltrust.data.remote.model.home.response.LocalitiesResponse
import com.goldsikka.xaltrust.data.remote.model.home.response.PropertyFormResponse
import com.goldsikka.xaltrust.data.remote.model.home.response.StatesNameResponse
import com.goldsikka.xaltrust.ui.home.repository.PropertyFormRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

class PropertyFormRepositoryImpl @Inject constructor(
    private val propertyFormApi: PropertyFormApi,
    @ApplicationContext private val context: Context
) :
    PropertyFormRepository {
    override suspend fun submitForm(propertyFormRequest: PropertyFormRequest): Flow<NetworkResult<PropertyFormResponse>> =
        flow {
            emit(NetworkResult.Loading())
            try {
                val response = propertyFormApi.submitPropertyForm(propertyFormRequest)
                if (response.isSuccessful && response.body() != null) {
                    emit(NetworkResult.Success("Success", response.body()!!))
                } else {
                    emit(NetworkResult.Error("Error: ${response.code()}"))
                }
            } catch (e: IOException) {
                emit(NetworkResult.Error("Network Error: ${e.localizedMessage}"))
            } catch (e: HttpException) {
                emit(NetworkResult.Error("HTTP Error: ${e.localizedMessage}"))
            } catch (e: Exception) {
                emit(NetworkResult.Error("Unexpected Error: ${e.localizedMessage}"))
            }
        }

    override suspend fun getStatesName(): Flow<NetworkResult<StatesNameResponse>> =
        flow {
            emit(NetworkResult.Loading())
            try {
                val response = propertyFormApi.getStatesName()
                if (response.isSuccessful && response.body() != null) {
                    emit(NetworkResult.Success("Success", response.body()!!))
                } else {
                    emit(NetworkResult.Error("Error: ${response.code()}"))
                }
            } catch (e: IOException) {
                emit(NetworkResult.Error("Network Error: ${e.localizedMessage}"))
            } catch (e: HttpException) {
                emit(NetworkResult.Error("HTTP Error: ${e.localizedMessage}"))
            } catch (e: Exception) {
                emit(NetworkResult.Error("Unexpected Error: ${e.localizedMessage}"))
            }
        }

    override suspend fun getCitiesNameByState(stateName: String): Flow<NetworkResult<CitiesNameResponse>> =
        flow {
            emit(NetworkResult.Loading())
            try {
                val response = propertyFormApi.getCitiesByState(stateName)
                if (response.isSuccessful && response.body() != null) {
                    emit(NetworkResult.Success("Success", response.body()!!))
                } else {
                    emit(NetworkResult.Error("Error: ${response.code()}"))
                }
            } catch (e: IOException) {
                emit(NetworkResult.Error("Network Error: ${e.localizedMessage}"))
            } catch (e: HttpException) {
                emit(NetworkResult.Error("HTTP Error: ${e.localizedMessage}"))
            } catch (e: Exception) {
                emit(NetworkResult.Error("Unexpected Error: ${e.localizedMessage}"))
            }
        }

    override suspend fun getLocalitiesByCity(cityName: String, propertyType: String): Flow<NetworkResult<LocalitiesResponse>> =
        flow {
            emit(NetworkResult.Loading())
            try {
                val response = propertyFormApi.getLocalitiesByCity(cityName, propertyType)
                if (response.isSuccessful && response.body() != null) {
                    emit(NetworkResult.Success("Success", response.body()!!))
                } else {
                    emit(NetworkResult.Error("Error: ${response.code()}"))
                }
            } catch (e: IOException) {
                emit(NetworkResult.Error("Network Error: ${e.localizedMessage}"))
            } catch (e: HttpException) {
                emit(NetworkResult.Error("HTTP Error: ${e.localizedMessage}"))
            } catch (e: Exception) {
                emit(NetworkResult.Error("Unexpected Error: ${e.localizedMessage}"))
            }
        }


}