package com.studynotes.assistant.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.studynotes.assistant.data.model.ChatMessage
import com.studynotes.assistant.data.model.DocumentInfo
import com.studynotes.assistant.ui.theme.AppColors
import com.studynotes.assistant.viewmodel.AppViewModel

// Matches our web app's renderAnswerWithCitations() - parses
// "[source: file.pdf, page 7]" into separate text/citation segments.
private data class AnswerPart(val isCitation: Boolean, val text: String, val page: String = "")

private fun parseCitations(text: String): List<AnswerPart> {
    val regex = Regex("""\[source: (.*?), page (.*?)\]""")
    val parts = mutableListOf<AnswerPart>()
    var lastIndex = 0
    for (match in regex.findAll(text)) {
        if (match.range.first > lastIndex) {
            parts.add(AnswerPart(false, text.substring(lastIndex, match.range.first)))
        }
        parts.add(AnswerPart(true, "", match.groupValues[2]))
        lastIndex = match.range.last + 1
    }
    if (lastIndex < text.length) {
        parts.add(AnswerPart(false, text.substring(lastIndex)))
    }
    return parts
}

@Composable
fun ChatScreen(viewModel: AppViewModel) {
    val messages by viewModel.messages.collectAsState()
    val isStreaming by viewModel.isStreaming.collectAsState()
    val documents by viewModel.documents.collectAsState()
    val selectedSource by viewModel.selectedSource.collectAsState()
    val colors = AppColors.colors

    var input by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        DocumentScopeBar(
            documents = documents,
            selectedSource = selectedSource,
            onSelect = { viewModel.selectSource(it) },
        )

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(messages) { msg -> ChatBubble(msg) }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(colors.bgSurfaceSubtle)
                .padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Ask a question about your notes...") },
                enabled = !isStreaming,
                colors = TextFieldDefaults.colors(
                    unfocusedContainerColor = androidx.compose.ui.graphics.Color.Transparent,
                    focusedContainerColor = androidx.compose.ui.graphics.Color.Transparent,
                    unfocusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent,
                    focusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent,
                ),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = {
                    viewModel.sendMessage(input.trim())
                    input = ""
                }),
            )
            IconButton(onClick = {
                viewModel.sendMessage(input.trim())
                input = ""
            }, enabled = !isStreaming) {
                Icon(Icons.Default.Send, contentDescription = "Send", tint = colors.accentBtnBg)
            }
        }
    }
}

@Composable
private fun DocumentScopeBar(
    documents: List<DocumentInfo>,
    selectedSource: String?,
    onSelect: (String?) -> Unit,
) {
    val colors = AppColors.colors
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.bgSurfaceSubtle)
            .padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        item {
            ScopeChip(label = "All Documents", selected = selectedSource == null) { onSelect(null) }
        }
        items(documents) { doc ->
            ScopeChip(label = doc.filename, selected = selectedSource == doc.filename) {
                onSelect(doc.filename)
            }
        }
    }
}

@Composable
private fun ScopeChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val colors = AppColors.colors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) colors.citationBg else colors.bgSurface,
        contentColor = if (selected) colors.citationText else colors.textSecondary,
    ) {
        Text(
            label,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelMedium,
        )
    }
}

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun ChatBubble(msg: ChatMessage) {
    val colors = AppColors.colors
    val isUser = msg.role == "user"

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (isUser) colors.accentBtnBg else colors.bgSurfaceSubtle,
            modifier = Modifier.fillMaxWidth(0.85f),
        ) {
            if (isUser) {
                Text(
                    msg.text,
                    color = colors.accentBtnText,
                    modifier = Modifier.padding(12.dp),
                )
            } else {
                // Assistant message: render citation pills inline
                Column(modifier = Modifier.padding(12.dp)) {
                    val parts = parseCitations(msg.text)
                    androidx.compose.foundation.layout.FlowRow {
                        parts.forEach { part ->
                            if (part.isCitation) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = colors.citationBg,
                                    contentColor = colors.citationText,
                                    modifier = Modifier.padding(horizontal = 2.dp),
                                ) {
                                    Text(
                                        "p. ${part.page}",
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                }
                            } else {
                                Text(part.text, color = colors.textPrimary)
                            }
                        }
                    }
                }
            }
        }
    }
}
