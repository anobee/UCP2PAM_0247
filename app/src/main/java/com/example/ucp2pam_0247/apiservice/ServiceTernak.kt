package com.example.ucp2pam_0247.apiservice

import com.example.ucp2pam_0247.modeldata.HewanActionResponse
import com.example.ucp2pam_0247.modeldata.HewanDetailResponse
import com.example.ucp2pam_0247.modeldata.HewanListResponse
import com.example.ucp2pam_0247.modeldata.HewanRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ServiceTernak {

    @GET("hewan")
    suspend fun getAllHewan(
        @Header("Authorization") token: String
    ): Response<HewanListResponse>

    @GET("hewan/{id}")
    suspend fun getHewanById(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Response<HewanDetailResponse>

    @POST("hewan")
    suspend fun insertHewan(
        @Header("Authorization") token: String,
        @Body hewan: HewanRequest
    ): Response<HewanActionResponse>

    @PUT("hewan/{id}")
    suspend fun updateHewan(
        @Header("Authorization") token: String,
        @Path("id") id: Int,
        @Body hewan: HewanRequest
    ): Response<HewanActionResponse>

    @DELETE("hewan/{id}")
    suspend fun deleteHewan(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Response<HewanActionResponse>
}
