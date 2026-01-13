package com.goldsikka.xaltrust.data.repository.home

import android.content.Context
import com.example.monosage.utils.NetworkResult
import com.goldsikka.xaltrust.data.remote.api.home.PriceDiscoveryApi
import com.goldsikka.xaltrust.data.remote.api.home.PropertyFormApi
import com.goldsikka.xaltrust.data.remote.model.home.request.PropertyFormRequest
import com.goldsikka.xaltrust.data.remote.model.home.response.AllCitiesResponse
import com.goldsikka.xaltrust.data.remote.model.home.response.CitiesNameResponse
import com.goldsikka.xaltrust.data.remote.model.home.response.LocalitiesResponse
import com.goldsikka.xaltrust.data.remote.model.home.response.PriceDiscoveryResponse
import com.goldsikka.xaltrust.data.remote.model.home.response.PropertyFormResponse
import com.goldsikka.xaltrust.data.remote.model.home.response.StatesNameResponse
import com.goldsikka.xaltrust.ui.home.repository.PriceDiscoveryRepository
import com.goldsikka.xaltrust.ui.home.repository.PropertyFormRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import org.json.JSONObject
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

class PriceDiscoveryRepositoryImpl @Inject constructor(
    private val priceDiscoveryApi: PriceDiscoveryApi,
    @ApplicationContext private val context: Context
) :
    PriceDiscoveryRepository {

    override suspend fun getPriceDiscovery(
        location: String,
        city: String,
        propertyType: String
    ): Flow<NetworkResult<PriceDiscoveryResponse>> =
        flow {
            emit(NetworkResult.Loading())
            try {
                val response = priceDiscoveryApi.getPriceTrendGraph(
                    location = location,
                    city = city,
                    propertyType = propertyType
                )
                if (response.isSuccessful && response.body() != null) {
                    emit(NetworkResult.Success("Success", response.body()!!))
                } else {
                    val errorMessage = try {
                        val errorBody = response.errorBody()?.string()
                        if (!errorBody.isNullOrEmpty()) {
                            // Parse the "error" field directly from JSON
                            JSONObject(errorBody).optString("error", "Something went wrong")
                        } else {
                            "Something went wrong"
                        }
                    } catch (e: Exception) {
                        "Something went wrong"
                    }

                    emit(NetworkResult.Error(errorMessage))
                }
            } catch (e: IOException) {
                emit(NetworkResult.Error("Network Error: ${e.localizedMessage}"))
            } catch (e: HttpException) {
                emit(NetworkResult.Error("HTTP Error: ${e.localizedMessage}"))
            } catch (e: Exception) {
                emit(NetworkResult.Error("Unexpected Error: ${e.localizedMessage}"))
            }
        }

    override suspend fun getPriceDiscoveryWithoutLocality(
        city: String,
        propertyType: String
    ): Flow<NetworkResult<PriceDiscoveryResponse>> =
        flow {
            emit(NetworkResult.Loading())
            try {
                val response = priceDiscoveryApi.getPriceTrendGraphWithoutLocality(
                    city = city,
                    propertyType = propertyType
                )
                if (response.isSuccessful && response.body() != null) {
                    emit(NetworkResult.Success("Success", response.body()!!))
                } else {
                    val errorMessage = try {
                        val errorBody = response.errorBody()?.string()
                        if (!errorBody.isNullOrEmpty()) {
                            // Parse the "error" field directly from JSON
                            JSONObject(errorBody).optString("error", "Something went wrong")
                        } else {
                            "Something went wrong"
                        }
                    } catch (e: Exception) {
                        "Something went wrong"
                    }

                    emit(NetworkResult.Error(errorMessage))
                }
            } catch (e: IOException) {
                emit(NetworkResult.Error("Network Error: ${e.localizedMessage}"))
            } catch (e: HttpException) {
                emit(NetworkResult.Error("HTTP Error: ${e.localizedMessage}"))
            } catch (e: Exception) {
                emit(NetworkResult.Error("Unexpected Error: ${e.localizedMessage}"))
            }
        }

    override suspend fun getAllCities(): Flow<NetworkResult<AllCitiesResponse>> =
        flow {
            emit(NetworkResult.Loading())
            try {
                val response = priceDiscoveryApi.getAllCities()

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

    override suspend fun getAllLocalitiesByCity(city: String): Flow<NetworkResult<LocalitiesResponse>> =
        flow {
            emit(NetworkResult.Loading())
            try {
                val response = priceDiscoveryApi.getAllLocalities(
                    city = city,
                )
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