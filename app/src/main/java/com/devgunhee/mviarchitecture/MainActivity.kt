package com.devgunhee.mviarchitecture

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.devgunhee.mviarchitecture.ui.screen.detail.DetailScreen
import com.devgunhee.mviarchitecture.ui.screen.example.ExampleScreen
import com.devgunhee.mviarchitecture.ui.theme.MviArchitectureTheme
import kotlinx.serialization.Serializable

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MviArchitectureTheme {
                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = Example
                ) {
                    composable<Example> {
                        ExampleScreen(navigateToDetail = { navController.navigate(Detail) })
                    }

                    composable<Detail> {
                        DetailScreen()
                    }
                }
            }
        }
    }
}

@Serializable
object Example

@Serializable
object Detail