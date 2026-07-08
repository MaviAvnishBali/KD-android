package com.kiladarbar.notifications

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.net.URL
import javax.inject.Inject

/**
 * Receives FCM messages and renders them through [KilaNotifier].
 *
 * We send **data-only** messages from the backend (not `notification` payloads)
 * so this code always runs and we keep full control of styling, grouping,
 * channels and deep links — in the foreground and the background alike.
 *
 * Expected data keys (all optional except `type`):
 *   type        = order | promo | reward | engagement | security
 *   channel     = <NotificationChannels id>          (override)
 *   id          = stable int id for de-dupe/replace
 *   title, body, cta, deep_link, image (url)
 *   order_id, stage, eta, rider_name, rider_phone     (order)
 *   flash       = true|false                          (promo)
 */
@AndroidEntryPoint
class KilaFirebaseMessagingService : FirebaseMessagingService() {

    @Inject lateinit var pushTokenManager: PushTokenManager

    private val notifier by lazy { KilaNotifier(applicationContext) }
    private val scope = CoroutineScope(Dispatchers.IO)

    override fun onMessageReceived(message: RemoteMessage) {
        val data = message.data
        val type = data["type"] ?: "promo"
        val id = data["id"]?.toIntOrNull() ?: (System.currentTimeMillis() and 0xFFFF).toInt()

        when (type) {
            "order" -> notifier.showOrder(
                KilaNotifier.Order(
                    orderId    = data["order_id"] ?: "unknown",
                    stage      = stageOf(data["stage"]),
                    title      = data["title"] ?: "Order update",
                    line       = data["body"] ?: "",
                    etaMinutes = data["eta"]?.toIntOrNull(),
                    riderName  = data["rider_name"],
                    riderPhone = data["rider_phone"],
                )
            )

            "reward" -> notifier.showReward(
                id, data["title"] ?: "You've earned a reward",
                data["body"] ?: "", data["cta"] ?: "View rewards",
            )

            "engagement" -> notifier.showEngagement(
                id, data["title"] ?: "Kila Darbar",
                data["body"] ?: "", data["deep_link"] ?: DeepLinks.home(),
                data["cta"] ?: "Explore", gentle = data["gentle"]?.toBoolean() ?: true,
            )

            "security" -> notifier.showSecurity(
                id, data["title"] ?: "Security alert", data["body"] ?: "",
            )

            else -> notifier.showPromo(
                KilaNotifier.Promo(
                    id       = id,
                    title    = data["title"] ?: "A little something for you",
                    body     = data["body"] ?: "",
                    deepLink = data["deep_link"] ?: DeepLinks.offers(),
                    cta      = data["cta"] ?: "Order now",
                    image    = data["image"]?.let(::loadBitmap),
                    flash    = data["flash"]?.toBoolean() ?: false,
                )
            )
        }
    }

    override fun onNewToken(token: String) {
        Log.d(TAG, "FCM token refreshed: ${token.take(12)}…")
        // Register with the backend against the signed-in user (no-op if logged out).
        scope.launch { pushTokenManager.register(token) }
    }

    private fun stageOf(raw: String?): KilaNotifier.OrderStage =
        runCatching { KilaNotifier.OrderStage.valueOf((raw ?: "").uppercase()) }
            .getOrDefault(KilaNotifier.OrderStage.CONFIRMED)

    /** Runs on FCM's background thread, so a blocking fetch here is fine. */
    private fun loadBitmap(url: String): Bitmap? = runCatching {
        URL(url).openStream().use { BitmapFactory.decodeStream(it) }
    }.getOrNull()

    companion object {
        private const val TAG = "KilaFCM"
    }
}
