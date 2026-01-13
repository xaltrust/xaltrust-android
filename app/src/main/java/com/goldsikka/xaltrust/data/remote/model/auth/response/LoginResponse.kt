package com.goldsikka.xaltrust.data.remote.model.auth.response

data class LoginResponse(
    val success: Boolean,
    val message: String,
    val userId: String,
    val contactMasked: String,
    val expiresIn: Int,
    val isNewUser: Boolean
)
