package com.example.ucp2pam_0247.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class Hewan(
    val id: Int,
    val nama: String,
    val jenis: String,
    val tanggal_lahir: String? = null,
    val harga: Int,
    val status: String
)
