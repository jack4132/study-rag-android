package com.studynotes.assistant.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.studynotes.assistant.data.model.DocumentInfo
import com.studynotes.assistant.ui.theme.AppColors
import com.studynotes.assistant.viewmodel.AppViewModel

/**
 * Board tab - Phase 5.2 of the design spec: storage summary banner +
 * vertical list of document cards + FAB to upload.
 */
@Composable
fun BoardScreen(
    viewModel: AppViewModel,
    onUploadClick: () -> Unit,
    onDocumentClick: (String) -> Unit,
    onSignOutClick: () -> Unit,
) {
    val documents by viewModel.documents.collectAsState()
    val colors = AppColors.colors

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            StorageBanner(totalChunks = documents.sumOf { it.chunk_count }, onSignOutClick = onSignOutClick)

            Spacer(modifier = Modifier.height(12.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(1),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f),
            ) {
                items(documents) { doc ->
                    DocumentCard(doc = doc, onClick = { onDocumentClick(doc.filename) })
                }
            }
        }

        FloatingActionButton(
            onClick = onUploadClick,
            modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp),
            containerColor = colors.accentBtnBg,
            contentColor = colors.accentBtnText,
            shape = RoundedCornerShape(16.dp),
        ) {
            Icon(Icons.Default.Add, contentDescription = "Upload")
        }
    }
}

@Composable
private fun StorageBanner(totalChunks: Int, onSignOutClick: () -> Unit) {
    val colors = AppColors.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.bgSurface) // see note below re: Modifier.background import
            .padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            Text("Local Device Storage", fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
            Text("$totalChunks chunks indexed", color = colors.textSecondary, style = MaterialTheme.typography.labelSmall)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                color = colors.statusOfflineBg,
                contentColor = colors.statusOfflineText,
                shape = RoundedCornerShape(50),
            ) {
                Text("Synced", modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), style = MaterialTheme.typography.labelSmall)
            }
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(onClick = onSignOutClick, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Default.Logout, contentDescription = "Sign out", tint = colors.textSecondary)
            }
        }
    }
}

@Composable
private fun DocumentCard(doc: DocumentInfo, onClick: () -> Unit) {
    val colors = AppColors.colors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = colors.bgSurface,
        border = BorderStroke(1.dp, colors.borderDefault),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Default.Description, contentDescription = null, tint = colors.textSecondary)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(doc.filename, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
                Text("${doc.chunk_count} chunks", color = colors.textSecondary, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}
