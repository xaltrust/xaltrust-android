package com.goldsikka.xaltrust.ui.auth.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.monosage.utils.NetworkResult
import com.goldsikka.xaltrust.data.remote.model.auth.request.LoginRequest
import com.goldsikka.xaltrust.data.remote.model.auth.request.VerifyOtpRequest
import com.goldsikka.xaltrust.data.remote.model.auth.response.LoginResponse
import com.goldsikka.xaltrust.data.remote.model.auth.response.VerifyOtpResponse
import com.goldsikka.xaltrust.ui.auth.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _loginResponse =
        MutableStateFlow<NetworkResult<LoginResponse>>(NetworkResult.Loading())
    val loginResponse: StateFlow<NetworkResult<LoginResponse>> get() = _loginResponse

    private val _otpResponse =
        MutableStateFlow<NetworkResult<VerifyOtpResponse>>(NetworkResult.Loading())
    val otpResponse: StateFlow<NetworkResult<VerifyOtpResponse>> get() = _otpResponse

    fun login(loginRequest: LoginRequest) {
        viewModelScope.launch(Dispatchers.IO) {
            authRepository.login(loginRequest).collect { result ->
                _loginResponse.value = result
            }
        }
    }

    fun verifyOtp(verifyOtpRequest: VerifyOtpRequest) {
        viewModelScope.launch(Dispatchers.IO) {
            authRepository.verifyOtp(verifyOtpRequest).collect { result ->
                _otpResponse.value = result
            }
        }
    }

}