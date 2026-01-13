package com.goldsikka.xaltrust.data.remote.api.home

import com.goldsikka.xaltrust.data.remote.model.home.request.PropertyFormRequest
import com.goldsikka.xaltrust.data.remote.model.home.response.CitiesNameResponse
import com.goldsikka.xaltrust.data.remote.model.home.response.LocalitiesResponse
import com.goldsikka.xaltrust.data.remote.model.home.response.PropertyFormResponse
import com.goldsikka.xaltrust.data.remote.model.home.response.StatesNameResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface PropertyFormApi {

    @POST("submit")
    suspend fun submitPropertyForm(
        @Body request: PropertyFormRequest
    ): Response<PropertyFormResponse>

    @GET("dashboard/states")
    suspend fun getStatesName(): Response<StatesNameResponse>

    @GET("dashboard/states")
    suspend fun getCitiesByState(
        @Query("state") state: String
    ): Response<CitiesNameResponse>

    @GET("dashboard/states")
    suspend fun getLocalitiesByCity(
        @Query("city") city: String,
        @Query("propertyType") propertyType: String
    ): Response<LocalitiesResponse>

}