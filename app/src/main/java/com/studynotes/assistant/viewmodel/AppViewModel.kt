package com.studynotes.assistant.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studynotes.assistant.data.api.RetrofitClient
import com.studynotes.assistant.data.api.StreamingChatClient
import com.studynotes.assistant.data.model.ChatMessage
import com.studynotes.assistant.data.model.DocumentInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

/**
 * Single shared ViewModel for the whole app (MVVM).
 * Single-Activity + Compose screens all read from this one source of
 * truth, same conceptual shape as our React app's top-level state.
 */
class AppViewModel : ViewModel() {

    // ---- Documents / Board state ----
    private val _documents = MutableStateFlow<List<DocumentInfo>>(emptyList())
    val documents: StateFlow<List<DocumentInfo>> = _documents.asStateFlow()

    private val _isUploading = MutableStateFlow(false)
    val isUploading: StateFlow<Boolean> = _isUploading.asStateFlow()

    private val _toastMessage = MutableStateFlow<Pair<String, Boolean>?>(null) // text, isSuccess
    val toastMessage: StateFlow<Pair<String, Boolean>?> = _toastMessage.asStateFlow()

    // ---- Chat state ----
    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _isStreaming = MutableStateFlow(false)
    val isStreaming: StateFlow<Boolean> = _isStreaming.asStateFlow()

    private val _selectedSource = MutableStateFlow<String?>(null) // null = All Documents
    val selectedSource: StateFlow<String?> = _selectedSource.asStateFlow()

    // NOTE: no automatic loadDocuments() here anymore - that used to run
    // immediately on ViewModel creation, before Firebase reports whether
    // anyone's signed in, which fired an unauthenticated request and a
    // spurious error toast on cold start. Documents are now loaded via
    // resetForNewUser() once MainActivity confirms a signed-in user.
    fun loadDocuments() {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.apiService.getDocuments()
                _documents.value = response.documents
            } catch (e: Exception) {
                showToast("Could not reach backend: ${e.message}", isSuccess = false)
            }
        }
    }

    fun selectSource(source: String?) {
        _selectedSource.value = source
    }

    /**
     * Clears all in-memory state (documents, chat) tied to the previous
     * user, then reloads this user's own documents. Call this whenever
     * the signed-in Firebase user changes (sign-out -> sign-in as someone
     * else) - otherwise the previous user's chat history/doc list would
     * briefly linger since this ViewModel is a singleton for the Activity.
     */
    fun resetForNewUser() {
        _messages.value = emptyList()
        _selectedSource.value = null
        _documents.value = emptyList()
        loadDocuments()
    }

    fun sendMessage(question: String) {
        if (question.isBlank() || _isStreaming.value) return

        _messages.value = _messages.value + ChatMessage("user", question)
        _messages.value = _messages.value + ChatMessage("assistant", "")
        _isStreaming.value = true

        StreamingChatClient.streamChat(question, _selectedSource.value)
            .onEach { token ->
                val current = _messages.value.toMutableList()
                val lastIndex = current.lastIndex
                current[lastIndex] = current[lastIndex].copy(
                    text = current[lastIndex].text + token
                )
                _messages.value = current
            }
            .catch { e ->
                showToast("Chat stream failed: ${e.message}", isSuccess = false)
                _isStreaming.value = false
            }
            .onCompletion { _isStreaming.value = false }
            .launchIn(viewModelScope)
    }

    fun uploadDocument(file: File, mode: String) {
        viewModelScope.launch {
            _isUploading.value = true
            try {
                val requestFile = file.asRequestBody("application/pdf".toMediaType())
                val filePart = MultipartBody.Part.createFormData("file", file.name, requestFile)
                val modePart = MultipartBody.Part.createFormData("mode", mode)

                val result = RetrofitClient.apiService.uploadDocument(filePart, modePart)

                if (result.error != null) {
                    showToast(result.error, isSuccess = false)
                } else {
                    showToast(
                        "\"${result.filename}\" uploaded (${result.mode}) \u2014 ${result.chunks_created} chunks indexed",
                        isSuccess = true,
                    )
                    loadDocuments()
                }
            } catch (e: Exception) {
                showToast("Upload failed: ${e.message}", isSuccess = false)
            } finally {
                _isUploading.value = false
            }
        }
    }

    fun showToast(message: String, isSuccess: Boolean) {
        _toastMessage.value = message to isSuccess
    }

    fun clearToast() {
        _toastMessage.value = null
    }
}
