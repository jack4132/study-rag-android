package com.studynotes.assistant.ui.navigation

sealed class Screen(val route: String, val label: String) {
    object Board : Screen("board", "Board")
    object Chat : Screen("chat", "Chat")
}

val bottomNavScreens = listOf(Screen.Board, Screen.Chat)
