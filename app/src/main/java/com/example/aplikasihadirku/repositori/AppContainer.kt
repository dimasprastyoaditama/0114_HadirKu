package com.example.aplikasihadirku.repositori

import android.content.Context
import com.example.aplikasihadirku.apiservice.AuthInterceptor
import com.example.aplikasihadirku.apiservice.HadirKuApiService
import com.example.aplikasihadirku.apiservice.TokenAuthenticator
import com.example.aplikasihadirku.local.TokenManager
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

interface AppContainer {
    val tokenManager: TokenManager
    val hadirKuRepository: HadirKuRepository
}

class DefaultAppContainer(
    private val context: Context
) : AppContainer {

    companion object {
        // Konfigurasi alamat server REST API HadirKu:
        // - Emulator Android (AVD) : "http://10.0.2.2:3000/"
        // - HP fisik (Wi-Fi sama) : "http://<IP-LAN-LAPTOP>:3000/" (contoh: "http://192.168.0.199:3000/")
        const val BASE_URL = "http://192.168.0.199:3000/"
        // const val BASE_URL = "http://10.0.2.2:3000/"
    }

    override val tokenManager: TokenManager by lazy {
        TokenManager(context.applicationContext)
    }

    private val loggingInterceptor: HttpLoggingInterceptor by lazy {
        HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(tokenManager))
            .authenticator(TokenAuthenticator(tokenManager, BASE_URL))
            .addInterceptor(loggingInterceptor)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    private val retrofitService: HadirKuApiService by lazy {
        retrofit.create(HadirKuApiService::class.java)
    }

    override val hadirKuRepository: HadirKuRepository by lazy {
        HadirKuRepository(retrofitService, tokenManager)
    }
}