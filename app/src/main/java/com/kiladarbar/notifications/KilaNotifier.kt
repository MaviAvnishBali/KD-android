package com.kiladarbar.notifications

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.kiladarbar.MainActivity
import com.kiladarbar.R

/**
 * The single place that builds and posts Kila Darbar notifications.
 *
 * Design intent:
 *  - One accent (royal gold) tints every notification for instant brand recall.
 *  - Order tracking is a *living* notification: one stable id per order that we
 *    update in place through the journey, with a progress bar and contextual
 *    actions — never a stack of duplicates.
 *  - Everything promotional is grouped with a summary so the shade stays tidy.
 *  - Copy is warm and specific; CTAs say exactly what happens.
 *
 * Stateless and cheap to construct: `KilaNotifier(context)`.
 */
class KilaNotifier(private val context: Context) {

    private val nm = NotificationManagerCompat.from(context)
    private val accent = 0xFFD4AF37.toInt() // royal gold

    // ── Order lifecycle ─────────────────────────────────────────────────────

    enum class OrderStage(
        val progress: Int,
        val ongoing: Boolean,
        val channel: NotificationChannels.Channel,
    ) {
        CONFIRMED(15, true, NotificationChannels.Channel.ORDER_STATUS),
        PREPARING(40, true, NotificationChannels.Channel.ORDER_STATUS),
        PACKED(65, true, NotificationChannels.Channel.ORDER_STATUS),
        OUT_FOR_DELIVERY(85, true, NotificationChannels.Channel.ORDER_DELIVERY),
        ARRIVING(95, true, NotificationChannels.Channel.ORDER_DELIVERY),
        DELIVERED(100, false, NotificationChannels.Channel.ORDER_DELIVERY),
    }

    data class Order(
        val orderId: String,
        val stage: OrderStage,
        val title: String,
        val line: String,
        val etaMinutes: Int? = null,
        val riderName: String? = null,
        val riderPhone: String? = null,
    )

    fun showOrder(order: Order) {
        if (!canPost()) return
        val id = orderNotifId(order.orderId)
        val track = deepLink(DeepLinks.orderTracking(order.orderId), id)

        val builder = base(order.stage.channel)
            .setContentTitle(order.title)
            .setContentText(order.line)
            .setStyle(NotificationCompat.BigTextStyle().bigText(order.line))
            .setContentIntent(track)
            .setOnlyAlertOnce(true) // don't buzz on every progress tick
            .setOngoing(order.stage.ongoing)
            .setGroup(GROUP_ORDERS)

        if (order.stage == OrderStage.DELIVERED) {
            builder.setProgress(0, 0, false)
                .setAutoCancel(true)
                .setOngoing(false)
        } else {
            builder.setProgress(100, order.stage.progress, false)
        }

        order.etaMinutes?.let {
            builder.setSubText(if (it <= 1) "Arriving now" else "ETA $it min")
        }

        builder.addAction(0, "Track order", track)
        if (order.stage == OrderStage.OUT_FOR_DELIVERY || order.stage == OrderStage.ARRIVING) {
            order.riderPhone?.let { phone ->
                val call = PendingIntent.getActivity(
                    context, id + 1,
                    Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone")),
                    PendingIntent.FLAG_IMMUTABLE,
                )
                builder.addAction(0, "Call ${order.riderName ?: "rider"}", call)
            }
        }

        nm.notify(id, builder.build())
        if (order.stage != OrderStage.DELIVERED) postGroupSummary(GROUP_ORDERS, "Orders")
    }

    // ── Promotions (big-picture where an image is available) ─────────────────

    data class Promo(
        val id: Int,
        val title: String,
        val body: String,
        val deepLink: String,
        val cta: String = "Order now",
        val image: Bitmap? = null,
        val flash: Boolean = false,
    )

    fun showPromo(promo: Promo) {
        if (!canPost()) return
        val channel =
            if (promo.flash) NotificationChannels.Channel.PROMO_FLASH
            else NotificationChannels.Channel.PROMO_OFFERS
        val open = deepLink(promo.deepLink, promo.id)

        val builder = base(channel)
            .setContentTitle(promo.title)
            .setContentText(promo.body)
            .setContentIntent(open)
            .setAutoCancel(true)
            .setGroup(GROUP_PROMOS)
            .addAction(0, promo.cta, open)

        val image = promo.image
        if (image != null) {
            builder.setLargeIcon(image)
                .setStyle(
                    NotificationCompat.BigPictureStyle()
                        .bigPicture(image)
                        .bigLargeIcon(null as Bitmap?) // collapse thumb when expanded
                        .setSummaryText(promo.body),
                )
        } else {
            builder.setStyle(NotificationCompat.BigTextStyle().bigText(promo.body))
        }

        nm.notify(promo.id, builder.build())
        postGroupSummary(GROUP_PROMOS, "Offers for you")
    }

    // ── Rewards, engagement, security ───────────────────────────────────────

    fun showReward(id: Int, title: String, body: String, cta: String = "View rewards") {
        // Rewards live inside Profile until a dedicated Loyalty screen ships.
        simple(id, NotificationChannels.Channel.REWARDS, title, body, DeepLinks.profile(), cta)
    }

    fun showEngagement(
        id: Int,
        title: String,
        body: String,
        deepLink: String = DeepLinks.home(),
        cta: String = "Explore",
        gentle: Boolean = true,
    ) {
        val channel =
            if (gentle) NotificationChannels.Channel.FORYOU_REMINDERS
            else NotificationChannels.Channel.FORYOU_RECOMMEND
        simple(id, channel, title, body, deepLink, cta)
    }

    fun showSecurity(id: Int, title: String, body: String) {
        if (!canPost()) return
        val builder = base(NotificationChannels.Channel.ACCOUNT_SECURITY)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(deepLink(DeepLinks.home(), id))
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
        nm.notify(id, builder.build())
    }

    private fun simple(
        id: Int,
        channel: NotificationChannels.Channel,
        title: String,
        body: String,
        deepLink: String,
        cta: String,
    ) {
        if (!canPost()) return
        val open = deepLink(deepLink, id)
        val builder = base(channel)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(open)
            .setAutoCancel(true)
            .addAction(0, cta, open)
        nm.notify(id, builder.build())
    }

    // ── Shared builders / helpers ───────────────────────────────────────────

    private fun base(channel: NotificationChannels.Channel): NotificationCompat.Builder =
        NotificationCompat.Builder(context, channel.id)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(accent)
            .setColorized(false)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)

    private fun deepLink(link: String, requestCode: Int): PendingIntent {
        val intent = Intent(
            Intent.ACTION_VIEW, Uri.parse(link), context, MainActivity::class.java,
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        return PendingIntent.getActivity(
            context, requestCode, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
    }

    /** A collapsible summary that keeps a group tidy in the shade. */
    private fun postGroupSummary(group: String, title: String) {
        val summary = NotificationCompat.Builder(context, NotificationChannels.Channel.PROMO_OFFERS.id)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(accent)
            .setContentTitle(title)
            .setGroup(group)
            .setGroupSummary(true)
            .setStyle(NotificationCompat.InboxStyle().setSummaryText(title))
            .build()
        nm.notify(group.hashCode(), summary)
    }

    private fun canPost(): Boolean = NotificationPermission.isGranted(context)

    private fun orderNotifId(orderId: String): Int = ORDER_ID_BASE + (orderId.hashCode() and 0xFFFF)

    companion object {
        private const val GROUP_ORDERS = "group_orders"
        private const val GROUP_PROMOS = "group_promos"
        private const val ORDER_ID_BASE = 10_000
    }
}
