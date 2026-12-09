package com.example.ucp2pam_0247

import android.app.Application
import com.example.ucp2pam_0247.apiservice.ApiConfig
import com.example.ucp2pam_0247.local.TokenManager
import com.example.ucp2pam_0247.repositori.AkunRepository
import com.example.ucp2pam_0247.repositori.NetworkAkunRepository
import com.example.ucp2pam_0247.repositori.NetworkTernakRepository
import com.example.ucp2pam_0247.repositori.TernakRepository

interface AppContainer {
    val akunRepository: AkunRepository
    val ternakRepository: TernakRepository
    val tokenManager: TokenManager
}

class DefaultAppContainer(private val application: Application) : AppContainer {
    override val akunRepository: AkunRepository by lazy {
        NetworkAkunRepository(ApiConfig.serviceAkun)
    }

    override val ternakRepository: TernakRepository by lazy {
        NetworkTernakRepository(ApiConfig.serviceTernak)
    }

    override val tokenManager: TokenManager by lazy {
        TokenManager(application)
    }
}

class TernakApplication : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}
