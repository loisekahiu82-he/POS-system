package com.example.possystem.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.possystem.ui.theme.screens.Dashboard
import com.example.possystem.ui.theme.screens.SplashScreen
import com.example.possystem.ui.theme.screens.login.LoginScreen
import com.example.possystem.ui.theme.screens.product.AddProductScreen
import com.example.possystem.ui.theme.screens.product.ProductListScreen
import com.example.possystem.ui.theme.screens.product.UpdateProductScreen
import com.example.possystem.ui.theme.screens.register.RegisterScreen

@Composable
fun AppNavHost(navController: NavHostController = rememberNavController(),
         startDestination:String = ROUTE_SPLASH){
    NavHost(
        navController = navController,
        startDestination = startDestination){
        composable(ROUTE_SPLASH){
            SplashScreen(navController)
        }
        composable(ROUTE_REGISTER){ 
            RegisterScreen(navController) 
        }
        composable(ROUTE_LOGIN){
            LoginScreen(navController)
        }
        composable(ROUTE_DASHBOARD){
            Dashboard(navController)
        }
        composable(ROUTE_ADD_PRODUCT){
            AddProductScreen(navController)
        }
        composable(ROUTE_VIEW_PRODUCT) {
            ProductListScreen(navController)
        }
        composable(ROUTE_UPDATE_PRODUCT,
            arguments = listOf(navArgument("productId")
            { type = NavType.StringType })){
            backStackEntry ->
            val productId = backStackEntry.arguments?.getString("productId")!!
            UpdateProductScreen(navController, productId)
        }
    }
}
