package com.example.waqfblockchain

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.example.waqfblockchain.ui.navigation.NavGraph
import com.example.waqfblockchain.ui.theme.WaqfBlockchainTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WaqfBlockchainTheme {
                val navController = rememberNavController()
                NavGraph(navController = navController)
            }
        }
    }
}
