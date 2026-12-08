package com.example.aplikasihadirku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.aplikasihadirku.ui.theme.AplikasiHadirkuTheme
import com.example.aplikasihadirku.uicontroller.PengelolaHalaman

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AplikasiHadirkuTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    PengelolaHalaman()
                }
            }
        }
    }
}