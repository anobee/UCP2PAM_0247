package com.example.ucp2pam_0247.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class HewanListResponse(
    val success: Boolean? = true,
    val message: String? = null,
    val data: List<Hewan>? = emptyList()
)

@Serializable
data class HewanDetailResponse(
    val success: Boolean? = true,
    val message: String? = null,
    val data: Hewan? = null
)

@Serializable
data class HewanActionResponse(
    val success: Boolean? = true,
    val message: String? = null,
    val data: Hewan? = null
)
