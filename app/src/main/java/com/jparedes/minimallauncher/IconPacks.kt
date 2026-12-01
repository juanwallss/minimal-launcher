package com.jparedes.minimallauncher

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Drawable
import android.util.DisplayMetrics
import org.xmlpull.v1.XmlPullParser

/**
 * Third-party icon packs (the ADW / Nova / Apex format every pack ships): an `appfilter.xml` mapping
 * `ComponentInfo{pkg/activity}` to a drawable name in the pack. Apps the pack doesn't cover keep their own icon.
 */
internal object IconPacks {
    private val ACTIONS = listOf(
        "org.adw.launcher.THEMES", "com.novalauncher.THEME", "com.teslacoilsw.launcher.THEME",
        "com.gau.go.launcherex.theme", "com.anddoes.launcher.THEME", "com.fede.launcher.THEME_ICONPACK",
    )

    /** Installed packs: package → label, by label. */
    fun installed(ctx: Context): List<Pair<String, String>> = ACTIONS
        .flatMap { a -> runCatching { ctx.packageManager.queryIntentActivities(Intent(a), 0) }.getOrDefault(emptyList()) }
        .map { it.activityInfo.packageName to it.loadLabel(ctx.packageManager).toString() }
        .distinctBy { it.first }
        .sortedBy { it.second.lowercase() }

    @Volatile private var loaded = ""                        // pack whose map is in memory
    @Volatile private var byComponent = emptyMap<String, String>() // "pkg/activity" → drawable name
    @Volatile private var byPackage = emptyMap<String, String>()   // "pkg" → first drawable for it (activity renamed since the pack was made)

    /** Reads [pack]'s appfilter (slow for big packs: call off the main thread). "" unloads. */
    fun load(ctx: Context, pack: String) {
        if (pack == loaded) return
        val comp = HashMap<String, String>()
        val pkg = HashMap<String, String>()
        if (pack.isNotEmpty()) runCatching {
            val res = ctx.packageManager.getResourcesForApplication(pack)
            val id = res.getIdentifier("appfilter", "xml", pack)
            val parser: XmlPullParser = if (id != 0) res.getXml(id) else
                org.xmlpull.v1.XmlPullParserFactory.newInstance().newPullParser().apply { setInput(res.assets.open("appfilter.xml"), "utf-8") }
            while (parser.next() != XmlPullParser.END_DOCUMENT) {
                if (parser.eventType != XmlPullParser.START_TAG || parser.name != "item") continue
                val c = parser.getAttributeValue(null, "component") ?: continue
                val d = parser.getAttributeValue(null, "drawable") ?: continue
                val cn = c.substringAfter("ComponentInfo{", "").substringBefore("}")
                if (!cn.contains('/')) continue
                val (p, a) = cn.split("/", limit = 2)
                val full = if (a.startsWith(".")) p + a else a
                comp.putIfAbsent("$p/$full", d)
                pkg.putIfAbsent(p, d)
            }
        }
        byComponent = comp; byPackage = pkg; loaded = pack
    }

    /** The pack's icon for [cn], or null (pack not loaded yet, or it doesn't cover the app). */
    fun icon(ctx: Context, pack: String, cn: ComponentName): Drawable? {
        if (pack.isEmpty() || pack != loaded) return null
        val name = byComponent["${cn.packageName}/${cn.className}"] ?: byPackage[cn.packageName] ?: return null
        return runCatching {
            val res = ctx.packageManager.getResourcesForApplication(pack)
            val id = res.getIdentifier(name, "drawable", pack).takeIf { it != 0 } ?: return null
            res.getDrawableForDensity(id, DisplayMetrics.DENSITY_XXXHIGH, null)
        }.getOrNull()
    }
}
