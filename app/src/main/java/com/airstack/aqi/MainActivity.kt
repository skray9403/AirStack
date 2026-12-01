package com.airstack.aqi

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.airstack.aqi.data.AirSyncWorker
import com.airstack.aqi.ui.AirStackApp
import com.airstack.aqi.ui.AirStackViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: AirStackViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        AirSyncWorker.enqueue(applicationContext)
        setContent {
            AirStackApp(viewModel = viewModel)
        }
    }
}
