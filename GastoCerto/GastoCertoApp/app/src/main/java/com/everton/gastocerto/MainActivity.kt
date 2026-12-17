package com.everton.gastocerto

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.everton.gastocerto.ui.home.HomeScreen
import com.everton.gastocerto.ui.theme.GastoCertoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GastoCertoTheme {
                HomeScreen()
            }
        }
    }
}
