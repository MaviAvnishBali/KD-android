package com.kiladarbar.notifications

/**
 * Canonical `kiladarbar://…` deep-link URIs. These are the single source of
 * truth shared by notification PendingIntents, FCM payloads and the Compose
 * navigation graph (see NavGraph `navDeepLink`).
 */
object DeepLinks {
    const val SCHEME = "kiladarbar"

    fun home() = "$SCHEME://home"
    fun menu(categoryId: Int? = null) =
        if (categoryId != null) "$SCHEME://menu?categoryId=$categoryId" else "$SCHEME://menu"
    fun item(itemId: String) = "$SCHEME://item/$itemId"
    fun cart() = "$SCHEME://cart"
    fun orderTracking(orderId: String) = "$SCHEME://order/$orderId/track"
    fun orders() = "$SCHEME://orders"
    fun profile() = "$SCHEME://profile"
    fun offers() = "$SCHEME://offers"
    fun loyalty() = "$SCHEME://loyalty"
    fun partyHall() = "$SCHEME://party-hall"

    /** Fallback for an unknown/absent payload link. */
    fun default() = home()
}
