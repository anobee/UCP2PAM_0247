package com.example.ucp2pam_0247.repositori

import com.example.ucp2pam_0247.apiservice.ServiceTernak
import com.example.ucp2pam_0247.modeldata.Hewan
import com.example.ucp2pam_0247.modeldata.HewanRequest

interface TernakRepository {
    suspend fun getAllHewan(token: String): Result<List<Hewan>>
    suspend fun getHewanById(token: String, id: Int): Result<Hewan>
    suspend fun insertHewan(token: String, hewan: HewanRequest): Result<Hewan>
    suspend fun updateHewan(token: String, id: Int, hewan: HewanRequest): Result<Hewan>
    suspend fun deleteHewan(token: String, id: Int): Result<Unit>
}

class NetworkTernakRepository(
    private val serviceTernak: ServiceTernak
) : TernakRepository {

    private fun formatToken(token: String): String {
        return if (token.startsWith("Bearer ")) token else "Bearer $token"
    }

    override suspend fun getAllHewan(token: String): Result<List<Hewan>> {
        return try {
            val response = serviceTernak.getAllHewan(formatToken(token))
            if (response.isSuccessful) {
                val list = response.body()?.data ?: emptyList()
                Result.success(list)
            } else {
                Result.failure(Exception("Gagal mengambil data (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getHewanById(token: String, id: Int): Result<Hewan> {
        return try {
            val response = serviceTernak.getHewanById(formatToken(token), id)
            val item = response.body()?.data
            if (response.isSuccessful && item != null) {
                Result.success(item)
            } else {
                Result.failure(Exception("Data ternak tidak ditemukan (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun insertHewan(token: String, hewan: HewanRequest): Result<Hewan> {
        return try {
            val response = serviceTernak.insertHewan(formatToken(token), hewan)
            val item = response.body()?.data
            if (response.isSuccessful && item != null) {
                Result.success(item)
            } else {
                Result.failure(Exception("Gagal menambahkan ternak (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateHewan(token: String, id: Int, hewan: HewanRequest): Result<Hewan> {
        return try {
            val response = serviceTernak.updateHewan(formatToken(token), id, hewan)
            val item = response.body()?.data
            if (response.isSuccessful && item != null) {
                Result.success(item)
            } else {
                Result.failure(Exception("Gagal memperbarui ternak (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteHewan(token: String, id: Int): Result<Unit> {
        return try {
            val response = serviceTernak.deleteHewan(formatToken(token), id)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Gagal menghapus ternak (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
