package com.metalref.app.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.metalref.app.ui.screens.converter.ConverterScreen
import com.metalref.app.ui.screens.cutting.CuttingScreen
import com.metalref.app.ui.screens.favorites.FavoritesScreen
import com.metalref.app.ui.screens.feedback.FeedbackScreen
import com.metalref.app.ui.screens.grinding.GrindingScreen
import com.metalref.app.ui.screens.home.HomeScreen
import com.metalref.app.ui.screens.inserts.InsertsScreen
import com.metalref.app.ui.screens.search.SearchScreen
import com.metalref.app.ui.screens.steels.SteelsScreen
import com.metalref.app.ui.screens.threads.ThreadCalcScreen
import com.metalref.app.ui.screens.udg.UdgScreen
import com.metalref.app.ui.screens.tolerances.TolerancesScreen
import com.metalref.app.ui.screens.weight.WeightScreen

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        enterTransition = {
            slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(220)) + fadeIn(tween(220))
        },
        exitTransition = {
            slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(220)) + fadeOut(tween(180))
        },
        popEnterTransition = {
            slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(220)) + fadeIn(tween(220))
        },
        popExitTransition = {
            slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(220)) + fadeOut(tween(180))
        }
    ) {

        composable(Screen.Home.route) {
            HomeScreen(navController = navController)
        }

        composable(Screen.ThreadCalc.route) {
            ThreadCalcScreen(onBack = { navController.popBackStack() })
        }

        composable(Screen.DividingHead.route) {
            UdgScreen(onBack = { navController.popBackStack() })
        }

        composable(Screen.Tolerances.route) { TolerancesScreen(navController) }
        composable(Screen.Cutting.route)    { CuttingScreen(navController) }
        composable(Screen.Inserts.route)    { InsertsScreen(navController) }
        composable(Screen.Weight.route)     { WeightScreen(navController) }
        composable(Screen.Steels.route)     { SteelsScreen(navController) }
        composable(Screen.Converter.route)  { ConverterScreen(navController) }
        composable(Screen.Grinding.route)   { GrindingScreen(onBack = { navController.popBackStack() }) }
        composable(Screen.Favorites.route)  { FavoritesScreen(navController) }
        composable(Screen.Feedback.route)   { FeedbackScreen(navController) }
        composable(Screen.Search.route)     { SearchScreen(navController) }
    }
}
