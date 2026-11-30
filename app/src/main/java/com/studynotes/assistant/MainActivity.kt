package com.studynotes.assistant

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.studynotes.assistant.ui.navigation.Screen
import com.studynotes.assistant.ui.navigation.bottomNavScreens
import com.studynotes.assistant.ui.screens.BoardScreen
import com.studynotes.assistant.ui.screens.ChatScreen
import com.studynotes.assistant.ui.screens.LoginScreen
import com.studynotes.assistant.ui.theme.StudyNotesTheme
import com.studynotes.assistant.viewmodel.AppViewModel
import com.studynotes.assistant.viewmodel.AuthViewModel
import java.io.File
import java.io.FileOutputStream

/**
 * Single-Activity architecture (no Fragments) - every "screen" is just a
 * @Composable function, navigated between via Jetpack Navigation-Compose's
 * NavHost. This is Google's current recommended pattern for new Compose
 * apps (see our earlier discussion on why we skipped Fragments entirely).
 */
class MainActivity : ComponentActivity() {

    private val viewModel: AppViewModel by viewModels()
    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            StudyNotesTheme {
                val authState by authViewModel.uiState.collectAsState()
                when {
                    authState.isLoading -> {
                        // brief splash while Firebase reports initial auth state
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {}
                    }
                    authState.user == null -> LoginScreen(authViewModel)
                    else -> {
                        LaunchedEffect(authState.user?.uid) {
                            viewModel.resetForNewUser()
                        }
                        AppRoot(viewModel, onSignOutClick = { authViewModel.signOut() })
                    }
                }
            }
        }
    }
}

@Composable
fun AppRoot(viewModel: AppViewModel, onSignOutClick: () -> Unit) {
    val navController = rememberNavController()
    val context = LocalContext.current

    val toast by viewModel.toastMessage.collectAsState()
    LaunchedEffect(toast) {
        if (toast != null) {
            kotlinx.coroutines.delay(3000)
            viewModel.clearToast()
        }
    }

    // Simple file picker launcher for upload (PDF only)
    val filePickerLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            // Copy the picked content:// Uri into a real File, since our
            // ViewModel/Retrofit upload path works with java.io.File.
            val inputStream = context.contentResolver.openInputStream(uri)
            val fileName = "upload_${System.currentTimeMillis()}.pdf"
            val tempFile = File(context.cacheDir, fileName)
            inputStream?.use { input ->
                FileOutputStream(tempFile).use { output -> input.copyTo(output) }
            }
            viewModel.uploadDocument(tempFile, mode = "basic")
        }
    }

    Scaffold(
        bottomBar = { AppBottomNav(navController) },
        snackbarHost = {
            if (toast != null) {
                Snackbar { Text(toast!!.first) }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Board.route,
            modifier = Modifier.padding(innerPadding).fillMaxSize(),
        ) {
            composable(Screen.Board.route) {
                BoardScreen(
                    viewModel = viewModel,
                    onUploadClick = { filePickerLauncher.launch("application/pdf") },
                    onDocumentClick = { filename ->
                        viewModel.selectSource(filename)
                        navController.navigate(Screen.Chat.route)
                    },
                    onSignOutClick = onSignOutClick,
                )
            }
            composable(Screen.Chat.route) { ChatScreen(viewModel) }
        }
    }
}

@Composable
fun AppBottomNav(navController: androidx.navigation.NavController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    NavigationBar {
        bottomNavScreens.forEach { screen ->
            val icon = when (screen) {
                Screen.Board -> Icons.Default.Layers
                Screen.Chat -> Icons.Default.Chat
            }
            NavigationBarItem(
                icon = { Icon(icon, contentDescription = screen.label) },
                label = { Text(screen.label) },
                selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                onClick = {
                    navController.navigate(screen.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
            )
        }
    }
}
