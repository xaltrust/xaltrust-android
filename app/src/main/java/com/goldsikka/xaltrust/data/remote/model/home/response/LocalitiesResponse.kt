package com.goldsikka.xaltrust.data.remote.model.home.response

data class LocalitiesResponse(
    val success: Boolean,
    val data: LocalitiesData
)

data class LocalitiesData(
    val localities: List<LocalityItem>
)

data class LocalityItem(
    val id: String,
    val name: String,
    val city: String,
    val state: String,
    val country: String,
    val zone: String,
    val price: Int,
    val formattedPrice: String,
    val growth: Float,
    val formattedGrowth: String,
    val demand: String,
    val grade: String,
    val developmentIndex: Int,
    val hasData: Boolean,
    val lastUpdated: String
)