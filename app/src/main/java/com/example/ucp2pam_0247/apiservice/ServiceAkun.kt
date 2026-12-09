package com.example.ucp2pam_0247.apiservice

import com.example.ucp2pam_0247.modeldata.LoginRequest
import com.example.ucp2pam_0247.modeldata.LoginResponse
import com.example.ucp2pam_0247.modeldata.RegisterRequest
import com.example.ucp2pam_0247.modeldata.RegisterResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface ServiceAkun {

    @POST("auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<RegisterResponse>

    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>
}
