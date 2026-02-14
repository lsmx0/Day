package com.lsmx.day

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.lsmx.day.ui.navigation.NavGraph
import com.lsmx.day.ui.theme.DayTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DayTheme {
                val navController = rememberNavController()
                NavGraph(navController = navController)
            }
        }
    }
}