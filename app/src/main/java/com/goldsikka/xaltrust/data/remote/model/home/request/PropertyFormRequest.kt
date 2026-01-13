package com.goldsikka.xaltrust.data.remote.model.home.request

data class PropertyFormRequest(
    val fullName: String,
    val email: String,
    val mobileNumber: String,
    val whatsapp: String,
    val sameAsMobile: Boolean,
    val city: String,
    val district: String,
    val propertyType: String,
    val addressLocality: String,
    val state: String,
    val pincode: String,
    val expected_value: String,
    val areaSquareYards: String,
    val road_size: String,
    val transactionType: String,
    val agree: Boolean
)
