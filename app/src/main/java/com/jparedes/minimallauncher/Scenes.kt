package com.jparedes.minimallauncher

import android.graphics.Bitmap
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin
import kotlin.random.Random

/**
 * Wallpapers painted in code for the built-in themes (no image files, any screen size, same picture every time):
 * dusk mountains, night sky with a trail, gray dunes, fluid waves, sunset street. Written to background.jpg like a photo.
 */
internal object Scenes {
    fun paint(name: String, w: Int, h: Int): Bitmap {
        val b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(b)
        val r = Random(name.hashCode())
        when (name) {
            "dusk" -> dusk(c, w.toFloat(), h.toFloat(), r)
            "night" -> night(c, w.toFloat(), h.toFloat(), r)
            "dunes" -> dunes(c, w.toFloat(), h.toFloat(), r)
            "waves" -> waves(c, w.toFloat(), h.toFloat())
            "street" -> street(c, w.toFloat(), h.toFloat(), r)
        }
        return b
    }

    private fun aa() = Paint(Paint.ANTI_ALIAS_FLAG)

    private fun sky(c: Canvas, w: Float, h: Float, colors: IntArray, stops: FloatArray) =
        c.drawRect(0f, 0f, w, h, aa().apply { shader = LinearGradient(0f, 0f, 0f, h, colors, stops, Shader.TileMode.CLAMP) })

    private fun glow(c: Canvas, x: Float, y: Float, radius: Float, color: Int) =
        c.drawCircle(x, y, radius, aa().apply { shader = RadialGradient(x, y, radius, color, color and 0x00FFFFFF, Shader.TileMode.CLAMP) })

    private fun stars(c: Canvas, w: Float, maxY: Float, n: Int, r: Random, size: Float) {
        val p = aa()
        repeat(n) {
            p.color = 0xFFFFFFFF.toInt(); p.alpha = 40 + r.nextInt(200)
            c.drawCircle(r.nextFloat() * w, r.nextFloat() * maxY, size * (0.3f + r.nextFloat() * r.nextFloat() * 1.6f), p)
        }
    }

    /** Jagged ridge by midpoint displacement, filled down to the bottom. */
    private fun ridge(c: Canvas, w: Float, h: Float, baseY: Float, rough: Float, r: Random, fill: Paint) {
        val n = 256
        val ys = FloatArray(n + 1)
        ys[0] = baseY + (r.nextFloat() - 0.5f) * rough; ys[n] = baseY + (r.nextFloat() - 0.5f) * rough
        var step = n; var amp = rough
        while (step > 1) {
            var i = step / 2
            while (i < n) { ys[i] = (ys[i - step / 2] + ys[i + step / 2]) / 2 + (r.nextFloat() - 0.5f) * amp; i += step }
            step /= 2; amp *= 0.55f
        }
        val path = Path().apply {
            moveTo(0f, h); for (i in 0..n) lineTo(w * i / n, ys[i]); lineTo(w, h); close()
        }
        c.drawPath(path, fill)
    }

    private fun solid(color: Int) = aa().apply { this.color = color }

    private fun dusk(c: Canvas, w: Float, h: Float, r: Random) {
        sky(c, w, h, intArrayOf(0xFF1B1866.toInt(), 0xFF3D33C2.toInt(), 0xFF6C58DE.toInt(), 0xFFB27CC8.toInt(), 0xFFF2B062.toInt()), floatArrayOf(0f, 0.25f, 0.42f, 0.53f, 0.6f))
        stars(c, w, h * 0.3f, 60, r, w / 400)
        // a lit cloud: soft overlapping glows
        val cx = w * 0.5f; val cy = h * 0.13f
        glow(c, cx, cy, w * 0.6f, 0x44FFC46B)
        repeat(12) { glow(c, cx + (r.nextFloat() - 0.5f) * w * 0.45f, cy + (r.nextFloat() - 0.6f) * h * 0.05f, w * (0.08f + r.nextFloat() * 0.07f), 0xBBFFD06A.toInt()) }
        ridge(c, w, h, h * 0.5f, h * 0.12f, r, solid(0xFF7468D4.toInt()))
        ridge(c, w, h, h * 0.56f, h * 0.1f, r, solid(0xFF4C41A6.toInt()))
        ridge(c, w, h, h * 0.62f, h * 0.08f, r, solid(0xFF2C2570.toInt()))
        ridge(c, w, h, h * 0.68f, h * 0.05f, r, aa().apply { shader = LinearGradient(0f, h * 0.65f, 0f, h, 0xFF16122F.toInt(), 0xFF050409.toInt(), Shader.TileMode.CLAMP) })
    }

    private fun night(c: Canvas, w: Float, h: Float, r: Random) {
        sky(c, w, h, intArrayOf(0xFF050507.toInt(), 0xFF0B0B10.toInt(), 0xFF040405.toInt()), floatArrayOf(0f, 0.5f, 1f))
        // milky band from the top right to the bottom left
        val p = aa()
        repeat(4000) {
            val t = r.nextFloat()
            val off = ((r.nextFloat() + r.nextFloat() + r.nextFloat()) / 3f - 0.5f) * w * 0.5f
            p.color = 0xFFFFFFFF.toInt(); p.alpha = 10 + r.nextInt(50)
            c.drawCircle(w * (1.1f - t * 1.2f) + off, h * t + off * 0.4f, w / 900 * (0.5f + r.nextFloat()), p)
        }
        stars(c, w, h, 420, r, w / 450)
        // a long trail with a bright head
        val hx = w * 0.7f; val hy = h * 0.55f // below the clock
        for (k in -2..2) {
            val trail = aa().apply {
                strokeWidth = w / 260f; style = Paint.Style.STROKE
                shader = LinearGradient(hx, hy, hx - w * 0.12f, h, 0x99FFFFFF.toInt(), 0x00FFFFFF, Shader.TileMode.CLAMP)
            }
            c.drawLine(hx + k * w * 0.008f, hy, hx - w * 0.12f + k * w * 0.03f, h, trail)
        }
        glow(c, hx, hy, w * 0.05f, 0xCCFFFFFF.toInt())
    }

    private fun dunes(c: Canvas, w: Float, h: Float, r: Random) {
        sky(c, w, h, intArrayOf(0xFFC9C9C9.toInt(), 0xFF9A9A9A.toInt(), 0xFF6A6A6A.toInt()), floatArrayOf(0f, 0.2f, 0.3f))
        ridge(c, w, h, h * 0.27f, h * 0.03f, r, solid(0xFF7E7E7E.toInt()))
        val layers = 7
        for (i in 0 until layers) {
            val top = h * (0.27f + i * 0.095f)
            val ph = r.nextFloat() * 2 * PI.toFloat(); val ph2 = r.nextFloat() * 2 * PI.toFloat()
            val path = Path().apply {
                moveTo(0f, h)
                var x = 0f
                while (x <= w) {
                    val y = top + h * 0.035f * sin(x / w * 2.2f * PI.toFloat() + ph) + h * 0.015f * sin(x / w * 5.1f * PI.toFloat() + ph2)
                    lineTo(x, y); x += w / 120
                }
                lineTo(w, h); close()
            }
            val light = 0xFF000000.toInt() or (0x6E - i * 9).coerceAtLeast(0x22).let { (it shl 16) or (it shl 8) or it }
            c.drawPath(path, aa().apply { shader = LinearGradient(0f, top - h * 0.05f, 0f, top + h * 0.12f, light, 0xFF141414.toInt(), Shader.TileMode.CLAMP) })
        }
    }

    private fun waves(c: Canvas, w: Float, h: Float) {
        sky(c, w, h, intArrayOf(0xFF07072E.toInt(), 0xFF0B0B4A.toInt(), 0xFF050526.toInt()), floatArrayOf(0f, 0.6f, 1f))
        fun blob(path: Path, from: Int, to: Int, y0: Float, y1: Float) {
            c.drawPath(path, aa().apply { color = 0x88000010.toInt(); maskFilter = BlurMaskFilter(w / 18, BlurMaskFilter.Blur.NORMAL) })
            c.drawPath(path, aa().apply { shader = LinearGradient(0f, y0, w * 0.3f, y1, from, to, Shader.TileMode.CLAMP) })
        }
        blob(Path().apply {
            moveTo(0f, h * 0.18f); cubicTo(w * 0.35f, h * 0.2f, w * 0.45f, h * 0.36f, w * 0.62f, h * 0.48f)
            cubicTo(w * 0.8f, h * 0.6f, w * 0.7f, h * 0.38f, w, h * 0.3f); lineTo(w, 0f); lineTo(0f, 0f); close()
        }, 0xFF5B3FD9.toInt(), 0xFF1B2FC7.toInt(), 0f, h * 0.5f)
        blob(Path().apply {
            moveTo(w * 0.62f, 0f); cubicTo(w * 0.5f, h * 0.12f, w * 0.75f, h * 0.22f, w, h * 0.26f); lineTo(w, 0f); close()
        }, 0xFF04043A.toInt(), 0xFF0A0A55.toInt(), 0f, h * 0.25f)
        blob(Path().apply {
            moveTo(0f, h * 0.5f); cubicTo(w * 0.3f, h * 0.46f, w * 0.5f, h * 0.6f, w * 0.62f, h * 0.7f)
            cubicTo(w * 0.75f, h * 0.8f, w * 0.85f, h * 0.62f, w, h * 0.6f); lineTo(w, h); lineTo(0f, h); close()
        }, 0xFF8C7BF2.toInt(), 0xFF2436D8.toInt(), h * 0.45f, h)
        blob(Path().apply {
            moveTo(0f, h * 0.74f); cubicTo(w * 0.4f, h * 0.7f, w * 0.6f, h * 0.9f, w, h * 0.82f); lineTo(w, h); lineTo(0f, h); close()
        }, 0xFF1A2AD0.toInt(), 0xFF07083A.toInt(), h * 0.7f, h)
    }

    private fun street(c: Canvas, w: Float, h: Float, r: Random) {
        val horizon = h * 0.7f
        sky(c, w, h, intArrayOf(0xFF2B6E9C.toInt(), 0xFF45AAB0.toInt(), 0xFF7CC9A4.toInt(), 0xFFF08A5B.toInt(), 0xFFF6C27A.toInt()), floatArrayOf(0f, 0.38f, 0.5f, 0.62f, 0.7f))
        glow(c, w * 0.55f, horizon, w * 0.6f, 0x88FFB36B.toInt())
        // dark clouds
        // soft flat clouds: blurred ellipses
        val cloud = aa().apply { color = 0xB0243C58.toInt(); maskFilter = BlurMaskFilter(w / 70, BlurMaskFilter.Blur.NORMAL) }
        repeat(6) {
            val cx = r.nextFloat() * w; val cy = h * (0.1f + r.nextFloat() * 0.32f)
            repeat(5) {
                val ex = cx + (r.nextFloat() - 0.5f) * w * 0.3f; val rw = w * (0.06f + r.nextFloat() * 0.08f)
                c.drawOval(ex - rw, cy - rw * 0.28f, ex + rw, cy + rw * 0.28f, cloud)
            }
        }
        // far skyline
        var x = w * 0.2f
        while (x < w * 0.85f) {
            val bw = w * (0.02f + r.nextFloat() * 0.04f); val bh = h * (0.02f + r.nextFloat() * 0.09f)
            c.drawRect(x, horizon - bh, x + bw, horizon, solid(0xFF6A4F6E.toInt())); x += bw * 0.9f
        }
        // street
        c.drawRect(0f, horizon, w, h, aa().apply { shader = LinearGradient(0f, horizon, 0f, h, 0xFF3A2E36.toInt(), 0xFF100D14.toInt(), Shader.TileMode.CLAMP) })
        val lines = aa().apply { color = 0x33F6C27A; strokeWidth = w / 400 }
        for (i in -6..6) c.drawLine(w * 0.55f, horizon, w * 0.55f + i * w * 0.25f, h, lines)
        // near buildings on both sides, lit windows
        fun block(x0: Float, x1: Float, top: Float) {
            c.drawRect(x0, top, x1, h, solid(0xFF1C1822.toInt()))
            val win = solid(0xFFF5B35A.toInt())
            var y = top + h * 0.02f
            while (y < h * 0.95f) {
                var wx = x0 + w * 0.02f
                while (wx < x1 - w * 0.04f) { if (r.nextFloat() < 0.22f) c.drawRect(wx, y, wx + w * 0.02f, y + h * 0.012f, win); wx += w * 0.04f }
                y += h * 0.03f
            }
        }
        block(0f, w * 0.22f, h * 0.28f); block(w * 0.22f, w * 0.34f, h * 0.48f)
        block(w * 0.82f, w, h * 0.42f); block(w * 0.74f, w * 0.82f, h * 0.56f)
        // poles and sagging wires
        val pole = solid(0xFF120F16.toInt())
        c.drawRect(w * 0.06f, h * 0.05f, w * 0.075f, h, pole); c.drawRect(w * 0.6f, h * 0.48f, w * 0.607f, horizon, pole)
        val wire = aa().apply { color = 0xFF120F16.toInt(); style = Paint.Style.STROKE; strokeWidth = w / 500 }
        for (k in 0..3) {
            val y0 = h * (0.08f + k * 0.025f); val y1 = h * (0.5f + k * 0.01f)
            c.drawPath(Path().apply { moveTo(w * 0.068f, y0); quadTo(w * 0.35f, maxOf(y0, y1) + h * 0.06f, w * 0.603f, y1) }, wire)
            c.drawPath(Path().apply { moveTo(w * 0.603f, y1); quadTo(w * 0.8f, y1 + h * 0.03f, w, y1 - h * (0.05f + abs(k - 1.5f) * 0.02f)) }, wire)
        }
    }
}
