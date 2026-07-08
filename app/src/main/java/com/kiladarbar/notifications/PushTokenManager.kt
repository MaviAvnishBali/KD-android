package com.kiladarbar.notifications

import android.util.Log
import com.google.firebase.messaging.FirebaseMessaging
import com.kiladarbar.data.local.SessionManager
import com.kiladarbar.data.remote.ApiService
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

/**
 * Registers this device's FCM token with the backend so the server can target
 * it. Idempotent: the backend upserts by token. Call [syncToken] whenever the
 * user becomes authenticated, and [register] from `onNewToken` on refresh.
 */
@Singleton
class PushTokenManager @Inject constructor(
    private val apiService: ApiService,
    private val sessionManager: SessionManager,
) {

    /** Fetch the current token and register it — only if the user is signed in. */
    suspend fun syncToken() {
        if (!sessionManager.isLoggedIn()) return
        val token = currentToken() ?: return
        register(token)
    }

    /** Register a specific token (used from FCM's onNewToken). */
    suspend fun register(token: String) {
        if (!sessionManager.isLoggedIn()) return
        runCatching { apiService.updateFcmToken(token) }
            .onSuccess { Log.d(TAG, "FCM token registered with backend") }
            .onFailure { Log.w(TAG, "FCM token registration failed: ${it.message}") }
    }

    private suspend fun currentToken(): String? = suspendCancellableCoroutine { cont ->
        FirebaseMessaging.getInstance().token
            .addOnSuccessListener { cont.resume(it) }
            .addOnFailureListener {
                Log.w(TAG, "Could not fetch FCM token: ${it.message}")
                cont.resume(null)
            }
    }

    companion object {
        private const val TAG = "PushTokenManager"
    }
}
