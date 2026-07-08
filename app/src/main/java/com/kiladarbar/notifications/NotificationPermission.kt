package com.kiladarbar.notifications

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat

/**
 * Android 13+ (API 33) requires an explicit runtime grant for POST_NOTIFICATIONS.
 * Below 33 notifications are allowed by default, so we report `granted`.
 *
 * UX rule: never ask cold. Call [shouldRequest] only after the user has seen
 * value (e.g. placed an order, opened the notification centre) and show a short
 * pre-permission rationale first, so the real system dialog gets a yes.
 */
object NotificationPermission {

    val required: Boolean get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

    fun isGranted(context: Context): Boolean {
        if (!required) return true
        return ContextCompat.checkSelfPermission(
            context, Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun shouldRequest(context: Context): Boolean = required && !isGranted(context)

    /** The permission string, for use with a Compose ActivityResult launcher. */
    val permission: String
        get() = if (required) Manifest.permission.POST_NOTIFICATIONS else ""
}
