package com.example.ucp2pam_0247.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class RegisterResponse(
    val message: String? = null,
    val data: Account? = null
)
