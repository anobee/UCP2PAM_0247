package com.example.ucp2pam_0247.repositori

import com.example.ucp2pam_0247.apiservice.ServiceAkun
import com.example.ucp2pam_0247.modeldata.LoginRequest
import com.example.ucp2pam_0247.modeldata.LoginResponse
import com.example.ucp2pam_0247.modeldata.RegisterRequest
import com.example.ucp2pam_0247.modeldata.RegisterResponse

interface AkunRepository {
    suspend fun login(loginRequest: LoginRequest): Result<LoginResponse>
    suspend fun register(registerRequest: RegisterRequest): Result<RegisterResponse>
}

class NetworkAkunRepository(
    private val serviceAkun: ServiceAkun
) : AkunRepository {

    override suspend fun login(loginRequest: LoginRequest): Result<LoginResponse> {
        return try {
            val response = serviceAkun.login(loginRequest)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                val errorMsg = response.errorBody()?.string() ?: response.message()
                Result.failure(Exception("Login gagal (${response.code()}): $errorMsg"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun register(registerRequest: RegisterRequest): Result<RegisterResponse> {
        return try {
            val response = serviceAkun.register(registerRequest)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                val errorMsg = response.errorBody()?.string() ?: response.message()
                Result.failure(Exception("Register gagal (${response.code()}): $errorMsg"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
