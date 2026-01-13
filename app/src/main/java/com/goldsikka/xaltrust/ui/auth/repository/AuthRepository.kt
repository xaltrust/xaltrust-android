package com.goldsikka.xaltrust.ui.auth.repository

import com.example.monosage.utils.NetworkResult
import com.goldsikka.xaltrust.data.remote.model.auth.request.LoginRequest
import com.goldsikka.xaltrust.data.remote.model.auth.request.VerifyOtpRequest
import com.goldsikka.xaltrust.data.remote.model.auth.response.LoginResponse
import com.goldsikka.xaltrust.data.remote.model.auth.response.VerifyOtpResponse
import kotlinx.coroutines.flow.Flow

interface AuthRepository {

    suspend fun login(loginRequest: LoginRequest): Flow<NetworkResult<LoginResponse>>

    suspend fun verifyOtp(verifyOtpResponse: VerifyOtpRequest): Flow<NetworkResult<VerifyOtpResponse>>

}