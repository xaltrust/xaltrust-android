package com.goldsikka.xaltrust.data.remote.model.home.response

data class PrimeLocalitiesResponse(
    val success: Boolean,
    val data: DashboardData
)

data class DashboardData(
    val primeLocalities: List<PrimeLocality>
)

data class PrimeLocality(
    val name: String,
    val pricePerSqYard: Int,
    val pricePerSqFt: Int,
    val formattedPrice: String,
    val growth: Int,
    val formattedGrowth: String,
    val zone: String,
    val isHotspot: Boolean,
    val isEmerging: Boolean,
    val rank: Int,
    val badge: String,
    val investmentGrade: String
)


