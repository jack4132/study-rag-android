package com.studynotes.assistant.data.api

import com.studynotes.assistant.data.model.ChatRequest
import com.studynotes.assistant.data.model.ChatResponse
import com.studynotes.assistant.data.model.DocumentsResponse
import com.studynotes.assistant.data.model.UploadResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface ApiService {

    @GET("/api/documents")
    suspend fun getDocuments(): DocumentsResponse

    // Non-streaming chat - used as a fallback / simple test path.
    // Real chat UI uses the streaming version (see StreamingChatClient.kt),
    // since OkHttp/Retrofit's suspend functions don't naturally support
    // reading a live SSE stream token-by-token.
    @POST("/api/chat")
    suspend fun chat(@Body request: ChatRequest): ChatResponse

    @Multipart
    @POST("/api/upload")
    suspend fun uploadDocument(
        @Part file: MultipartBody.Part,
        @Part mode: MultipartBody.Part,
    ): UploadResponse
}
