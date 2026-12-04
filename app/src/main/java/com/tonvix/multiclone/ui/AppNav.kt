package com.tonvix.multiclone.ui

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.tonvix.multiclone.ui.screens.AddCloneScreen
import com.tonvix.multiclone.ui.screens.HelpScreen
import com.tonvix.multiclone.ui.screens.HomeScreen

@Composable
fun AppNav() {
    val navController = rememberNavController()
    val viewModel: CloneViewModel = viewModel()
    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            HomeScreen(
                viewModel = viewModel,
                onAddClone = { navController.navigate("add") },
                onHelp = { navController.navigate("help") },
            )
        }
        composable("add") {
            AddCloneScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
            )
        }
        composable("help") {
            HelpScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
            )
        }
    }
}
