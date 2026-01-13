package com.goldsikka.xaltrust.data.remote.model.auth.response

import com.goldsikka.xaltrust.data.remote.model.user.response.UserResponse

class VerifyOtpResponse(
    val success: Boolean,
    val message: String,
    val token: String,
    val user: UserResponse
)