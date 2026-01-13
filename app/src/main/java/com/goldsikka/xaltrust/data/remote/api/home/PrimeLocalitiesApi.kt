package com.goldsikka.xaltrust.data.remote.api.home

import com.goldsikka.xaltrust.data.remote.model.home.response.PrimeLocalitiesResponse
import retrofit2.Response
import retrofit2.http.GET

interface PrimeLocalitiesApi {

    @GET("dashboard/summary")
    suspend fun getPrimeLocalities(): Response<PrimeLocalitiesResponse>

}