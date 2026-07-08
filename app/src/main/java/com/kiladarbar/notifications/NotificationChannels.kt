package com.kiladarbar.notifications

import android.app.NotificationChannel
import android.app.NotificationChannelGroup
import android.app.NotificationManager
import android.content.Context

/**
 * Kila Darbar notification taxonomy.
 *
 * Channels are grouped so the user sees an organised, trustworthy settings
 * screen (Orders / Offers / For You / Rewards / Account) rather than a flat
 * wall of toggles. Importance is chosen per intent: anything the user is
 * actively waiting on (order + delivery) is HIGH; everything promotional is
 * DEFAULT or lower so we stay welcome, not noisy.
 *
 * minSdk is 26, so channels are always available — no version guards needed.
 */
object NotificationChannels {

    /** Channel groups shown as sections in system settings. */
    private enum class Group(val id: String, val title: String) {
        ORDERS("grp_orders", "Orders & Delivery"),
        PROMOS("grp_promos", "Offers & Deals"),
        FORYOU("grp_foryou", "For You"),
        REWARDS("grp_rewards", "Rewards & Membership"),
        ACCOUNT("grp_account", "Account & Security"),
    }

    /**
     * Every channel the app can post to. `id` values are the contract shared
     * with the backend/FCM payloads — keep them stable.
     */
    enum class Channel(
        val id: String,
        val title: String,
        val description: String,
        val importance: Int,
        private val group: Group,
        val showBadge: Boolean = true,
        val vibrate: Boolean = true,
    ) {
        // ── Orders & delivery — the user is waiting; be prompt and prominent ──
        ORDER_STATUS(
            "order_status", "Order updates",
            "Confirmations and kitchen progress for your orders",
            NotificationManager.IMPORTANCE_HIGH, Group.ORDERS,
        ),
        ORDER_DELIVERY(
            "order_delivery", "Live delivery",
            "Out-for-delivery, rider arriving and delivered alerts",
            NotificationManager.IMPORTANCE_HIGH, Group.ORDERS,
        ),

        // ── Promotions — welcome, never nagging ──
        PROMO_OFFERS(
            "promo_offers", "Offers & coupons",
            "Handpicked deals, cashback and coupons",
            NotificationManager.IMPORTANCE_DEFAULT, Group.PROMOS,
        ),
        PROMO_FLASH(
            "promo_flash", "Flash sales",
            "Time-limited drops worth knowing about right away",
            NotificationManager.IMPORTANCE_HIGH, Group.PROMOS, vibrate = true,
        ),

        // ── For You — gentle, habit-forming, easy to silence ──
        FORYOU_REMINDERS(
            "foryou_reminders", "Reminders",
            "Cart nudges, mealtime prompts and gentle check-ins",
            NotificationManager.IMPORTANCE_LOW, Group.FORYOU, vibrate = false,
        ),
        FORYOU_RECOMMEND(
            "foryou_recommend", "Recommendations",
            "New dishes, chef's specials and picks based on your taste",
            NotificationManager.IMPORTANCE_DEFAULT, Group.FORYOU,
        ),
        FORYOU_ALERTS(
            "foryou_alerts", "Wishlist & price alerts",
            "Back-in-stock, price drops and favourites available again",
            NotificationManager.IMPORTANCE_DEFAULT, Group.FORYOU,
        ),

        // ── Rewards ──
        REWARDS(
            "rewards", "Rewards & milestones",
            "Points earned, cashback, tiers and achievements",
            NotificationManager.IMPORTANCE_DEFAULT, Group.REWARDS,
        ),

        // ── Account & security — trust-critical ──
        ACCOUNT_SECURITY(
            "account_security", "Security",
            "Sign-ins, payments and account changes",
            NotificationManager.IMPORTANCE_HIGH, Group.ACCOUNT, showBadge = true,
        ),
        ACCOUNT_UPDATES(
            "account_updates", "Account",
            "Profile completion and general account notices",
            NotificationManager.IMPORTANCE_LOW, Group.ACCOUNT, vibrate = false,
        );
    }

    private const val ACCENT_GOLD = 0xFFD4AF37.toInt()

    /** Idempotent — safe to call on every app start. */
    fun register(context: Context) {
        val nm = context.getSystemService(NotificationManager::class.java) ?: return

        Group.values().forEach { g ->
            nm.createNotificationChannelGroup(NotificationChannelGroup(g.id, g.title))
        }

        Channel.values().forEach { c ->
            val channel = NotificationChannel(c.id, c.title, c.importance).apply {
                description = c.description
                group = c.groupId()
                setShowBadge(c.showBadge)
                enableLights(true)
                lightColor = ACCENT_GOLD
                enableVibration(c.vibrate)
                if (c.vibrate) vibrationPattern = longArrayOf(0, 120, 80, 120)
            }
            nm.createNotificationChannel(channel)
        }
    }

    private fun Channel.groupId(): String = when (this) {
        Channel.ORDER_STATUS, Channel.ORDER_DELIVERY -> Group.ORDERS.id
        Channel.PROMO_OFFERS, Channel.PROMO_FLASH -> Group.PROMOS.id
        Channel.FORYOU_REMINDERS, Channel.FORYOU_RECOMMEND, Channel.FORYOU_ALERTS -> Group.FORYOU.id
        Channel.REWARDS -> Group.REWARDS.id
        Channel.ACCOUNT_SECURITY, Channel.ACCOUNT_UPDATES -> Group.ACCOUNT.id
    }

    /** Resolve a channel id (e.g. from an FCM payload) back to our enum. */
    fun byId(id: String?): Channel =
        Channel.values().firstOrNull { it.id == id } ?: Channel.PROMO_OFFERS
}
