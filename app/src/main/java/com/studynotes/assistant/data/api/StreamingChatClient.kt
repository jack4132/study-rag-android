package com.studynotes.assistant.data.api

import com.google.gson.Gson
import com.studynotes.assistant.data.model.ChatRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOn
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import java.io.IOException

/**
 * Manual SSE (Server-Sent Events) client for our streaming chat endpoint.
 *
 * Why not just use Retrofit/a library? Same reasoning as our React web
 * client (see study-notes-rag-web/src/api.js): native EventSource-style
 * clients only support GET requests, but our endpoint needs POST (to send
 * the question body). So we open the connection manually with OkHttp and
 * parse the "data: ...\n\n" SSE wire format ourselves.
 */
object StreamingChatClient {

    private val gson = Gson()

    fun streamChat(message: String, source: String?): Flow<String> = callbackFlow {
        val requestBody = gson.toJson(ChatRequest(message, source))
            .toRequestBody("application/json".toMediaType())

        val request = Request.Builder()
            .url("${RetrofitClient.baseUrl}api/chat/stream")
            .post(requestBody)
            .build()

        val call = RetrofitClient.rawOkHttpClient.newCall(request)

        call.enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                close(e)
            }

            override fun onResponse(call: Call, response: Response) {
                val body = response.body?.source()
                try {
                    var buffer = ""
                    while (body != null && !body.exhausted()) {
                        val chunk = body.readUtf8(minOf(1024L, body.buffer.size))
                        buffer += chunk

                        // SSE messages are separated by a blank line ("\n\n")
                        while (buffer.contains("\n\n")) {
                            val idx = buffer.indexOf("\n\n")
                            val part = buffer.substring(0, idx)
                            buffer = buffer.substring(idx + 2)

                            if (part.startsWith("data: ")) {
                                val data = part.removePrefix("data: ")
                                if (data == "[DONE]") {
                                    close()
                                    return
                                }
                                // Undo the newline-escaping done on the backend
                                trySend(data.replace("\\n", "\n"))
                            }
                        }
                    }
                    close()
                } catch (e: Exception) {
                    close(e)
                }
            }
        })

        awaitClose { call.cancel() }
    }.flowOn(Dispatchers.IO)
}
