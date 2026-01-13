package com.goldsikka.xaltrust.data.remote.model.home.response

data class AllCitiesResponse(
    val success: Boolean?,
    val data: AllCitiesData?
)

data class AllCitiesData(
    val cities: List<AllCityItem>?,
    val total: Int?,
    val filters: CityFilters?
)

data class AllCityItem(
    val name: String?,
    val localitiesCount: Int?,
    val avgPrice: Int?,
    val formattedAvgPrice: String?,
    val avgGrowth: Double?,
    val formattedAvgGrowth: String?,
    val maxPrice: Int?,
    val minPrice: Int?,
    val hasPriceData: Boolean?,
    val priceRange: String?
)

data class CityFilters(
    val sortBy: String?,
    val order: String?
)

