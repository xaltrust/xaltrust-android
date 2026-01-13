package com.goldsikka.xaltrust.data.remote.model.user.response

class UserResponse(
    val userId: String,
    val phone: String,
    val isPhoneVerified: Boolean,
    val isNewUser: Boolean
)