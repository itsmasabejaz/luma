package com.paandaaa.luma.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.paandaaa.luma.ui.screens.CameraScreen
import com.paandaaa.luma.ui.screens.HomeScreen
import com.paandaaa.luma.ui.screens.ResultScreen
import com.paandaaa.luma.ui.screens.ProductDetailsScreen
import com.paandaaa.luma.ui.screens.LoginScreen
import com.paandaaa.luma.ui.screens.RegisterScreen
import com.paandaaa.luma.ui.screens.CartScreen
import androidx.navigation.toRoute

@Composable
fun MainNavigation(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screens.Login,
        modifier = modifier
    ) {
        composable<Screens.Login> {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Screens.Home) {
                        popUpTo(Screens.Login) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(Screens.Register)
                }
            )
        }

        composable<Screens.Register> {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.navigate(Screens.Home) {
                        popUpTo(Screens.Login) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }

        composable<Screens.Home> {
            HomeScreen(
                navController = navController,
                onProductClick = { productId ->
                    navController.navigate(Screens.ProductDetails(productId))
                }
            )
        }

        composable<Screens.Camera> {
            CameraScreen(
                onBackClick = { navController.popBackStack() },
                onViewFullReport = { resultId ->
                    navController.navigate(Screens.Result(resultId))
                }
            )
        }

        composable<Screens.Result> { backStackEntry ->
            val args = backStackEntry.toRoute<Screens.Result>()
            ResultScreen(
                resultId = args.resultId,
                onBack = { 
                    navController.navigate(Screens.Home) {
                        popUpTo(Screens.Home) { inclusive = true }
                    }
                }
            )
        }

        composable<Screens.ProductDetails> { backStackEntry ->
            val args = backStackEntry.toRoute<Screens.ProductDetails>()
            ProductDetailsScreen(
                productId = args.productId,
                onBackClick = { navController.popBackStack() },
                onCartClick = { navController.navigate(Screens.Cart) }
            )
        }

        composable<Screens.Cart> {
            CartScreen(
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}