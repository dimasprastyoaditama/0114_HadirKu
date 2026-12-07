package com.example.aplikasihadirku

import android.app.Application
import com.example.aplikasihadirku.repositori.AppContainer
import com.example.aplikasihadirku.repositori.DefaultAppContainer

class HadirKuApplication : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}