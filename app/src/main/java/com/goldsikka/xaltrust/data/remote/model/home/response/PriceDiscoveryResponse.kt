package com.goldsikka.xaltrust.data.remote.model.home.response

class PriceDiscoveryResponse(
    val success: Boolean,
    val type: String,
    val propertyType: String,
    val location: LocationInfo,
    val currentPrice: Int,
    val currentGrowth: Double,
    val yearlySummary: List<YearlyPrice>
)

data class LocationInfo(
    val city: String,
    val totalLocalities: Int,
    val localitiesWithData: Int
)

data class YearlyPrice(
    val year: String,
    val price: Int
)