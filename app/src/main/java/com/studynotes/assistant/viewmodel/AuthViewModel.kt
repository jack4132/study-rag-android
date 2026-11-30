package com.studynotes.assistant.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseUser
import com.studynotes.assistant.data.auth.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class AuthFormMode { SIGN_IN, SIGN_UP }

data class AuthUiState(
    val user: FirebaseUser? = null,
    val isLoading: Boolean = true, // true until first auth-state callback fires
    val isBusy: Boolean = false,
    val showEmailForm: Boolean = false,
    val formMode: AuthFormMode = AuthFormMode.SIGN_IN,
    val error: String? = null,
    val info: String? = null,
)

class AuthViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        AuthRepository.addAuthStateListener { user ->
            _uiState.value = _uiState.value.copy(user = user, isLoading = false)
        }
    }

    fun toggleEmailForm(show: Boolean) {
        _uiState.value = _uiState.value.copy(showEmailForm = show, error = null, info = null)
    }

    fun toggleFormMode() {
        val next = if (_uiState.value.formMode == AuthFormMode.SIGN_IN) AuthFormMode.SIGN_UP else AuthFormMode.SIGN_IN
        _uiState.value = _uiState.value.copy(formMode = next, error = null, info = null)
    }

    fun signInWithGoogle(context: Context) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isBusy = true, error = null)
            val result = AuthRepository.signInWithGoogle(context)
            result.onFailure { e ->
                _uiState.value = _uiState.value.copy(error = "Google sign-in failed. Please try again.")
            }
            _uiState.value = _uiState.value.copy(isBusy = false)
        }
    }

    fun submitEmailForm(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = _uiState.value.copy(error = "Enter both email and password.")
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isBusy = true, error = null, info = null)
            val result = if (_uiState.value.formMode == AuthFormMode.SIGN_UP) {
                AuthRepository.signUpWithEmail(email, password)
            } else {
                AuthRepository.signInWithEmail(email, password)
            }
            result.onFailure { e ->
                _uiState.value = _uiState.value.copy(error = humanizeError(e.message))
            }
            _uiState.value = _uiState.value.copy(isBusy = false)
        }
    }

    fun forgotPassword(email: String) {
        if (email.isBlank()) {
            _uiState.value = _uiState.value.copy(error = "Enter your email above first, then tap Forgot.")
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(error = null, info = null)
            val result = AuthRepository.sendPasswordReset(email)
            result.onSuccess {
                _uiState.value = _uiState.value.copy(info = "Password reset email sent — check your inbox.")
            }
            result.onFailure { e ->
                _uiState.value = _uiState.value.copy(error = humanizeError(e.message))
            }
        }
    }

    fun signOut() {
        AuthRepository.signOut()
    }

    private fun humanizeError(message: String?): String {
        val msg = message ?: ""
        return when {
            msg.contains("no user record", ignoreCase = true) ||
                msg.contains("password is invalid", ignoreCase = true) ||
                msg.contains("INVALID_LOGIN_CREDENTIALS", ignoreCase = true) ->
                "No account found with that email/password."
            msg.contains("already in use", ignoreCase = true) ->
                "An account already exists with that email. Try signing in instead."
            msg.contains("WEAK_PASSWORD", ignoreCase = true) ->
                "Password should be at least 6 characters."
            msg.contains("badly formatted", ignoreCase = true) ->
                "That doesn't look like a valid email address."
            else -> "Something went wrong. Please try again."
        }
    }
}
