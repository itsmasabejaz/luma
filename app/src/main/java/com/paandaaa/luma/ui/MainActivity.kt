package com.paandaaa.luma.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.navigation.compose.rememberNavController
import com.paandaaa.luma.ui.navigation.MainNavigation
import com.paandaaa.luma.ui.screens.HomeScreen
import com.paandaaa.luma.ui.theme.LumaTheme
import dagger.hilt.android.AndroidEntryPoint



@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LumaTheme {
                // The NavController lives here at the root
                val navController = rememberNavController()
                MainNavigation(navController = navController)
            }
        }
    }
}
