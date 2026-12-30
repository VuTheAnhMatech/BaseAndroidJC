package com.vutheanh.baseandroid.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.vutheanh.baseandroid.presentation.home.HomeScreen
import com.vutheanh.baseandroid.presentation.postdetail.PostDetailScreen
import com.vutheanh.baseandroid.presentation.settings.SettingsScreen
import kotlinx.serialization.Serializable
import org.koin.compose.viewmodel.koinViewModel

@Serializable data object HomeRoute

@Serializable data class PostDetailRoute(val postId: Int)

@Serializable data object SettingsRoute

@Composable
fun AppNavHost(navController: NavHostController = rememberNavController()) {
    NavHost(navController = navController, startDestination = HomeRoute) {
        composable<HomeRoute> {
            HomeScreen(
                viewModel = koinViewModel(),
                onOpenPost = { postId -> navController.navigate(PostDetailRoute(postId)) },
                onOpenSettings = { navController.navigate(SettingsRoute) }
            )
        }
        composable<PostDetailRoute> {
            PostDetailScreen(viewModel = koinViewModel(), onBack = { navController.navigateUp() })
        }
        composable<SettingsRoute> {
            SettingsScreen(viewModel = koinViewModel(), onBack = { navController.navigateUp() })
        }
    }
}
