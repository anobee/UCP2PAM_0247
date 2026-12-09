package com.example.ucp2pam_0247.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class Account(
    val id: String? = null,
    val username: String? = null,
    val email: String? = null,
    val password: String? = null
)
