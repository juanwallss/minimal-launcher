package com.jparedes.minimallauncher

import android.content.pm.ApplicationInfo as AI

/**
 * App categories for the search screen. Android's own category covers social, games, media, maps, news and
 * productivity; banking and shopping aren't a thing there, so well-known packages fill them in. The owner's choice
 * (pref "cat:<pkg>": a key, or "-" for none) wins over both.
 */
enum class Category(val key: String, val label: Int) {
    BANK("bank", R.string.cat_bank), SHOP("shop", R.string.cat_shop), SOCIAL("social", R.string.cat_social),
    GAMES("games", R.string.cat_games), MUSIC("music", R.string.cat_music), VIDEO("video", R.string.cat_video),
    PHOTOS("photos", R.string.cat_photos), MAPS("maps", R.string.cat_maps), NEWS("news", R.string.cat_news),
    WORK("work", R.string.cat_work);

    companion object {
        fun of(key: String?) = entries.find { it.key == key }

        // ponytail: package-name hints, extend the lists (or pick the category from the app's menu) when one is missed
        private val BANK_HINTS = listOf("bank", "bbva", "bancomer", "banamex", "santander", "banorte", "hsbc", "scotia", "inbursa",
            "bancoazteca", "bancoppel", "paypal", "mercadopago", "com.nu.", "revolut", "transferwise", "americanexpress", "venmo", "squareup.cash")
        private val SHOP_HINTS = listOf("com.amazon.mshop", "mercadolibre", "shein", "temu", "aliexpress", "alibaba", "walmart", "liverpool",
            "ebay", "etsy", "costco", "coppel", "ubereats", "rappi", "doordash", "didi.food")
        private val SOCIAL_HINTS = listOf("whatsapp", "telegram", "instagram", "facebook", "twitter", "zhiliaoapp", "tiktok", "snapchat",
            "reddit", "discord", "linkedin", "pinterest", "bluesky", "signal")

        fun detect(pkg: String, sysCat: Int): Category? {
            val p = pkg.lowercase()
            return when {
                BANK_HINTS.any { it in p } -> BANK
                SHOP_HINTS.any { it in p } -> SHOP
                SOCIAL_HINTS.any { it in p } -> SOCIAL
                else -> when (sysCat) {
                    AI.CATEGORY_GAME -> GAMES; AI.CATEGORY_AUDIO -> MUSIC; AI.CATEGORY_VIDEO -> VIDEO; AI.CATEGORY_IMAGE -> PHOTOS
                    AI.CATEGORY_SOCIAL -> SOCIAL; AI.CATEGORY_NEWS -> NEWS; AI.CATEGORY_MAPS -> MAPS; AI.CATEGORY_PRODUCTIVITY -> WORK
                    else -> null
                }
            }
        }
    }
}
