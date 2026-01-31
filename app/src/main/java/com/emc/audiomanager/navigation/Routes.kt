package com.emc.audiomanager.navigation

sealed class Routes(val route: String) {
    object BottomHome : Routes("home_tab")
    object BottomPlay : Routes("play_tab")
}