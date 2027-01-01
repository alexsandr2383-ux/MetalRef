package com.metalref.app.ui.navigation

sealed class Screen(val route: String) {
    object Home       : Screen("home")
    object ThreadCalc : Screen("thread_calc")
    object DividingHead : Screen("dividing_head")
    object Tolerances : Screen("tolerances")
    object Cutting    : Screen("cutting")
    object Inserts    : Screen("inserts")
    object Weight     : Screen("weight")
    object Steels     : Screen("steels")
    object Converter  : Screen("converter")
    object Grinding   : Screen("grinding")
    object Favorites  : Screen("favorites")
    object Feedback   : Screen("feedback")
    object Search     : Screen("search")
}
