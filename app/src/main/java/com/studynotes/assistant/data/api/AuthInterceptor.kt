package com.studynotes.assistant.data.api

import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Attaches `Authorization: Bearer <idToken>` to every outgoing request,
 * using the currently signed-in Firebase user. Without this, the backend
 * rejects every request with 401 (see auth.py's get_current_user).
 *
 * Firebase's getIdToken(false) returns a cached token if it's still valid
 * and transparently refreshes it in the background if it's close to
 * expiring - safe to call on every request.
 */
class AuthInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val user = FirebaseAuth.getInstance().currentUser

        if (user == null) {
            return chain.proceed(original)
        }

        // Interceptors run on a background thread already (OkHttp dispatcher),
        // so a blocking wait here is safe and keeps this interceptor simple -
        // no need to thread Flow/suspend through Retrofit's call adapter.
        val token = try {
            kotlinx.coroutines.runBlocking { user.getIdToken(false).await()?.token }
        } catch (e: Exception) {
            null
        }

        val authed = if (token != null) {
            original.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            original
        }

        return chain.proceed(authed)
    }
}
