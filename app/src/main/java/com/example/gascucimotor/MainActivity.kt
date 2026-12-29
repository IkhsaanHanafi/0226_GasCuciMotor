package com.example.gascucimotor

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.gascucimotor.ui.navigation.AppNavGraph
import com.example.gascucimotor.ui.theme.GasCuciMotorTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = (application as GasCuciApp).container
        setContent {
            GasCuciMotorTheme {
                AppNavGraph(container)
            }
        }
    }
}
