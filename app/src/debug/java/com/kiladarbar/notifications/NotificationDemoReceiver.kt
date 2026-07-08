package com.kiladarbar.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * DEBUG-ONLY. Lets us fire sample notifications from adb to preview styling on
 * a real device without a backend / FCM push. Never included in release builds.
 *
 * Examples:
 *   adb shell am broadcast -a com.kiladarbar.DEMO_NOTIFY --es type order --es stage OUT_FOR_DELIVERY \
 *     -n com.kiladarbar/.notifications.NotificationDemoReceiver
 *   adb shell am broadcast -a com.kiladarbar.DEMO_NOTIFY --es type showcase \
 *     -n com.kiladarbar/.notifications.NotificationDemoReceiver
 */
class NotificationDemoReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val n = KilaNotifier(context)
        when (intent.getStringExtra("type")) {
            "order" -> n.showOrder(sampleOrder(intent.getStringExtra("stage")))
            "promo" -> n.showPromo(samplePromo())
            "reward" -> n.showReward(501, "You just unlocked Gold tier 👑",
                "3,200 points banked. Your next order earns 2× — a complimentary dessert is one meal away.")
            "engagement" -> n.showEngagement(601, "Your Dal Makhani is waiting",
                "Still in your cart from earlier. Shall we get it simmering? Free delivery ends at midnight.",
                DeepLinks.cart(), "Resume order")
            "security" -> n.showSecurity(701, "New sign-in on Pixel 8",
                "We noticed a sign-in from Gurugram at 1:24 AM. Was this you? If not, secure your account now.")
            else -> showcase(n)
        }
    }

    private fun showcase(n: KilaNotifier) {
        n.showOrder(sampleOrder("PREPARING"))
        n.showPromo(samplePromo())
        n.showReward(501, "150 points added to your darbar",
            "That's ₹150 off your next royal feast. Points never expire.")
        n.showEngagement(601, "Chef's special tonight: Nihari",
            "Slow-cooked for 8 hours, served with saffron sheermal. Only 20 plates today.",
            DeepLinks.menu(), "See tonight's menu")
    }

    private fun sampleOrder(stage: String?): KilaNotifier.Order {
        val s = runCatching { KilaNotifier.OrderStage.valueOf((stage ?: "PREPARING").uppercase()) }
            .getOrDefault(KilaNotifier.OrderStage.PREPARING)
        val line = when (s) {
            KilaNotifier.OrderStage.CONFIRMED -> "Order #KD1287 confirmed. The kitchen has your Dal Makhani & Veg Biryani."
            KilaNotifier.OrderStage.PREPARING -> "Your feast is on the fire 🔥 Our chef is plating the Dal Makhani now."
            KilaNotifier.OrderStage.PACKED -> "Packed with care and sealed warm. A rider is being assigned."
            KilaNotifier.OrderStage.OUT_FOR_DELIVERY -> "Rehan is on the way with your order — 12 minutes out."
            KilaNotifier.OrderStage.ARRIVING -> "Rehan is arriving. Please keep your phone handy 🛵"
            KilaNotifier.OrderStage.DELIVERED -> "Delivered. Enjoy your royal feast — tap to rate & earn 50 points."
        }
        return KilaNotifier.Order(
            orderId = "KD1287",
            stage = s,
            title = "Kila Darbar • Order #KD1287",
            line = line,
            etaMinutes = if (s == KilaNotifier.OrderStage.OUT_FOR_DELIVERY) 12 else null,
            riderName = "Rehan",
            riderPhone = "+919999999999",
        )
    }

    private fun samplePromo() = KilaNotifier.Promo(
        id = 401,
        title = "A royal welcome — 20% off your first feast",
        body = "Hand-picked for you: flat 20% off today, up to ₹150. The darbar awaits your first order.",
        deepLink = DeepLinks.offers(),
        cta = "Claim offer",
        flash = false,
    )
}
