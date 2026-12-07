package com.jparedes.minimallauncher

import android.content.Context
import android.content.SharedPreferences
import android.Manifest
import android.content.pm.PackageManager
import androidx.compose.foundation.layout.Box
import android.app.AppOpsManager
import android.content.Intent
import android.os.Build
import android.os.Process
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.delay
import android.text.format.DateFormat
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.gestures.draggable
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import kotlin.math.roundToInt
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.launch
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** User look & feel settings, observable from Compose and saved in prefs. */
internal object Look {
    const val BG_NONE = "none"
    const val BG_SYSTEM = "system"
    const val BG_PHOTO = "photo"
    const val BG_GRADIENT = "gradient"
    /** System wallpaper and photo get the dim veil; none and gradient are already readable. */
    val veiled get() = background == BG_SYSTEM || background == BG_PHOTO

    var background by mutableStateOf(BG_NONE)
    const val DIM_MIN = 0                  // 0 = no veil at all (text keeps a soft halo)
    const val DIM_MAX = 98
    var dim by mutableIntStateOf(85)       // % of the theme color laid over the background
    var gray by mutableStateOf(true)       // photo in black & white
    var gradFrom by mutableIntStateOf(260) // gradient background: hue at the top-left…
    var gradTo by mutableIntStateOf(20)    // …and at the bottom-right
    val GRADIENTS = linkedMapOf("dusk" to (260 to 20), "ocean" to (215 to 175), "forest" to (150 to 90), "ember" to (0 to 40), "aurora" to (170 to 290))
    var clockSize by mutableIntStateOf(1)  // 0 small · 1 medium · 2 large
    var clockStyle by mutableIntStateOf(0) // ClockStyle ordinal
    const val CLOCK_TOP_MAX = 320
    var clockTop by mutableIntStateOf(0)   // extra space above the clock, dp (portrait / tall screens)
    var textSize by mutableIntStateOf(1)
    var clock24 by mutableStateOf(true)
    var showRecents by mutableStateOf(true)
    var showMessages by mutableStateOf(true)
    var showPreviews by mutableStateOf(true) // each app's newest notification under its row
    var showWidgets by mutableStateOf(false)
    var hideStatusBar by mutableStateOf(true)
    var barBottom by mutableStateOf(false) // letter bar: right edge (false) or above the favorites (true)
    var barLeft by mutableStateOf(false)   // side bar on the left edge (left-handed)
    var font by mutableIntStateOf(0)       // index in FONTS
    var onboarded by mutableStateOf(true)  // first-run introduction seen (false only on a fresh install)
    var barCell by mutableIntStateOf(18)   // letter bar: height of each letter's cell, dp (12–30)
    var barTextSp by mutableIntStateOf(12) // letter bar: letter size, sp (8–22)
    var barLower by mutableStateOf(false)  // letter bar in lowercase (abc) instead of ABC
    var barHaptics by mutableIntStateOf(2) // letter bar vibration: 0 off · 1 soft · 2 normal · 3 strong
    const val ICON_GRAY = 0; const val ICON_COLOR = 1; const val ICON_THEMED = 2; const val ICON_NONE = 3
    var iconStyle by mutableIntStateOf(ICON_GRAY) // app icons: gray · color (a bit bigger) · themed glyph · none
    const val SHAPE_SYSTEM = 0; const val SHAPE_CIRCLE = 1; const val SHAPE_ROUNDED = 2
    var iconShape by mutableIntStateOf(SHAPE_SYSTEM)
    var veilFade by mutableStateOf(false)   // veil lighter at the top, darkest under the list
    var veilSide by mutableStateOf(false)   // veil strongest on the left (behind the text), light on the right
    const val BLUR_MAX = 40
    var blur by mutableIntStateOf(0)        // dp of blur on the photo / system wallpaper (Android 12+)
    var gradDim by mutableIntStateOf(0)     // gradient background darkened by this % (0–90)
    var textColor by mutableIntStateOf(0)   // home text color, ARGB; 0 = follows dark / light mode
    val TEXT_COLORS = linkedMapOf("white" to 0xFFF7F6F2.toInt(), "cream" to 0xFFF1E4C8.toInt(), "sand" to 0xFFD8C6A3.toInt(), "mint" to 0xFFBFE3CF.toInt(),
        "sky" to 0xFFBCD6F0.toInt(), "pink" to 0xFFF2C6D0.toInt(), "lilac" to 0xFFD5CBF2.toInt(), "ink" to 0xFF161514.toInt())
    var iconPack by mutableStateOf("")      // icon pack package; "" = the apps' own icons
    var scene by mutableStateOf("")         // painted wallpaper in background.jpg (Scenes.kt); "" = your own photo
    var webSuggest by mutableStateOf(true)  // search: suggestions from Google while typing
    var musicOnHeadphones by mutableStateOf(true) // music apps on the home view while headphones are connected

    // what goes under the time
    const val INFO_DATE = "date"; const val INFO_WEATHER = "weather"; const val INFO_RINGER = "ringer"
    const val INFO_BATTERY = "battery"; const val INFO_ALARM = "alarm"; const val INFO_EVENT = "event"; const val INFO_NOTIF = "notif"; const val INFO_NET = "net"
    val INFO_ALL = listOf(INFO_DATE, INFO_WEATHER, INFO_RINGER, INFO_NET, INFO_BATTERY, INFO_ALARM, INFO_EVENT, INFO_NOTIF)
    private val INFO_DEFAULT = INFO_ALL - INFO_ALARM
    var info by mutableStateOf(INFO_DEFAULT.toSet())

    // theme = one accent color (+ a faint tint of the background): none, from the wallpaper, or a preset
    const val THEME_NONE = "none"
    const val THEME_WALL = "wall"
    val THEMES = linkedMapOf("amber" to 0xFFE0A15A.toInt(), "sage" to 0xFF9DB89A.toInt(), "sea" to 0xFF7FA7C9.toInt(), "rose" to 0xFFD99AA5.toInt(), "lilac" to 0xFFAFA0D9.toInt())
    var theme by mutableStateOf(THEME_NONE)
    var photoAccent by mutableStateOf<Int?>(null) // main color of the launcher's photo background, set when it loads

    /** gesture → action: none · lock · notifications · search · camera · torch · app:<pkg>/<activity> */
    val GESTURE_DEFAULTS = linkedMapOf("double" to "lock", "up" to "search", "down" to "notifications", "left" to "none", "right" to "none")
    val gestures = mutableStateMapOf<String, String>()

    val clockSp get() = listOf(64f, 88f, 112f)[clockSize]
    val textSp get() = listOf(20f, 24f, 28f)[textSize]
    fun timePattern() = if (clock24) "HH:mm" else "h:mm a"

    private var prefs: SharedPreferences? = null

    // ---- Themes: named snapshots of the look (background + its own photo copy, color, icons, font, clock), one tap to switch.
    // Favorites, gestures, widgets and hidden apps aren't part of a theme.
    class SavedTheme(val id: String, val name: String, val values: String) { val builtIn get() = id.startsWith("builtin:") }

    private fun values(
        bg: String, dim: Int, gray: Boolean, fade: Boolean, gradFrom: Int, gradTo: Int, theme: String,
        iconStyle: Int, iconShape: Int, font: Int, clockStyle: Int, clockSize: Int, textSize: Int, clockTop: Int,
        blur: Int = 0, textColor: Int = 0, iconPack: String = "", scene: String = "",
    ) = org.json.JSONObject().put("scene", scene).put("blur", blur).put("textColor", textColor).put("iconPack", iconPack).put("bg", bg).put("bgDim", dim).put("bgGray", gray).put("veilFade", fade).put("gradFrom", gradFrom).put("gradTo", gradTo)
        .put("theme", theme).put("iconStyle", iconStyle).put("iconShape", iconShape).put("font", font)
        .put("clockStyle", clockStyle).put("clockSize", clockSize).put("textSize", textSize).put("clockTop", clockTop).toString()

    /** The current look in the same form a theme stores it (so "is this theme on?" is a string compare). */
    fun snapshot() = values(background, dim, gray, veilFade, gradFrom, gradTo, theme, iconStyle, iconShape, font, clockStyle, clockSize, textSize, clockTop, blur, textColor, iconPack, scene)

    /** Shipped with the app (no photo, so they work anywhere). Names come from [BUILTIN_NAMES]. */
    val BUILTIN_THEMES = listOf(
        // deep blue→violet gradient, lilac, themed icons, outfit
        SavedTheme("builtin:night", "", values(BG_GRADIENT, 85, true, false, 225, 275, "lilac", ICON_THEMED, SHAPE_SYSTEM, 4, 0, 1, 1, 0)),
        // plain paper: no background, gray icons, fraunces, day clock
        SavedTheme("builtin:paper", "", values(BG_NONE, 85, true, false, 260, 20, THEME_NONE, ICON_GRAY, SHAPE_SYSTEM, 1, 2, 1, 1, 40)),
        // sea gradient, sea accent, themed icons, manrope, split clock
        SavedTheme("builtin:tide", "", values(BG_GRADIENT, 85, true, false, 215, 175, "sea", ICON_THEMED, SHAPE_SYSTEM, 6, 3, 1, 1, 0)),
        // ember gradient, amber, color icons in circles, montserrat, stacked clock, cream text
        SavedTheme("builtin:ember", "", values(BG_GRADIENT, 85, true, false, 0, 40, "amber", ICON_COLOR, SHAPE_CIRCLE, 7, 5, 1, 1, 20, textColor = 0xFFF1E4C8.toInt())),
        // forest gradient, sage, gray rounded icons, jetbrains mono, day progress
        SavedTheme("builtin:moss", "", values(BG_GRADIENT, 85, true, false, 150, 90, "sage", ICON_GRAY, SHAPE_ROUNDED, 2, 6, 1, 0, 0)),
        // painted wallpapers (Scenes.kt): photo background generated on apply
        // violet dusk over mountains, amber, outline glyphs, urbanist, split clock
        SavedTheme("builtin:dusk", "", values(BG_PHOTO, 10, false, false, 260, 20, "amber", ICON_THEMED, SHAPE_SYSTEM, 5, 3, 1, 1, 240, scene = "dusk")),
        // night sky with a trail, gray rounded icons, space grotesk, thin clock
        SavedTheme("builtin:stars", "", values(BG_PHOTO, 0, true, false, 260, 20, THEME_NONE, ICON_GRAY, SHAPE_ROUNDED, 3, 0, 2, 1, 200, scene = "night", textColor = 0xFFF7F6F2.toInt())),
        // gray dunes, no icons, montserrat, thin clock
        SavedTheme("builtin:dunes", "", values(BG_PHOTO, 15, true, false, 260, 20, THEME_NONE, ICON_NONE, SHAPE_SYSTEM, 7, 0, 1, 1, 200, scene = "dunes", textColor = 0xFFF7F6F2.toInt())),
        // fluid blue waves, lilac glyphs in circles, comfortaa, stacked clock
        SavedTheme("builtin:waves", "", values(BG_PHOTO, 0, false, false, 260, 20, "lilac", ICON_THEMED, SHAPE_CIRCLE, 9, 5, 1, 1, 200, scene = "waves")),
        // sunset street, rose glyphs in rounded tiles, outfit, bold clock
        SavedTheme("builtin:street", "", values(BG_PHOTO, 10, false, false, 260, 20, "rose", ICON_THEMED, SHAPE_ROUNDED, 4, 1, 1, 1, 200, scene = "street")),
    )
    var themes by mutableStateOf(emptyList<SavedTheme>()) // the owner's, in the order they were made
    private var files: java.io.File? = null
    private fun photoOf(id: String) = java.io.File(files, "themes/$id.jpg")
    private fun background() = java.io.File(files, "background.jpg")

    /** Saves the current look as [name]; with an existing [id] it updates that theme in place. */
    fun saveTheme(name: String, id: String = "t${System.currentTimeMillis()}") {
        if (background == BG_PHOTO) runCatching { background().copyTo(photoOf(id).also { it.parentFile?.mkdirs() }, overwrite = true) }
        else photoOf(id).delete()
        val t = SavedTheme(id, name, snapshot())
        themes = if (themes.any { it.id == id }) themes.map { if (it.id == id) t else it } else themes + t
        storeThemes()
    }

    /** Applies a theme; true when it brought its own photo (the caller reloads the background). */
    fun applyTheme(t: SavedTheme): Boolean {
        val o = org.json.JSONObject(t.values)
        val photo = photoOf(t.id)
        val sceneName = o.optString("scene", "")
        // ponytail: painting runs on the tap (~0.1–0.3 s once); move off the main thread if it ever feels slow
        val withPhoto = o.optString("bg") == BG_PHOTO && if (sceneName.isNotEmpty()) runCatching {
            val dm = android.content.res.Resources.getSystem().displayMetrics
            val bmp = Scenes.paint(sceneName, dm.widthPixels, dm.heightPixels)
            background().outputStream().use { bmp.compress(android.graphics.Bitmap.CompressFormat.JPEG, 92, it) }
        }.isSuccess else photo.exists() && runCatching { photo.copyTo(background(), overwrite = true) }.isSuccess
        if (withPhoto) scene = sceneName
        if (o.optString("bg") == BG_PHOTO && !withPhoto) o.put("bg", background) // its photo is gone: keep today's background
        background = o.optString("bg", background); dim = o.optInt("bgDim", dim).coerceIn(DIM_MIN, DIM_MAX); gray = o.optBoolean("bgGray", gray)
        veilFade = o.optBoolean("veilFade", veilFade); gradFrom = o.optInt("gradFrom", gradFrom); gradTo = o.optInt("gradTo", gradTo)
        theme = o.optString("theme", theme); iconStyle = o.optInt("iconStyle", iconStyle); iconShape = o.optInt("iconShape", iconShape)
        font = o.optInt("font", font); clockStyle = o.optInt("clockStyle", clockStyle); clockSize = o.optInt("clockSize", clockSize)
        textSize = o.optInt("textSize", textSize); clockTop = o.optInt("clockTop", clockTop).coerceIn(0, CLOCK_TOP_MAX)
        blur = o.optInt("blur", blur); textColor = o.optInt("textColor", textColor); iconPack = o.optString("iconPack", iconPack)
        if (iconPack.isNotEmpty() && iconStyle != ICON_NONE) iconStyle = ICON_COLOR // a pack is colored art: gray / themed would undo it
        save()
        return withPhoto
    }

    fun renameTheme(id: String, name: String) { themes = themes.map { if (it.id == id) SavedTheme(id, name, it.values) else it }; storeThemes() }
    fun deleteTheme(id: String) { photoOf(id).delete(); themes = themes.filter { it.id != id }; storeThemes() }

    private fun storeThemes() {
        val a = org.json.JSONArray(themes.map { org.json.JSONObject().put("id", it.id).put("name", it.name).put("values", it.values) })
        prefs?.edit()?.putString("themes", a.toString())?.apply()
    }

    fun load(ctx: Context) {
        val p = ctx.getSharedPreferences("launcher", Context.MODE_PRIVATE).also { prefs = it }
        files = ctx.filesDir
        themes = runCatching {
            val a = org.json.JSONArray(p.getString("themes", "[]"))
            (0 until a.length()).map { a.getJSONObject(it).run { SavedTheme(getString("id"), getString("name"), getString("values")) } }
        }.getOrDefault(emptyList())
        background = p.getString("bg", BG_NONE)!!
        dim = p.getInt("bgDim", 85).coerceIn(DIM_MIN, DIM_MAX)
        gray = p.getBoolean("bgGray", true)
        gradFrom = p.getInt("gradFrom", 260)
        gradTo = p.getInt("gradTo", 20)
        clockSize = p.getInt("clockSize", 1)
        clockStyle = p.getInt("clockStyle", 0)
        clockTop = p.getInt("clockTop", 0).coerceIn(0, CLOCK_TOP_MAX)
        textSize = p.getInt("textSize", 1)
        clock24 = p.getBoolean("clock24", DateFormat.is24HourFormat(ctx)) // default follows the phone
        barBottom = p.getBoolean("barBottom", false)
        barLeft = p.getBoolean("barLeft", false)
        barHaptics = p.getInt("barHaptics", 2)
        barCell = p.getInt("barCell", 18); barTextSp = p.getInt("barTextSp", 12); barLower = p.getBoolean("barLower", false)
        iconStyle = p.getInt("iconStyle", if (p.getBoolean("colorIcons", false)) ICON_COLOR else ICON_GRAY) // old on/off migrated
        iconShape = p.getInt("iconShape", SHAPE_SYSTEM)
        veilFade = p.getBoolean("veilFade", false)
        veilSide = p.getBoolean("veilSide", false)
        blur = p.getInt("blur", 0).coerceIn(0, BLUR_MAX)
        gradDim = p.getInt("gradDim", 0).coerceIn(0, 90)
        textColor = p.getInt("textColor", 0)
        iconPack = p.getString("iconPack", "")!!
        scene = p.getString("scene", "")!!
        webSuggest = p.getBoolean("webSuggest", true)
        musicOnHeadphones = p.getBoolean("musicOnHeadphones", true)
        font = p.getInt("font", 0)
        onboarded = p.getBoolean("onboarded", false)
        // saved as what's turned OFF, so items added later show up by default
        fun list(k: String) = p.getString(k, "")!!.split(",").filter { it.isNotEmpty() }.toSet()
        info = when {
            p.contains("infoOff") -> INFO_ALL.toSet() - list("infoOff")
            p.contains("info") -> list("info") + INFO_NET // older format (what's on), from before the network icon
            else -> INFO_DEFAULT.toSet()
        }
        theme = p.getString("theme", THEME_NONE)!!
        showRecents = p.getBoolean("showRecents", true)
        showMessages = p.getBoolean("showMessages", true)
        showPreviews = p.getBoolean("showPreviews", true)
        showWidgets = p.getBoolean("showWidgets", false)
        hideStatusBar = p.getBoolean("hideStatusBar", true)
        GESTURE_DEFAULTS.forEach { (g, default) -> gestures[g] = p.getString("g_$g", default)!! }
    }

    /** Back to defaults: appearance, home, gestures. Keeps favorites, hidden apps and widgets. */
    fun reset(ctx: Context) {
        val e = prefs?.edit() ?: return
        (listOf("bg", "bgDim", "bgGray", "gradFrom", "gradTo", "clockSize", "clockStyle", "clockTop", "textSize", "clock24", "barBottom", "barLeft", "barHaptics", "barCell", "barTextSp", "barLower", "font", "colorIcons", "iconStyle", "iconShape", "veilFade", "veilSide", "blur", "gradDim", "textColor", "iconPack", "webSuggest", "musicOnHeadphones",
            "info", "infoOff", "theme", "showRecents", "showMessages", "showPreviews", "showWidgets", "hideStatusBar") + GESTURE_DEFAULTS.keys.map { "g_$it" })
            .forEach { e.remove(it) }
        e.commit()
        load(ctx)
    }

    fun save() {
        val e = prefs?.edit() ?: return
        e.putString("bg", background).putInt("bgDim", dim).putBoolean("bgGray", gray).putInt("gradFrom", gradFrom).putInt("gradTo", gradTo)
            .putInt("clockSize", clockSize).putInt("clockStyle", clockStyle).putInt("clockTop", clockTop).putInt("textSize", textSize).putBoolean("clock24", clock24).putBoolean("barBottom", barBottom).putBoolean("barLeft", barLeft).putInt("barHaptics", barHaptics).putInt("barCell", barCell).putInt("barTextSp", barTextSp).putBoolean("barLower", barLower).putInt("iconStyle", iconStyle).putInt("iconShape", iconShape).putBoolean("veilFade", veilFade).putBoolean("veilSide", veilSide).putInt("font", font).putBoolean("onboarded", onboarded).putString("infoOff", (INFO_ALL - info).joinToString(",")).putString("theme", theme).putBoolean("showRecents", showRecents).putBoolean("showMessages", showMessages).putBoolean("showPreviews", showPreviews).putBoolean("showWidgets", showWidgets).putBoolean("hideStatusBar", hideStatusBar)
            .putInt("blur", blur).putInt("gradDim", gradDim).putInt("textColor", textColor).putString("iconPack", iconPack).putString("scene", scene).putBoolean("webSuggest", webSuggest).putBoolean("musicOnHeadphones", musicOnHeadphones)
        gestures.forEach { (g, action) -> e.putString("g_$g", action) }
        e.apply()
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Section(title: String, content: @Composable FlowRowScope.() -> Unit) {
    Column(Modifier.padding(top = 28.dp)) {
        SectionLabel(title)
        FlowRow(
            Modifier.padding(top = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) { content() }
    }
}

private val CardShape = RoundedCornerShape(20.dp)

/** Rounded, faintly filled group; hairlines between its rows. */
@Composable
private fun Card(modifier: Modifier = Modifier, rows: List<@Composable () -> Unit>) {
    val divider = Dim.copy(alpha = 0.25f)
    Column(modifier.fillMaxWidth().clip(CardShape).background(Fg.copy(alpha = 0.045f))) {
        rows.forEachIndexed { i, row ->
            if (i > 0) Box(Modifier.padding(horizontal = 20.dp).fillMaxWidth().height(0.5.dp).background(divider))
            row()
        }
    }
}

/** On/off row with a thin drawn switch. */
@Composable
private fun Toggle(label: String, on: Boolean, onChange: (Boolean) -> Unit) {
    val accent = Accent
    val bg = Bg
    val dim = Dim
    val t by androidx.compose.animation.core.animateFloatAsState(if (on) 1f else 0f, tween(180), label = "toggle")
    Row(
        Modifier.fillMaxWidth().clickable(interactionSource = null, indication = null) { onChange(!on) }.padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicText(label, Modifier.weight(1f), style = RowText.copy(fontSize = 18.sp))
        Canvas(Modifier.size(44.dp, 26.dp)) {
            val r = size.height / 2
            if (t > 0f) drawRoundRect(accent.copy(alpha = t), cornerRadius = androidx.compose.ui.geometry.CornerRadius(r))
            drawRoundRect(dim.copy(alpha = 0.6f * (1 - t)), cornerRadius = androidx.compose.ui.geometry.CornerRadius(r), style = androidx.compose.ui.graphics.drawscope.Stroke(1.dp.toPx()))
            val knob = r - 4.dp.toPx()
            drawCircle(if (t > 0.5f) bg else dim, knob, Offset(r + (size.width - 2 * r) * t, r))
        }
    }
}

/** Row that opens something: label, current value, chevron. */
@Composable
private fun LinkRow(label: String, value: String, onClick: () -> Unit) = Row(
    Modifier.fillMaxWidth().clickable(interactionSource = null, indication = null, onClick = onClick).padding(horizontal = 20.dp, vertical = 16.dp),
    verticalAlignment = Alignment.CenterVertically,
) {
    BasicText(label, Modifier.weight(1f), style = RowText.copy(fontSize = 18.sp))
    BasicText(value, style = SmallText.copy(fontSize = 14.sp))
    BasicText("›", Modifier.padding(start = 10.dp), style = RowText.copy(fontSize = 22.sp, color = Dim))
}

@Composable
private fun SectionLabel(title: String) = BasicText(title.uppercase(), Modifier.padding(start = 4.dp), style = SmallText.copy(fontSize = 11.sp, letterSpacing = 1.8.sp))

/** Pill option: outlined; the chosen one is filled with the accent tint. */
@Composable
private fun Choice(label: String, selected: Boolean, family: FontFamily? = null, leading: (@Composable () -> Unit)? = null, onLongClick: (() -> Unit)? = null, onClick: () -> Unit) {
    val shape = CircleShape
    Row(
        Modifier.clip(shape)
            .then(if (selected) Modifier.background(Accent.copy(alpha = 0.12f)) else Modifier.border(0.5.dp, Dim.copy(alpha = 0.4f), shape))
            .combinedClickable(interactionSource = null, indication = null, onLongClick = onLongClick, onClick = onClick).padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leading?.let { Box(Modifier.padding(end = 8.dp)) { it() } }
        BasicText(label, style = RowText.copy(fontSize = 16.sp, color = if (selected) Fg else Dim).let { if (family != null) it.copy(fontFamily = family) else it })
    }
}

/** A theme option: small color dot + name. The wallpaper one shows the color it picked once chosen. */
@Composable
private fun ThemeChoice(label: String, key: String, swatch: Color?, set: (() -> Unit) -> Unit) {
    val on = Look.theme == key
    val dot = swatch ?: if (on) Accent else null
    Choice(label, on, leading = dot?.let { { Box(Modifier.size(9.dp).background(it, CircleShape)) } }) { set { Look.theme = key } }
}

/** A slider is being dragged: the settings sheet turns see-through so the change shows on the home behind it. */
private var sliding by mutableStateOf(false)

private enum class SettingsPage { APPEARANCE, HOME, GESTURES, PERMISSIONS }

/**
 * Settings, opened by long-pressing the time: a sheet that slides up over the home screen, which stays visible
 * (and live) above it, so every change shows on the real clock and list as it's made. A list of categories with a
 * one-line summary each, and one page per category. Closes with "done", a tap above it, back, or a pull down.
 * The wallpaper browser and the gesture app picker take the whole screen.
 */
@OptIn(androidx.compose.animation.ExperimentalAnimationApi::class)
@Composable
fun SettingsScreen(
    open: Boolean,
    onPickPhoto: () -> Unit,
    onBackgroundChanged: () -> Unit,
    onThemeApplied: (photo: Boolean) -> Unit, // reload the background (and its photo, when the theme brought one)
    apps: List<App>,
    resumeTick: Int,          // bumps when the launcher resumes, so permission states re-read after visiting Settings
    onClose: () -> Unit,
) = androidx.compose.animation.AnimatedVisibility(open, enter = androidx.compose.animation.EnterTransition.None, exit = androidx.compose.animation.ExitTransition.None) {
    fun set(change: () -> Unit) { change(); Look.save() }
    val ctx = LocalContext.current
    var page by remember { mutableStateOf<SettingsPage?>(null) }
    var pickingAppFor by remember { mutableStateOf<String?>(null) }
    var browsing by remember { mutableStateOf(false) } // wallpaper browser open
    BackHandler(enabled = page != null || pickingAppFor != null) {
        if (pickingAppFor != null) pickingAppFor = null else page = null
    }

    // sheet height: about 60 % of the screen, leaving the clock and favorites in view; all of it on short screens
    // (landscape) and while browsing wallpapers or picking an app
    val screenH = androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp
    val full = browsing || pickingAppFor != null
    val height by androidx.compose.animation.core.animateFloatAsState(if (full) 1f else if (screenH < 520) 0.9f else 0.62f, tween(300), label = "sheetHeight")
    // pulled down (px): by the grip, or by the page itself once it's scrolled to the top; far or fast enough closes it
    var pulled by remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val closeAt = with(androidx.compose.ui.platform.LocalDensity.current) { 110.dp.toPx() }
    fun settle(velocity: Float) {
        if (pulled > closeAt || velocity > 1800f) onClose()
        else scope.launch { androidx.compose.animation.core.animate(pulled, 0f, animationSpec = tween(200)) { v, _ -> pulled = v } }
    }
    val pull = remember {
        object : androidx.compose.ui.input.nestedscroll.NestedScrollConnection {
            override fun onPreScroll(available: androidx.compose.ui.geometry.Offset, source: androidx.compose.ui.input.nestedscroll.NestedScrollSource) =
                if (available.y < 0 && pulled > 0f) { val used = maxOf(available.y, -pulled); pulled += used; androidx.compose.ui.geometry.Offset(0f, used) }
                else androidx.compose.ui.geometry.Offset.Zero
            override fun onPostScroll(consumed: androidx.compose.ui.geometry.Offset, available: androidx.compose.ui.geometry.Offset, source: androidx.compose.ui.input.nestedscroll.NestedScrollSource) =
                if (available.y > 0 && source == androidx.compose.ui.input.nestedscroll.NestedScrollSource.UserInput) { pulled += available.y; androidx.compose.ui.geometry.Offset(0f, available.y) }
                else androidx.compose.ui.geometry.Offset.Zero
            override suspend fun onPreFling(available: androidx.compose.ui.unit.Velocity): androidx.compose.ui.unit.Velocity {
                if (pulled <= 0f) return androidx.compose.ui.unit.Velocity.Zero
                settle(available.y); return available
            }
        }
    }

    val sheetAlpha by androidx.compose.animation.core.animateFloatAsState(if (sliding) 0.3f else 1f, tween(180), label = "sheetAlpha")
    Box(Modifier.fillMaxSize()) {
    // light scrim: the home stays readable behind the sheet; a tap on it closes settings
    Box(
        Modifier.fillMaxSize().animateEnterExit(enter = fadeIn(tween(260)), exit = fadeOut(tween(200)))
            .graphicsLayer { alpha = sheetAlpha }.background(Color.Black.copy(alpha = 0.18f)).clickable(interactionSource = null, indication = null, onClick = onClose)
    )
    // the settings page keeps the default text colors (a light custom color would vanish on its light background)
    androidx.compose.runtime.CompositionLocalProvider(LocalPlainText provides true) {
    Column(
        Modifier.align(Alignment.BottomCenter).animateEnterExit(
            enter = androidx.compose.animation.slideInVertically(tween(320, easing = androidx.compose.animation.core.FastOutSlowInEasing)) { it },
            exit = androidx.compose.animation.slideOutVertically(tween(220)) { it },
        ).widthIn(max = 680.dp).fillMaxWidth().fillMaxHeight(height)
            .offset { androidx.compose.ui.unit.IntOffset(0, pulled.roundToInt()) }
            .graphicsLayer { alpha = sheetAlpha }
            .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)).background(Bg)
            .pointerInput(Unit) { detectTapGestures { } } // taps on empty parts of the sheet don't reach the scrim
            .nestedScroll(pull)
    ) {
    // grip: drag it down to close
    if (!full) Box(
        Modifier.fillMaxWidth().draggable(
            androidx.compose.foundation.gestures.rememberDraggableState { d -> pulled = (pulled + d).coerceAtLeast(0f) },
            androidx.compose.foundation.gestures.Orientation.Vertical,
            onDragStopped = { v -> settle(v) },
        ).padding(top = 12.dp, bottom = 4.dp),
        contentAlignment = Alignment.Center,
    ) { Box(Modifier.size(width = 36.dp, height = 4.dp).clip(CircleShape).background(Dim.copy(alpha = 0.45f))) }
    Box(Modifier.fillMaxWidth().weight(1f)) {
        if (browsing) { WallpaperBrowser(onClose = { browsing = false }, onUsed = { browsing = false; onThemeApplied(true) }); return@Box }
        pickingAppFor?.let { g ->
            AppPicker(apps, onPick = { app -> set { Look.gestures[g] = "app:${app.id}" }; pickingAppFor = null }, onCancel = { pickingAppFor = null })
            return@Box
        }
        AnimatedContent(
            page,
            transitionSpec = {
                val forward = targetState != null
                (slideInHorizontally(tween(260)) { if (forward) it / 5 else -it / 5 } + fadeIn(tween(260))) togetherWith
                    (slideOutHorizontally(tween(200)) { if (forward) -it / 8 else it / 8 } + fadeOut(tween(160)))
            },
            label = "settingsPage",
        ) { p ->
            Column(
                Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
                    .verticalScroll(rememberScrollState()).padding(start = 36.dp, end = 28.dp, top = 12.dp, bottom = 48.dp).widthIn(max = 620.dp)
            ) {
                if (p == null) {
                    Row(Modifier.fillMaxWidth().padding(bottom = 24.dp), verticalAlignment = Alignment.CenterVertically) {
                        BasicText(stringResource(R.string.s_title), Modifier.weight(1f), style = RowText.copy(fontSize = 34.sp, fontWeight = FontWeight.Thin))
                        BasicText(
                            stringResource(R.string.s_done),
                            Modifier.clip(CircleShape).background(Fg.copy(alpha = 0.07f))
                                .clickable(interactionSource = null, indication = null, onClick = onClose).padding(horizontal = 18.dp, vertical = 9.dp),
                            style = RowText.copy(fontSize = 16.sp),
                        )
                    }
                    Categories(apps, resumeTick) { page = it }
                    // two taps: the first one asks, the second resets
                    var confirm by remember { mutableStateOf(false) }
                    LaunchedEffect(confirm) { if (confirm) { delay(3000); confirm = false } }
                    BasicText(
                        stringResource(if (confirm) R.string.s_reset_confirm else R.string.s_reset),
                        Modifier.padding(top = 32.dp, start = 4.dp).clickable(interactionSource = null, indication = null) {
                            if (confirm) { Look.reset(ctx); onBackgroundChanged(); confirm = false } else confirm = true
                        }.padding(vertical = 6.dp),
                        style = SmallText.copy(color = if (confirm) Fg else Dim),
                    )
                } else {
                    // ‹ settings  /  page title
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BasicText(
                            "‹",
                            Modifier.clip(CircleShape).clickable(interactionSource = null, indication = null) { page = null }
                                .padding(end = 14.dp, top = 2.dp, bottom = 6.dp),
                            style = RowText.copy(fontSize = 34.sp, fontWeight = FontWeight.Thin),
                        )
                        BasicText(stringResource(p.title), style = RowText.copy(fontSize = 34.sp, fontWeight = FontWeight.Thin))
                    }
                    when (p) {
                        SettingsPage.APPEARANCE -> AppearancePage(::set, onPickPhoto, onBackgroundChanged, onThemeApplied) { browsing = true }
                        SettingsPage.HOME -> HomePage(::set)
                        SettingsPage.GESTURES -> GesturesPage(::set, apps) { pickingAppFor = it }
                        SettingsPage.PERMISSIONS -> PermissionsPage(resumeTick)
                    }
                }
            }
        }
    }
    } // sheet
    }
    }
}

private val SettingsPage.title get() = when (this) {
    SettingsPage.APPEARANCE -> R.string.cat_appearance
    SettingsPage.HOME -> R.string.cat_home
    SettingsPage.GESTURES -> R.string.g_title
    SettingsPage.PERMISSIONS -> R.string.cat_permissions
}

private val GESTURE_ACTIONS = listOf(
    "none" to R.string.g_none, "lock" to R.string.g_lock, "notifications" to R.string.g_notifications,
    "search" to R.string.g_search, "camera" to R.string.g_camera, "torch" to R.string.g_torch,
)
private val GESTURE_NAMES = mapOf(
    "double" to R.string.g_double, "up" to R.string.g_up, "down" to R.string.g_down,
    "left" to R.string.g_left, "right" to R.string.g_right,
)

@Composable
private fun actionLabel(action: String, apps: List<App>): String =
    if (action.startsWith("app:")) apps.find { it.id == action.removePrefix("app:") }?.label?.lowercase() ?: stringResource(R.string.g_app)
    else stringResource(GESTURE_ACTIONS.firstOrNull { it.first == action }?.second ?: R.string.g_none)

/** Category rows: title, current-values summary, chevron; hairline dividers between. */
@Composable
private fun Categories(apps: List<App>, resumeTick: Int, open: (SettingsPage) -> Unit) {
    val sizes = listOf(R.string.s_small, R.string.s_medium, R.string.s_large).map { stringResource(it) }
    val bg = stringResource(when (Look.background) { Look.BG_PHOTO -> R.string.s_bg_photo_short; Look.BG_SYSTEM -> R.string.s_bg_system; Look.BG_GRADIENT -> R.string.s_bg_gradient; else -> R.string.s_bg_none })
    val perms = permissionStates(resumeTick)
    val rows = listOf(
        SettingsPage.APPEARANCE to listOfNotNull(stringResource(ClockStyle.entries.getOrElse(Look.clockStyle) { ClockStyle.THIN }.label), bg, if (Look.veiled) "${Look.dim} %" else null,
            stringResource(R.string.s_clock) + " " + sizes[Look.clockSize], if (Look.clock24) "24 h" else "12 h").joinToString("  ·  "),
        SettingsPage.HOME to listOf(
            stringResource(R.string.s_bar) + " " + stringResource(if (Look.barBottom) R.string.s_bar_bottom else if (Look.barLeft) R.string.s_bar_left else R.string.s_bar_side),
            stringResource(R.string.s_recents) + " " + stringResource(if (Look.showRecents) R.string.s_on else R.string.s_off),
            stringResource(R.string.s_messages) + " " + stringResource(if (Look.showMessages) R.string.s_on else R.string.s_off),
            stringResource(R.string.s_widgets) + " " + stringResource(if (Look.showWidgets) R.string.s_on else R.string.s_off),
        ).joinToString("  ·  "),
        SettingsPage.GESTURES to listOf("double", "up", "down").map { g -> // map is inline, so composable calls are fine here
            stringResource(GESTURE_NAMES.getValue(g)) + ": " + actionLabel(Look.gestures[g] ?: "none", apps)
        }.joinToString("  ·  "),
        SettingsPage.PERMISSIONS to stringResource(R.string.perm_summary, perms.count { it.on }, perms.size),
    )
    Card(rows = rows.map { (page, summary) ->
        {
            Row(
                Modifier.fillMaxWidth().clickable(interactionSource = null, indication = null) { open(page) }.padding(horizontal = 20.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    BasicText(stringResource(page.title), style = RowText.copy(fontSize = 21.sp))
                    BasicText(summary, Modifier.padding(top = 4.dp), style = SmallText.copy(fontSize = 13.sp), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                BasicText("›", Modifier.padding(start = 12.dp), style = RowText.copy(fontSize = 24.sp, color = Dim))
            }
        }
    })
}

private val BUILTIN_NAMES = mapOf("builtin:night" to R.string.tm_night, "builtin:paper" to R.string.tm_paper, "builtin:tide" to R.string.tm_tide,
    "builtin:ember" to R.string.tm_ember, "builtin:moss" to R.string.tm_moss,
    "builtin:dusk" to R.string.tm_dusk, "builtin:stars" to R.string.tm_stars, "builtin:dunes" to R.string.tm_dunes, "builtin:waves" to R.string.tm_waves, "builtin:street" to R.string.tm_street)

/**
 * The launcher's photo as the phone's own wallpaper (home, lock or both). For home it's baked as the launcher draws it
 * (gray, dim), so the moment Android shows its wallpaper before the launcher (some Home presses) looks the same.
 * ponytail: blur isn't baked; add a stack blur here if that flash still shows with blur on.
 */
private fun setPhoneWallpaper(ctx: android.content.Context, which: Int, dark: Boolean): Boolean = runCatching {
    val src = android.graphics.BitmapFactory.decodeFile(java.io.File(ctx.filesDir, "background.jpg").path) ?: return false
    fun baked(dim: Boolean): android.graphics.Bitmap {
        val out = android.graphics.Bitmap.createBitmap(src.width, src.height, android.graphics.Bitmap.Config.ARGB_8888)
        val c = android.graphics.Canvas(out)
        c.drawBitmap(src, 0f, 0f, android.graphics.Paint().apply {
            if (Look.gray) colorFilter = android.graphics.ColorMatrixColorFilter(android.graphics.ColorMatrix().apply { setSaturation(0f) })
        })
        if (dim && Look.dim > 0 && !Look.veilSide) c.drawColor(android.graphics.Color.argb(Look.dim * 255 / 100, if (dark) 10 else 244, if (dark) 10 else 242, if (dark) 10 else 238))
        return out
    }
    val wm = android.app.WallpaperManager.getInstance(ctx)
    val home = android.app.WallpaperManager.FLAG_SYSTEM; val lock = android.app.WallpaperManager.FLAG_LOCK
    if (which and home != 0) wm.setBitmap(baked(true), null, true, home)
    if (which and lock != 0) wm.setBitmap(baked(false), null, true, lock)
}.isSuccess

@Composable
private fun PhoneWallpaperSection() {
    val ctx = LocalContext.current
    val dark = androidx.compose.foundation.isSystemInDarkTheme()
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    var msg by remember { mutableStateOf<Int?>(null) }
    fun apply(which: Int) {
        msg = R.string.pw_working
        scope.launch {
            val ok = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { setPhoneWallpaper(ctx, which, dark) }
            msg = if (ok) R.string.pw_done else R.string.pw_failed
        }
    }
    val home = android.app.WallpaperManager.FLAG_SYSTEM; val lock = android.app.WallpaperManager.FLAG_LOCK
    Section(stringResource(R.string.s_phone_wallpaper)) {
        Choice(stringResource(R.string.pw_home), false) { apply(home) }
        Choice(stringResource(R.string.pw_lock), false) { apply(lock) }
        Choice(stringResource(R.string.pw_both), false) { apply(home or lock) }
    }
    msg?.let { BasicText(stringResource(it), Modifier.padding(top = 10.dp, start = 4.dp), style = SmallText) }
}

@Composable
private fun AppearancePage(set: (() -> Unit) -> Unit, onPickPhoto: () -> Unit, onBackgroundChanged: () -> Unit, onThemeApplied: (Boolean) -> Unit, onBrowse: () -> Unit) {
    val sizes = listOf(R.string.s_small, R.string.s_medium, R.string.s_large).map { stringResource(it) }
    // no preview card: the real home shows above the sheet
    ThemesSection(onThemeApplied)
    Section(stringResource(R.string.s_background)) {
        Choice(stringResource(R.string.s_bg_none), Look.background == Look.BG_NONE) { set { Look.background = Look.BG_NONE }; onBackgroundChanged() }
        Choice(stringResource(R.string.s_bg_system), Look.background == Look.BG_SYSTEM) { set { Look.background = Look.BG_SYSTEM }; onBackgroundChanged() }
        // tapping "photo…" always opens the picker, so it doubles as "change photo"
        Choice(stringResource(R.string.s_bg_photo), Look.background == Look.BG_PHOTO, onClick = onPickPhoto)
        // wallpapers from the internet (Wallhaven), chosen in a grid
        Choice(stringResource(R.string.s_bg_browse), false, onClick = onBrowse)
        Choice(stringResource(R.string.s_bg_gradient), Look.background == Look.BG_GRADIENT) { set { Look.background = Look.BG_GRADIENT }; onBackgroundChanged() }
    }
    if (Look.background == Look.BG_GRADIENT) {
        Section(stringResource(R.string.s_gradient)) {
            val names = mapOf("dusk" to R.string.gr_dusk, "ocean" to R.string.gr_ocean, "forest" to R.string.gr_forest, "ember" to R.string.gr_ember, "aurora" to R.string.gr_aurora)
            Look.GRADIENTS.forEach { (key, hues) ->
                Choice(stringResource(names.getValue(key)), Look.gradFrom to Look.gradTo == hues,
                    leading = { Box(Modifier.size(9.dp).background(gradientBrush(hues.first, hues.second), CircleShape)) }) { set { Look.gradFrom = hues.first; Look.gradTo = hues.second } }
            }
        }
        // custom: drag either end's hue
        HueSlider(Look.gradFrom) { Look.gradFrom = it }
        HueSlider(Look.gradTo) { Look.gradTo = it }
        Column(Modifier.padding(top = 28.dp)) {
            SectionLabel(stringResource(R.string.s_dim))
            ValueSlider(Look.gradDim, 0, 90, "${Look.gradDim} %") { Look.gradDim = it }
        }
    }
    if (Look.veiled) Column(Modifier.padding(top = 28.dp)) {
        SectionLabel(stringResource(R.string.s_dim))
        ValueSlider(Look.dim, Look.DIM_MIN, Look.DIM_MAX, "${Look.dim} %") { Look.dim = it }
    }
    // photo: blurred here. System wallpaper: only phones with cross-window blur on can blur it (many Samsungs can't)
    val ctx = LocalContext.current
    val canBlur = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S && (Look.background == Look.BG_PHOTO ||
        Look.background == Look.BG_SYSTEM && ctx.getSystemService(android.view.WindowManager::class.java).isCrossWindowBlurEnabled)
    if (canBlur) Column(Modifier.padding(top = 28.dp)) {
        SectionLabel(stringResource(R.string.s_blur))
        ValueSlider(Look.blur, 0, Look.BLUR_MAX, if (Look.blur == 0) stringResource(R.string.s_off) else "${Look.blur} dp", step = 2) { Look.blur = it }
    } else if (Look.background == Look.BG_SYSTEM || Look.background == Look.BG_GRADIENT)
        BasicText(stringResource(if (Look.background == Look.BG_SYSTEM) R.string.s_blur_system else R.string.s_blur_photo), Modifier.padding(top = 20.dp, start = 4.dp), style = SmallText.copy(fontSize = 13.sp))
    if (Look.veiled) Card(Modifier.padding(top = 20.dp), rows = listOfNotNull(
        { Toggle(stringResource(R.string.s_fade), Look.veilFade) { v -> set { Look.veilFade = v } } },
        // darker on the left, where the clock and the list sit; the picture stays clear on the right
        { Toggle(stringResource(R.string.s_veil_side), Look.veilSide) { v -> set { Look.veilSide = v } } },
        if (Look.background == Look.BG_PHOTO) ({ Toggle(stringResource(R.string.s_gray), Look.gray) { v -> set { Look.gray = v } } }) else null,
    ))
    if (Look.background == Look.BG_PHOTO) PhoneWallpaperSection()
    Section(stringResource(R.string.s_clock_style)) {
        ClockStyle.entries.forEach { st -> Choice(stringResource(st.label), Look.clockStyle == st.ordinal) { set { Look.clockStyle = st.ordinal } } }
    }
    Section(stringResource(R.string.s_font)) {
        // each name written in its own font
        FONTS.forEachIndexed { i, (name, _) -> Choice(name, Look.font == i, FontFamilies[i]) { set { Look.font = i } } }
    }
    Section(stringResource(R.string.s_theme)) {
        ThemeChoice(stringResource(R.string.th_none), Look.THEME_NONE, null, set)
        ThemeChoice(stringResource(R.string.th_wall), Look.THEME_WALL, null, set)
        val names = mapOf("amber" to R.string.th_amber, "sage" to R.string.th_sage, "sea" to R.string.th_sea, "rose" to R.string.th_rose, "lilac" to R.string.th_lilac)
        Look.THEMES.forEach { (key, argb) -> ThemeChoice(stringResource(names.getValue(key)), key, Color(argb), set) }
    }
    Section(stringResource(R.string.s_text_color)) {
        Choice(stringResource(R.string.tc_auto), Look.textColor == 0) { set { Look.textColor = 0 } }
        val names = mapOf("white" to R.string.tc_white, "cream" to R.string.tc_cream, "sand" to R.string.tc_sand, "mint" to R.string.tc_mint,
            "sky" to R.string.tc_sky, "pink" to R.string.tc_pink, "lilac" to R.string.tc_lilac, "ink" to R.string.tc_ink)
        Look.TEXT_COLORS.forEach { (key, argb) ->
            Choice(stringResource(names.getValue(key)), Look.textColor == argb,
                leading = { Box(Modifier.size(9.dp).background(Color(argb), CircleShape).border(0.5.dp, Dim, CircleShape)) }) { set { Look.textColor = argb } }
        }
    }
    Column(Modifier.padding(top = 28.dp)) {
        SectionLabel(stringResource(R.string.s_clock_top))
        ValueSlider(Look.clockTop, 0, Look.CLOCK_TOP_MAX, "${Look.clockTop} dp", step = 10) { Look.clockTop = it }
    }
    Section(stringResource(R.string.s_clock)) {
        sizes.forEachIndexed { i, label -> Choice(label, Look.clockSize == i) { set { Look.clockSize = i } } }
    }
    Section(stringResource(R.string.s_text)) {
        sizes.forEachIndexed { i, label -> Choice(label, Look.textSize == i) { set { Look.textSize = i } } }
    }
    Section(stringResource(R.string.s_icons)) {
        listOf(R.string.ic_gray, R.string.ic_color, R.string.ic_themed, R.string.ic_none).forEachIndexed { i, label ->
            Choice(stringResource(label), Look.iconStyle == i) { set { Look.iconStyle = i } }
        }
    }
    val packs = remember { IconPacks.installed(ctx) }
    if (packs.isNotEmpty() && Look.iconStyle != Look.ICON_NONE) Section(stringResource(R.string.s_icon_pack)) {
        Choice(stringResource(R.string.ip_none), Look.iconPack.isEmpty()) { set { Look.iconPack = "" } }
        packs.forEach { (pkg, label) -> Choice(label.lowercase(), Look.iconPack == pkg) { set { Look.iconPack = pkg; if (Look.iconStyle != Look.ICON_NONE) Look.iconStyle = Look.ICON_COLOR } } }
    }
    if (Look.iconStyle != Look.ICON_NONE) Section(stringResource(R.string.s_icon_shape)) {
        listOf(R.string.sh_system, R.string.sh_circle, R.string.sh_rounded).forEachIndexed { i, label ->
            Choice(stringResource(label), Look.iconShape == i) { set { Look.iconShape = i } }
        }
    }
    Section(stringResource(R.string.s_format)) {
        Choice("24 h", Look.clock24) { set { Look.clock24 = true } }
        Choice("12 h", !Look.clock24) { set { Look.clock24 = false } }
    }
}

/**
 * Saved themes: tap applies (the chosen one is filled while nothing has changed since), "+ save current" adds one,
 * long-press a saved one for rename · update · delete. The built-in one can only be applied.
 */
@Composable
private fun ThemesSection(onApplied: (Boolean) -> Unit) {
    var menu by remember { mutableStateOf<String?>(null) }     // theme id whose options are open
    var renaming by remember { mutableStateOf<String?>(null) } // theme id being renamed
    val current = Look.snapshot()
    val newName = stringResource(R.string.tm_new, Look.themes.size + 1)
    Section(stringResource(R.string.s_themes)) {
        (Look.BUILTIN_THEMES + Look.themes).forEach { t ->
            Choice(
                if (t.builtIn) stringResource(BUILTIN_NAMES[t.id] ?: R.string.tm_night) else t.name, t.values == current,
                onLongClick = if (t.builtIn) null else ({ menu = if (menu == t.id) null else t.id; renaming = null }),
            ) { menu = null; onApplied(Look.applyTheme(t)) }
        }
        Choice("+ " + stringResource(R.string.tm_save), false) { Look.saveTheme(newName); menu = null }
    }
    val chosen = Look.themes.firstOrNull { it.id == menu }
    if (chosen != null && renaming == null) Row(Modifier.padding(top = 12.dp, start = 4.dp), horizontalArrangement = Arrangement.spacedBy(22.dp)) {
        listOf(
            R.string.tm_rename to { renaming = chosen.id },
            R.string.tm_update to { Look.saveTheme(chosen.name, chosen.id); menu = null },
            R.string.tm_delete to { Look.deleteTheme(chosen.id); menu = null },
        ).forEach { (label, action) ->
            BasicText(stringResource(label), Modifier.clickable(interactionSource = null, indication = null, onClick = action).padding(vertical = 6.dp), style = SmallText)
        }
    }
    if (chosen != null && renaming == chosen.id) {
        var text by remember(chosen.id) { mutableStateOf(chosen.name) }
        val focus = remember { androidx.compose.ui.focus.FocusRequester() }
        LaunchedEffect(Unit) { focus.requestFocus() }
        fun done() { if (text.isNotBlank()) Look.renameTheme(chosen.id, text.trim()); renaming = null; menu = null }
        androidx.compose.foundation.text.BasicTextField(
            text, { text = it },
            Modifier.padding(top = 12.dp).fillMaxWidth().border(1.dp, Dim.copy(alpha = 0.4f), CircleShape).padding(horizontal = 16.dp, vertical = 10.dp)
                .focusRequester(focus),
            textStyle = RowText.copy(fontSize = 16.sp), cursorBrush = androidx.compose.ui.graphics.SolidColor(Fg), singleLine = true,
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(imeAction = androidx.compose.ui.text.input.ImeAction.Done),
            keyboardActions = androidx.compose.foundation.text.KeyboardActions(onDone = { done() }),
        )
    }
}

@Composable
private fun HomePage(set: (() -> Unit) -> Unit) {
    val ctx = LocalContext.current
    Column(Modifier.padding(top = 20.dp)) {
        SectionLabel(stringResource(R.string.s_show_on_home))
        Card(Modifier.padding(top = 12.dp), rows = listOf(
            { Toggle(stringResource(R.string.s_recents), Look.showRecents) { v -> set { Look.showRecents = v } } },
            // widget pages under the clock (hidden by default; the music player at the bottom covers the common case)
            { Toggle(stringResource(R.string.s_widgets), Look.showWidgets) { v -> set { Look.showWidgets = v } } },
            // newest chat on the home view, answerable in place (needs notification access)
            { Toggle(stringResource(R.string.s_messages), Look.showMessages) { v -> set { Look.showMessages = v } } },
            // newest notification under each app's name in the lists (needs notification access)
            { Toggle(stringResource(R.string.s_previews), Look.showPreviews) { v -> set { Look.showPreviews = v } } },
            // off = Android's status bar (time, battery, wifi) stays visible on the home screen
            { Toggle(stringResource(R.string.s_status_bar), !Look.hideStatusBar) { v -> set { Look.hideStatusBar = !v } } },
            // what you type in search goes to Google for suggestions (only with 2+ letters)
            { Toggle(stringResource(R.string.s_web_suggest), Look.webSuggest) { v -> set { Look.webSuggest = v } } },
            // headphones connected: a row with your music apps
            { Toggle(stringResource(R.string.s_music_headphones), Look.musicOnHeadphones) { v -> set { Look.musicOnHeadphones = v } } },
            // optional: with usage access the recents row also sees apps opened from notifications / links
            { LinkRow(stringResource(R.string.p_usage), stringResource(if (ctx.hasUsageAccess()) R.string.state_on else R.string.state_off)) {
                runCatching { ctx.startActivity(Intent(android.provider.Settings.ACTION_USAGE_ACCESS_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
            } },
        ))
    }
    Section(stringResource(R.string.s_bar)) {
        Choice(stringResource(R.string.s_bar_side), !Look.barBottom && !Look.barLeft) { set { Look.barBottom = false; Look.barLeft = false } }
        Choice(stringResource(R.string.s_bar_left), !Look.barBottom && Look.barLeft) { set { Look.barBottom = false; Look.barLeft = true } }
        Choice(stringResource(R.string.s_bar_bottom), Look.barBottom) { set { Look.barBottom = true } }
    }
    Section(stringResource(R.string.s_bar_space)) {
        ValueSlider(Look.barCell, 12, 30, "${Look.barCell} dp") { Look.barCell = it }
    }
    Section(stringResource(R.string.s_bar_text)) {
        ValueSlider(Look.barTextSp, 8, 22, "${Look.barTextSp} sp") { Look.barTextSp = it }
        Choice("ABC", !Look.barLower) { set { Look.barLower = false } }
        Choice("abc", Look.barLower) { set { Look.barLower = true } }
    }
    Section(stringResource(R.string.s_haptics)) {
        val haptics = androidx.compose.ui.platform.LocalHapticFeedback.current
        val kinds = listOf(null, androidx.compose.ui.hapticfeedback.HapticFeedbackType.SegmentFrequentTick,
            androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove, androidx.compose.ui.hapticfeedback.HapticFeedbackType.VirtualKey)
        listOf(R.string.s_off, R.string.s_soft, R.string.s_normal, R.string.s_strong).forEachIndexed { i, label ->
            // choosing a level plays it once, so you feel it
            Choice(stringResource(label), Look.barHaptics == i) { set { Look.barHaptics = i }; kinds[i]?.let(haptics::performHapticFeedback) }
        }
    }
    Section(stringResource(R.string.s_info)) {
        val names = mapOf(Look.INFO_DATE to R.string.i_date, Look.INFO_WEATHER to R.string.i_weather, Look.INFO_RINGER to R.string.i_ringer, Look.INFO_NET to R.string.i_net,
            Look.INFO_BATTERY to R.string.i_battery, Look.INFO_ALARM to R.string.i_alarm, Look.INFO_EVENT to R.string.i_event, Look.INFO_NOTIF to R.string.i_notif)
        // each one toggles on its own
        Look.INFO_ALL.forEach { k -> Choice(stringResource(names.getValue(k)), k in Look.info) { set { Look.info = if (k in Look.info) Look.info - k else Look.info + k } } }
    }
    BackupSection()
}

/** Backup file: every launcher pref (typed) plus custom app icons as base64. Background photos aren't included. */
internal fun exportBackup(ctx: Context): String {
    val prefs = org.json.JSONObject()
    ctx.getSharedPreferences("launcher", Context.MODE_PRIVATE).all.forEach { (k, v) ->
        if (k == "weather" || v == null) return@forEach // a cache, refetched
        val t = when (v) { is Boolean -> "b"; is Int -> "i"; is Long -> "l"; is Float -> "f"; is Set<*> -> "set"; else -> "s" }
        prefs.put(k, org.json.JSONObject().put("t", t).put("v", if (v is Set<*>) org.json.JSONArray(v.toList()) else v))
    }
    val icons = org.json.JSONObject()
    java.io.File(ctx.filesDir, "icons").listFiles()?.forEach { icons.put(it.name, android.util.Base64.encodeToString(it.readBytes(), android.util.Base64.NO_WRAP)) }
    return org.json.JSONObject().put("minimal", 1).put("prefs", prefs).put("icons", icons).toString()
}

/** Replaces every launcher pref with the file's; false (nothing changed) if it isn't a Minimal backup. */
internal fun importBackup(ctx: Context, text: String): Boolean = runCatching {
    val o = org.json.JSONObject(text)
    require(o.has("minimal"))
    val pr = o.getJSONObject("prefs")
    val e = ctx.getSharedPreferences("launcher", Context.MODE_PRIVATE).edit().clear()
    pr.keys().forEach { k ->
        val x = pr.getJSONObject(k)
        when (x.getString("t")) {
            "b" -> e.putBoolean(k, x.getBoolean("v"))
            "i" -> e.putInt(k, x.getInt("v"))
            "l" -> e.putLong(k, x.getLong("v"))
            "f" -> e.putFloat(k, x.getDouble("v").toFloat())
            "set" -> x.getJSONArray("v").let { a -> e.putStringSet(k, (0 until a.length()).map(a::getString).toSet()) }
            else -> e.putString(k, x.getString("v"))
        }
    }
    e.commit()
    val dir = java.io.File(ctx.filesDir, "icons").apply { mkdirs() }
    o.optJSONObject("icons")?.let { ic ->
        ic.keys().forEach { n -> if ('/' !in n && !n.startsWith(".")) java.io.File(dir, n).writeBytes(android.util.Base64.decode(ic.getString(n), android.util.Base64.DEFAULT)) }
    }
    true
}.getOrDefault(false)

@Composable
private fun BackupSection() {
    val ctx = LocalContext.current
    var msg by remember { mutableStateOf<Int?>(null) }
    val save = androidx.activity.compose.rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) msg = if (runCatching { ctx.contentResolver.openOutputStream(uri)!!.use { it.write(exportBackup(ctx).toByteArray()) } }.isSuccess) R.string.bk_saved else R.string.bk_failed
    }
    val open = androidx.activity.compose.rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val text = runCatching { ctx.contentResolver.openInputStream(uri)!!.use { it.readBytes().decodeToString() } }.getOrNull()
        if (text != null && importBackup(ctx, text)) (ctx as? android.app.Activity)?.recreate() else msg = R.string.bk_failed
    }
    Section(stringResource(R.string.s_backup)) {
        Choice(stringResource(R.string.bk_export), false) { save.launch("minimal-${java.time.LocalDate.now()}.json") }
        Choice(stringResource(R.string.bk_import), false) { open.launch(arrayOf("application/json", "application/octet-stream", "text/plain")) }
    }
    msg?.let { BasicText(stringResource(it), Modifier.padding(top = 10.dp, start = 4.dp), style = SmallText) }
}

@Composable
private fun GesturesPage(set: (() -> Unit) -> Unit, apps: List<App>, pickApp: (String) -> Unit) {
    Look.GESTURE_DEFAULTS.keys.forEach { g ->
        val current = Look.gestures[g] ?: "none"
        Section(stringResource(GESTURE_NAMES.getValue(g))) {
            GESTURE_ACTIONS.forEach { (action, label) -> Choice(stringResource(label), current == action) { set { Look.gestures[g] = action } } }
            val chosenApp = current.takeIf { it.startsWith("app:") }?.removePrefix("app:")?.let { id -> apps.find { it.id == id } }
            Choice(chosenApp?.label?.lowercase() ?: stringResource(R.string.g_app), chosenApp != null) { pickApp(g) }
        }
    }
}

internal class PermissionState(val label: Int, val on: Boolean, val open: Intent)

/** Every optional permission the launcher uses, whether it's on, and where to change it. */
@Composable
internal fun permissionStates(resumeTick: Int): List<PermissionState> {
    val ctx = LocalContext.current
    return remember(resumeTick) {
        fun granted(p: String) = ctx.checkSelfPermission(p) == PackageManager.PERMISSION_GRANTED
        val appDetails = Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS, android.net.Uri.parse("package:${ctx.packageName}"))
        val listeners = android.provider.Settings.Secure.getString(ctx.contentResolver, "enabled_notification_listeners") ?: ""
        listOfNotNull(
            PermissionState(R.string.p_notifications, ctx.packageName in listeners, Intent(android.provider.Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)),
            PermissionState(R.string.p_accessibility, LockService.instance != null, Intent(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS)),
            PermissionState(R.string.p_usage, ctx.hasUsageAccess(), Intent(android.provider.Settings.ACTION_USAGE_ACCESS_SETTINGS)),
            PermissionState(R.string.p_calendar, granted(Manifest.permission.READ_CALENDAR), appDetails),
            PermissionState(R.string.p_location, granted(Manifest.permission.ACCESS_COARSE_LOCATION), appDetails),
        )
    }
}

@Composable
private fun PermissionsPage(resumeTick: Int) {
    val ctx = LocalContext.current
    BasicText(stringResource(R.string.perm_hint), Modifier.padding(top = 4.dp, bottom = 12.dp), style = SmallText.copy(fontSize = 13.sp))
    Card(rows = permissionStates(resumeTick).map { p ->
        { LinkRow(stringResource(p.label), stringResource(if (p.on) R.string.state_on else R.string.state_off)) {
            runCatching { ctx.startActivity(p.open.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        } }
    })
}

/** Pick the app a gesture opens. */
@Composable
private fun AppPicker(apps: List<App>, onPick: (App) -> Unit, onCancel: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(start = 36.dp, end = 24.dp, top = 64.dp)) {
        BasicText(
            stringResource(R.string.cancel),
            Modifier.clickable(interactionSource = null, indication = null, onClick = onCancel).padding(bottom = 20.dp),
            style = SmallText,
        )
        LazyColumn {
            items(apps, key = { it.id }) { app ->
                BasicText(
                    app.label.lowercase().replaceFirstChar { it.uppercase() },
                    Modifier.fillMaxWidth().clickable(interactionSource = null, indication = null) { onPick(app) }.padding(vertical = 10.dp),
                    style = RowText,
                )
            }
        }
    }
}

/** Number picker on a line (dim %, clock offset…): tap or drag. Updates live; saved when the finger lifts. */
@Composable
private fun ValueSlider(value: Int, min: Int, max: Int, label: String, step: Int = 1, onChange: (Int) -> Unit) {
    val fg = Fg
    val dim = Dim
    val span = max - min
    fun valueAt(x: Float, width: Int) = ((min + x / width * span) / step).roundToInt().times(step).coerceIn(min, max)
    Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Canvas(
            Modifier.weight(1f).height(36.dp)
                .pointerInput(Unit) { detectTapGestures { onChange(valueAt(it.x, size.width)); Look.save() } }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(onDragStart = { sliding = true }, onDragEnd = { sliding = false; Look.save() }, onDragCancel = { sliding = false; Look.save() }) { change, _ ->
                        change.consume()
                        onChange(valueAt(change.position.x, size.width))
                    }
                }
        ) {
            val y = size.height / 2
            val x = size.width * (value - min) / span.toFloat()
            drawLine(dim, Offset(0f, y), Offset(size.width, y), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
            drawLine(fg, Offset(0f, y), Offset(x, y), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
            drawCircle(fg, radius = 8.dp.toPx(), center = Offset(x, y))
        }
        BasicText(label, Modifier.padding(start = 18.dp).width(64.dp), style = RowText.copy(fontSize = 19.sp))
    }
}

/** Hue picker for one end of the gradient: a thin rainbow line, the knob filled with the chosen color. */
@Composable
private fun HueSlider(hue: Int, onChange: (Int) -> Unit) {
    val fg = Fg
    val rainbow = Brush.horizontalGradient((0..360 step 60).map { Color.hsv(it.toFloat(), 0.5f, 0.85f) })
    fun valueAt(x: Float, width: Int) = (x / width * 359).roundToInt().coerceIn(0, 359)
    Canvas(
        Modifier.fillMaxWidth().padding(top = 6.dp).height(36.dp)
            .pointerInput(Unit) { detectTapGestures { onChange(valueAt(it.x, size.width)); Look.save() } }
            .pointerInput(Unit) {
                detectHorizontalDragGestures(onDragStart = { sliding = true }, onDragEnd = { sliding = false; Look.save() }, onDragCancel = { sliding = false; Look.save() }) { change, _ ->
                    change.consume()
                    onChange(valueAt(change.position.x, size.width))
                }
            }
    ) {
        val y = size.height / 2
        val x = size.width * hue / 359f
        drawLine(rainbow, Offset(0f, y), Offset(size.width, y), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
        drawCircle(Color.hsv(hue.toFloat(), 0.5f, 0.85f), radius = 8.dp.toPx(), center = Offset(x, y))
        drawCircle(fg, radius = 8.dp.toPx(), center = Offset(x, y), style = androidx.compose.ui.graphics.drawscope.Stroke(1.dp.toPx()))
    }
}

/** Whether the user granted "usage access" (special permission, toggled in system settings). */
fun Context.hasUsageAccess(): Boolean {
    val ops = getSystemService(AppOpsManager::class.java)
    val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        ops.unsafeCheckOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), packageName)
    } else {
        @Suppress("DEPRECATION") ops.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), packageName)
    }
    return mode == AppOpsManager.MODE_ALLOWED
}

// ---- Wallpaper browser (settings → background → explore…): Wallhaven, portrait only, 2-column grid, preview with framing.

private val WALL_TOPICS = listOf(
    "digital art" to R.string.wt_art, "anime" to R.string.wt_anime, "fantasy art" to R.string.wt_fantasy,
    "nature" to R.string.wt_nature, "landscape" to R.string.wt_landscape, "city" to R.string.wt_city, "minimalism" to R.string.wt_minimal,
    "abstract" to R.string.wt_abstract, "space" to R.string.wt_space, "animals" to R.string.wt_animals, "cyberpunk" to R.string.wt_cyberpunk,
)

@Composable
private fun WallThumb(url: String, modifier: Modifier) {
    val img by androidx.compose.runtime.produceState(Wallpapers.cachedThumb(url), url) {
        if (value == null) value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { Wallpapers.thumb(url) }
    }
    Box(modifier.background(Fg.copy(alpha = 0.06f))) {
        img?.let { Image(it, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop) }
    }
}

@Composable
internal fun WallpaperBrowser(onClose: () -> Unit, onUsed: () -> Unit) {
    var query by remember { mutableStateOf("") }   // what's typed
    var topic by remember { mutableStateOf(WALL_TOPICS[0].first) } // what's loaded (a topic or a typed search)
    var walls by remember { mutableStateOf(emptyList<Wallpapers.Wall>()) }
    var page by remember { mutableStateOf(0) }
    var last by remember { mutableStateOf(1) }
    var loading by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    var chosen by remember { mutableStateOf<Wallpapers.Wall?>(null) }
    val grid = androidx.compose.foundation.lazy.grid.rememberLazyGridState()
    val scope = androidx.compose.runtime.rememberCoroutineScope()

    fun load(next: Boolean) {
        if (loading || next && page >= last) return
        loading = true; failed = false
        val p = if (next) page + 1 else 1
        val t = topic
        scope.launch {
            val r = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { runCatching { Wallpapers.search(t, p) }.getOrNull() }
            if (t == topic) {
                if (r == null) failed = true
                else { walls = if (p == 1) r.walls else (walls + r.walls).distinctBy { it.id }; page = p; last = r.last }
            }
            loading = false
        }
    }
    LaunchedEffect(topic) { walls = emptyList(); page = 0; last = 1; loading = false; grid.scrollToItem(0); load(false) }
    // near the end: next page
    LaunchedEffect(grid) {
        androidx.compose.runtime.snapshotFlow { grid.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0 }
            .collect { if (walls.isNotEmpty() && it >= walls.size - 6) load(true) }
    }
    BackHandler { if (chosen != null) chosen = null else onClose() }

    chosen?.let { w -> WallPreview(w, onBack = { chosen = null }, onUsed = onUsed); return }

    Column(Modifier.fillMaxSize().background(Bg).windowInsetsPadding(WindowInsets.safeDrawing).padding(horizontal = 20.dp)) {
        Row(Modifier.padding(top = 20.dp, bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            BasicText("‹", Modifier.clickable(interactionSource = null, indication = null, onClick = onClose).padding(end = 14.dp, bottom = 4.dp),
                style = RowText.copy(fontSize = 34.sp, fontWeight = FontWeight.Thin))
            BasicText(stringResource(R.string.wp_title), style = RowText.copy(fontSize = 34.sp, fontWeight = FontWeight.Thin))
        }
        BasicTextField(
            query, { query = it },
            Modifier.fillMaxWidth().clip(CircleShape).background(Fg.copy(alpha = 0.06f)).padding(horizontal = 18.dp, vertical = 12.dp),
            textStyle = RowText.copy(fontSize = 17.sp), singleLine = true, cursorBrush = androidx.compose.ui.graphics.SolidColor(Fg),
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(imeAction = androidx.compose.ui.text.input.ImeAction.Search),
            keyboardActions = androidx.compose.foundation.text.KeyboardActions(onSearch = { if (query.isNotBlank()) topic = query.trim() }),
            decorationBox = { inner -> Box { if (query.isEmpty()) BasicText(stringResource(R.string.wp_search), style = RowText.copy(fontSize = 17.sp, color = Dim)); inner() } },
        )
        Row(Modifier.padding(vertical = 12.dp).horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            WALL_TOPICS.forEach { (q, label) -> Choice(stringResource(label), topic == q) { query = ""; topic = q } }
        }
        Box(Modifier.weight(1f)) {
            androidx.compose.foundation.lazy.grid.LazyVerticalGrid(
                androidx.compose.foundation.lazy.grid.GridCells.Fixed(2), Modifier.fillMaxSize(), grid,
                horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 24.dp),
            ) {
                items(walls.size, key = { walls[it].id }) { i ->
                    val w = walls[i]
                    WallThumb(w.thumb, Modifier.fillMaxWidth().aspectRatio(0.6f).clip(RoundedCornerShape(18.dp))
                        .clickable(interactionSource = null, indication = null) { chosen = w })
                }
            }
            val note = when {
                failed && walls.isEmpty() -> R.string.wp_offline
                loading && walls.isEmpty() -> R.string.wp_loading
                !loading && walls.isEmpty() && page > 0 -> R.string.wp_none
                else -> null
            }
            note?.let { BasicText(stringResource(it), Modifier.align(Alignment.TopCenter).padding(top = 40.dp), style = SmallText) }
        }
    }
}

/** Full picture behind a sample clock; drag sideways to choose the part that shows, then "use". */
@Composable
private fun WallPreview(w: Wallpapers.Wall, onBack: () -> Unit, onUsed: () -> Unit) {
    val ctx = LocalContext.current
    val targetH = ctx.resources.displayMetrics.heightPixels
    val thumb = remember(w.id) { Wallpapers.cachedThumb(w.thumb) }
    val full by androidx.compose.runtime.produceState<android.graphics.Bitmap?>(null, w.id) {
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { Wallpapers.full(w.full, targetH) }
    }
    var bias by remember(w.id) { mutableStateOf(0f) }
    var saving by remember { mutableStateOf(false) }
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    Box(Modifier.fillMaxSize().background(Color.Black)
        .pointerInput(w.id) { detectHorizontalDragGestures { ch, dx -> ch.consume(); bias = (bias - dx / size.width * 2.5f).coerceIn(-1f, 1f) } }) {
        val img = full?.asImageBitmap() ?: thumb
        img?.let { Image(it, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop, alignment = androidx.compose.ui.BiasAlignment(bias, 0f)) }
        // as it will look: a picked wallpaper keeps at most 35 % dim, so the picture stays visible
        Box(Modifier.fillMaxSize().background(run { val side = Look.veilSide; Look.veilSide = true; veilBrush(Bg, minOf(Look.dim, 35)).also { Look.veilSide = side } }))
        // sample clock where the home screen puts it
        val now = remember { java.time.LocalDateTime.now() }
        Column(Modifier.align(Alignment.CenterStart).padding(start = 36.dp, bottom = 120.dp)) {
            BasicText(now.format(java.time.format.DateTimeFormatter.ofPattern(Look.timePattern())).lowercase(), style = RowText.copy(color = Accent, fontSize = Look.clockSp.sp, fontWeight = FontWeight.Thin))
            BasicText(now.format(java.time.format.DateTimeFormatter.ofPattern("EEEE d MMMM")).lowercase(), style = SmallText)
        }
        Column(
            Modifier.align(Alignment.BottomCenter).windowInsetsPadding(WindowInsets.safeDrawing).padding(bottom = 28.dp)
                .clip(RoundedCornerShape(28.dp)).background(Bg.copy(alpha = 0.82f)).padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            BasicText(stringResource(if (full == null) R.string.wp_loading else R.string.wp_drag), Modifier.padding(bottom = 14.dp), style = SmallText)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Choice(stringResource(R.string.wp_back), false, onClick = onBack)
                Choice(stringResource(if (saving) R.string.wp_saving else R.string.wp_use), full != null) {
                    val bmp = full ?: return@Choice
                    if (saving) return@Choice
                    saving = true
                    scope.launch {
                        val ok = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { Wallpapers.saveAsBackground(ctx, bmp, bias) }
                        saving = false
                        if (ok) { Look.background = Look.BG_PHOTO; Look.scene = ""; Look.gray = false; Look.dim = minOf(Look.dim, 35); Look.veilSide = true; Look.save(); onUsed() }
                    }
                }
            }
        }
    }
}
