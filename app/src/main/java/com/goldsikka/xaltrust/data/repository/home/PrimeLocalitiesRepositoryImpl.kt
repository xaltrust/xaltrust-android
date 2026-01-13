package com.goldsikka.xaltrust.data.repository.home

import android.content.Context
import com.example.monosage.utils.NetworkResult
import com.goldsikka.xaltrust.data.remote.api.home.PrimeLocalitiesApi
import com.goldsikka.xaltrust.data.remote.model.home.response.PrimeLocalitiesResponse
import com.goldsikka.xaltrust.ui.home.repository.PrimeLocalitiesRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

class PrimeLocalitiesRepositoryImpl @Inject constructor(
    private val primeLocalitiesApi: PrimeLocalitiesApi,
    @ApplicationContext private val context: Context
) :
    PrimeLocalitiesRepository {

    override suspend fun getPrimeLocalities(): Flow<NetworkResult<PrimeLocalitiesResponse>> =
        flow {
            emit(NetworkResult.Loading())
            try {
                val response = primeLocalitiesApi.getPrimeLocalities()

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