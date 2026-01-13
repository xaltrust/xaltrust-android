package com.goldsikka.xaltrust.data.remote.api.home

import com.goldsikka.xaltrust.data.remote.model.home.response.AllCitiesResponse
import com.goldsikka.xaltrust.data.remote.model.home.response.LocalitiesResponse
import com.goldsikka.xaltrust.data.remote.model.home.response.PriceDiscoveryResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface PriceDiscoveryApi {

    @GET("price-discovery/trend")
    suspend fun getPriceTrendGraph(
        @Query("location") location: String,
        @Query("city") city: String,
        @Query("propertyType") propertyType: String
    ): Response<PriceDiscoveryResponse>

    @GET("price-discovery/trend")
    suspend fun getPriceTrendGraphWithoutLocality(
        @Query("city") city: String,
        @Query("propertyType") propertyType: String
    ): Response<PriceDiscoveryResponse>

    @GET("dashboard/cities")
    suspend fun getAllCities(): Response<AllCitiesResponse>

    @GET("dashboard/cities")
    suspend fun getAllLocalities(
        @Query("city") city: String,
    ): Response<LocalitiesResponse>
}