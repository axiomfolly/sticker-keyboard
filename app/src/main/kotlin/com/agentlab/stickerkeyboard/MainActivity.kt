package com.agentlab.stickerkeyboard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.agentlab.stickerkeyboard.ui.packs.PacksScreen
import com.agentlab.stickerkeyboard.ui.stickers.StickersScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFF0D0D0D)
                ) {
                    val navController = rememberNavController()
                    NavHost(navController = navController, startDestination = "packs") {
                        composable("packs") {
                            PacksScreen(
                                onPackClick = { pack ->
                                    navController.navigate("stickers/${pack.id}/${pack.name}")
                                }
                            )
                        }
                        composable(
                            route = "stickers/{packId}/{packName}",
                            arguments = listOf(
                                navArgument("packId") { type = NavType.StringType },
                                navArgument("packName") { type = NavType.StringType }
                            )
                        ) { backStack ->
                            val packName = backStack.arguments?.getString("packName") ?: ""
                            StickersScreen(packName = packName)
                        }
                    }
                }
            }
        }
    }
}
