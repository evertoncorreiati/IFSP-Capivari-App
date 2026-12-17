package br.com.minhasviagens

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import br.com.minhasviagens.ui.AppNavHost
import br.com.minhasviagens.ui.theme.MinhasViagensTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            MinhasViagensTheme {
                AppNavHost()
            }
        }
    }
}
