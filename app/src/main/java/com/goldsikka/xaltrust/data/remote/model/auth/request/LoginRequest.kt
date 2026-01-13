package com.goldsikka.xaltrust.data.remote.model.auth.request

data class LoginRequest(
    val phone: String? = null,
    val password: String? = null,
)