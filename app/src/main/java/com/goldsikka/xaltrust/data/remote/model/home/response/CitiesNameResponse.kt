package com.goldsikka.xaltrust.data.remote.model.home.response

data class CitiesNameResponse(
    val success: Boolean,
    val data: CitiesData
)

data class CitiesData(
    val cities: List<CityItem>
)

data class CityItem(
    val state: String,
    val city: String,
    val localitiesCount: Int
)