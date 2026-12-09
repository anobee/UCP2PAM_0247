package com.example.ucp2pam_0247.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class LoginResponse(
    val message: String? = null,
    val token: String? = null,
    val user: Account? = null
)
