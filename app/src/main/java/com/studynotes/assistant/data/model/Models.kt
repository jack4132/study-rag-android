package com.studynotes.assistant.data.model

data class DocumentInfo(
    val filename: String,
    val chunk_count: Int,
)

data class DocumentsResponse(
    val total_chunks: Int,
    val documents: List<DocumentInfo>,
)

data class ChatRequest(
    val message: String,
    val source: String? = null,
)

data class ChatResponse(
    val answer: String,
)

data class UploadResponse(
    val filename: String? = null,
    val chunks_created: Int? = null,
    val mode: String? = null,
    val status: String? = null,
    val error: String? = null,
)

/** UI-side chat message model (not the API's request/response shape) */
data class ChatMessage(
    val role: String, // "user" | "assistant"
    val text: String,
)
