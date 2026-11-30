package com.studynotes.assistant.ui.screens

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.unit.dp
import com.studynotes.assistant.ui.theme.AppColors

/**
 * Placeholder - flashcards / pinned citations are a later-phase feature,
 * not built yet (matches note in our web app's Study Buddy tab).
 */
@Composable
fun StudyBuddyScreen() {
    Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Text(
            "\uD83D\uDCCC Study Buddy (flashcards / pinned citations)\n\nNoted as a later-phase feature \u2014 not built yet",
            color = AppColors.colors.textSecondary,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}
