package com.jparedes.minimallauncher

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.net.HttpURLConnection
import java.net.URL

/**
 * Wallpapers from wallhaven.cc (public API, no key): portrait, safe-for-work, general + anime (no photos of people).
 * Settings → appearance → background → explore. What you search and the pictures you open are requested from Wallhaven.
 */
internal object Wallpapers {
    class Wall(val id: String, val thumb: String, val full: String, val width: Int, val height: Int)
    class Page(val walls: List<Wall>, val last: Int)

    /**
     * Wallhaven's "safe" rating still lets through a lot of posed people and suggestive anime, which isn't what a
     * home screen wants: every search leaves out those tags (scenes, landscapes and illustration remain).
     */
    private const val EXCLUDE = " -women -girls -\"anime girls\" -ecchi -lingerie -cleavage -thighs -bikini -model -legs -underwear -swimwear -\"long hair\""

    /** Most favorited portrait wallpapers for [query]. */
    fun search(query: String, page: Int): Page {
        val q = "&q=" + Uri.encode(query.trim() + EXCLUDE)
        val o = org.json.JSONObject(get("https://wallhaven.cc/api/v1/search?purity=100&categories=110&ratios=portrait&sorting=favorites&page=$page$q").decodeToString())
        val a = o.getJSONArray("data")
        val walls = (0 until a.length()).map { i ->
            a.getJSONObject(i).run {
                Wall(getString("id"), getJSONObject("thumbs").getString("original"), getString("path"), getInt("dimension_x"), getInt("dimension_y"))
            }
        }
        return Page(walls, o.getJSONObject("meta").optInt("last_page", page))
    }

    private fun get(url: String): ByteArray {
        val c = (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 6000; readTimeout = 20000
            setRequestProperty("User-Agent", "Minimal launcher")
        }
        try { return c.inputStream.use { it.readBytes() } } finally { c.disconnect() }
    }

    private val thumbs = LruCache<String, ImageBitmap>(80) // ~300×450 each: about 40 MB worst case

    fun cachedThumb(url: String): ImageBitmap? = thumbs.get(url)

    /** Thumbnail, from memory or the network (call off the main thread). */
    fun thumb(url: String): ImageBitmap? = thumbs.get(url) ?: runCatching {
        get(url).let { BitmapFactory.decodeByteArray(it, 0, it.size) }?.asImageBitmap()?.also { thumbs.put(url, it) }
    }.getOrNull()

    /** The full picture, downsampled to about [targetH] px tall (originals can be 8000 px). */
    fun full(url: String, targetH: Int): Bitmap? = runCatching {
        val bytes = get(url)
        val o = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, o)
        var s = 1
        while (o.outHeight / (s * 2) >= targetH) s *= 2
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, BitmapFactory.Options().apply { inSampleSize = s })
    }.getOrNull()

    /**
     * Crops [src] to the screen's shape at [bias] (-1 = left edge, 1 = right edge), scales it to the screen
     * and writes it as the launcher's photo background.
     */
    fun saveAsBackground(ctx: Context, src: Bitmap, bias: Float): Boolean = runCatching {
        val dm = ctx.resources.displayMetrics
        val sw = dm.widthPixels; val sh = dm.heightPixels
        val cropW = minOf(src.width, (src.height.toFloat() * sw / sh).toInt())
        val cropH = minOf(src.height, (cropW.toFloat() * sh / sw).toInt())
        val x = ((src.width - cropW) * (bias + 1f) / 2f).toInt().coerceIn(0, src.width - cropW)
        val y = (src.height - cropH) / 2
        val out = Bitmap.createScaledBitmap(Bitmap.createBitmap(src, x, y, cropW, cropH), sw, sh, true)
        java.io.File(ctx.filesDir, "background.jpg").outputStream().use { out.compress(Bitmap.CompressFormat.JPEG, 92, it) }
    }.isSuccess
}
