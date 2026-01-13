package com.goldsikka.xaltrust.data.remote.api.auth

import com.goldsikka.xaltrust.data.remote.model.auth.request.LoginRequest
import com.goldsikka.xaltrust.data.remote.model.auth.request.VerifyOtpRequest
import com.goldsikka.xaltrust.data.remote.model.auth.response.LoginResponse
import com.goldsikka.xaltrust.data.remote.model.auth.response.VerifyOtpResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {

    @POST("auth/login-with-phone")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("auth/verify-login-otp")
    suspend fun verifyLoginOtp(@Body request: VerifyOtpRequest): Response<VerifyOtpResponse>

}