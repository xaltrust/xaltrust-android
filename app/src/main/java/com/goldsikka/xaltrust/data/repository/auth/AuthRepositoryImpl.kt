package com.goldsikka.xaltrust.data.repository.auth

import android.content.Context
import android.content.SharedPreferences
import com.example.monosage.utils.NetworkResult
import com.goldsikka.xaltrust.data.remote.api.auth.AuthApi
import com.goldsikka.xaltrust.data.remote.model.auth.request.LoginRequest
import com.goldsikka.xaltrust.data.remote.model.auth.request.VerifyOtpRequest
import com.goldsikka.xaltrust.data.remote.model.auth.response.LoginResponse
import com.goldsikka.xaltrust.data.remote.model.auth.response.VerifyOtpResponse
import com.goldsikka.xaltrust.ui.auth.repository.AuthRepository
import com.goldsikka.xaltrust.utils.Constants
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import org.json.JSONObject
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val authApi: AuthApi,
    @ApplicationContext private val context: Context
) :
    AuthRepository {

    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE)

    override suspend fun login(loginRequest: LoginRequest): Flow<NetworkResult<LoginResponse>> =
        flow {
            emit(NetworkResult.Loading())
            try {
                val response = authApi.login(loginRequest)
                if (response.isSuccessful && response.body() != null) {
                    emit(NetworkResult.Success("Success", response.body()!!))
                } else {
                    emit(NetworkResult.Error("Error: ${response.code()}"))
                }
            } catch (e: IOException) {
                emit(NetworkResult.Error("Network Error: ${e.localizedMessage}"))
            } catch (e: HttpException) {
                emit(NetworkResult.Error("HTTP Error: ${e.localizedMessage}"))
            } catch (e: Exception) {
                emit(NetworkResult.Error("Unexpected Error: ${e.localizedMessage}"))
            }
        }

    override suspend fun verifyOtp(verifyOtpResponse: VerifyOtpRequest): Flow<NetworkResult<VerifyOtpResponse>> =
        flow {
            emit(NetworkResult.Loading())
            try {
                val response = authApi.verifyLoginOtp(verifyOtpResponse)
                if (response.isSuccessful && response.body() != null) {
                    emit(NetworkResult.Success("Success", response.body()!!))
                    sharedPreferences.edit()
                        .putString(Constants.TOKEN, response.body()!!.token.toString())
                        .apply()

                } else {
                    val errorBody = response.errorBody()?.string()

                    // 👇 Extract only message
                    val message = try {
                        JSONObject(errorBody ?: "").optString("message", "Something went wrong")
                    } catch (e: Exception) {
                        "Something went wrong"
                    }

                    emit(NetworkResult.Error(message))
                }
            } catch (e: IOException) {
                emit(NetworkResult.Error("Network Error: ${e.localizedMessage}"))
            } catch (e: HttpException) {
                emit(NetworkResult.Error("HTTP Error: ${e.localizedMessage}"))
            } catch (e: Exception) {
                emit(NetworkResult.Error("Unexpected Error: ${e.localizedMessage}"))
            }
        }

}