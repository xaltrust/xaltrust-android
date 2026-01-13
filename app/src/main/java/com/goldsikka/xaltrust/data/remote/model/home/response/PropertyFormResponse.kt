package com.goldsikka.xaltrust.data.remote.model.home.response

data class PropertyFormResponse(
    val message: String,
    val formId: String,
    val priceEstimate: PriceEstimate
)

data class PriceEstimate(
    val success: Boolean,
    val location: String,
    val propertyType: String,
    val averagePriceRange: AveragePriceRange,
    val recommendedPrice: RecommendedPrice,
    val marketTrend: String,
    val priceSource: String
)

data class AveragePriceRange(
    val min: String,
    val max: String,
    val average: String,
    val range: String
)

data class RecommendedPrice(
    val perSqYard: String,
    val forYourArea: ForYourArea
)

data class ForYourArea(
    val area: String,
    val total: String,
    val calculation: String
)