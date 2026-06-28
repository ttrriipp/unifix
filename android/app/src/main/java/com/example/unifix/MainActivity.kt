package com.example.unifix

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.unifix.ui.app.BpsuMaintenanceApp
import com.example.unifix.ui.theme.UnifixTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            UnifixTheme(darkTheme = false) {
                BpsuMaintenanceApp()
            }
        }
    }
}
