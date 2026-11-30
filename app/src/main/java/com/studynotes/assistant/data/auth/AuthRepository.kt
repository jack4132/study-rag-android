package com.studynotes.assistant.data.auth

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.tasks.await

/**
 * Wraps Firebase Auth (email/password) + Google Sign-In (via Credential
 * Manager, the current recommended API - replaces the deprecated
 * GoogleSignInClient/GoogleSignInOptions flow).
 *
 * `GOOGLE_WEB_CLIENT_ID` is the "client_type: 3" OAuth client from
 * google-services.json - Firebase auto-creates this when you register an
 * Android app and add a SHA-1 fingerprint. It is NOT secret and is safe
 * to keep in source (same way it's safe to ship in google-services.json).
 */
object AuthRepository {

    private const val GOOGLE_WEB_CLIENT_ID =
        "397612386468-cf04bramsiu4ju07e7dv8ts1d488to06.apps.googleusercontent.com"

    private val firebaseAuth get() = FirebaseAuth.getInstance()

    val currentUser: FirebaseUser? get() = firebaseAuth.currentUser

    fun addAuthStateListener(listener: (FirebaseUser?) -> Unit) {
        firebaseAuth.addAuthStateListener { auth -> listener(auth.currentUser) }
    }

    fun signOut() {
        firebaseAuth.signOut()
    }

    suspend fun signInWithEmail(email: String, password: String): Result<FirebaseUser> {
        return try {
            val result = firebaseAuth.signInWithEmailAndPassword(email, password).await()
            Result.success(result.user!!)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signUpWithEmail(email: String, password: String): Result<FirebaseUser> {
        return try {
            val result = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            Result.success(result.user!!)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun sendPasswordReset(email: String): Result<Unit> {
        return try {
            firebaseAuth.sendPasswordResetEmail(email).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Launches the system "Sign in with Google" bottom sheet via Credential
     * Manager, exchanges the returned Google ID token for a Firebase
     * credential, and signs the user into Firebase.
     */
    suspend fun signInWithGoogle(context: Context): Result<FirebaseUser> {
        return try {
            val credentialManager = CredentialManager.create(context)

            val googleIdOption = GetSignInWithGoogleOption.Builder(GOOGLE_WEB_CLIENT_ID).build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val result = credentialManager.getCredential(context, request)
            val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(result.credential.data)

            val firebaseCredential = GoogleAuthProvider.getCredential(
                googleIdTokenCredential.idToken,
                null,
            )
            val authResult = firebaseAuth.signInWithCredential(firebaseCredential).await()
            Result.success(authResult.user!!)
        } catch (e: GetCredentialException) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
