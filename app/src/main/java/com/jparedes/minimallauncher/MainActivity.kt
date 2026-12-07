package com.jparedes.minimallauncher

import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.border
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.animation.core.MutableTransitionState
import android.Manifest
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.view.WindowManager
import androidx.activity.result.PickVisualMediaRequest
import androidx.compose.ui.layout.ContentScale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import android.accessibilityservice.AccessibilityService
import android.content.BroadcastReceiver
import android.content.ContentUris
import android.content.Context
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.BatteryManager
import android.os.SystemClock
import android.provider.CalendarContract
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.ui.zIndex
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.layout.offset
import android.appwidget.AppWidgetManager
import androidx.lifecycle.lifecycleScope
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.gestures.draggable
import kotlin.math.roundToInt
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.TextUnit
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import java.time.Instant
import java.time.ZoneId
import android.content.ComponentName
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.net.Uri
import android.os.Build
import androidx.compose.ui.platform.LocalContext
import android.os.Bundle
import android.provider.AlarmClock
import android.provider.Settings
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.foundation.layout.Spacer
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.saveable.rememberSaveable
import android.media.AudioManager
import androidx.compose.foundation.Canvas
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.runtime.mutableIntStateOf
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.provider.MediaStore
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import kotlin.math.abs
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

private const val REQ_PICK = 101
private const val REQ_BIND = 102
private const val REQ_CONFIG = 103

/** [user] is null for the phone's own apps; work profile / Private space / Samsung's dual apps carry theirs (ids end in @serial). */
data class App(val label: String, val pkg: String, val activity: String, val installed: Long = 0L, val user: android.os.UserHandle? = null, val serial: Long = 0L, val audio: Boolean = false, val sysCat: Int = -1) {
    val id = if (user == null) "$pkg/$activity" else "$pkg/$activity@$serial"
    val letter: String = letterOf(label)
}

/** Text without accents, for search and A–Z grouping ("Éxito" files under E). */
internal fun fold(s: String) = java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFD).replace(Regex("\\p{Mn}+"), "")

/** First letter, accent folded; Ñ keeps its own letter (after N). */
private fun letterOf(label: String): String {
    val c = label.firstOrNull()?.uppercaseChar() ?: return "#"
    if (c == 'Ñ') return "Ñ"
    return fold(c.toString()).firstOrNull()?.uppercaseChar()?.takeIf { it.isLetter() }?.toString() ?: "#"
}

/** A pop-up folder in the favorites: its name and its apps' ids, in order. Favorites list it as "folder:<id>". */
data class Folder(val name: String, val apps: List<String>)
internal const val FOLDER = "folder:"

// Palette / type — tweak here
// Follows the phone's dark mode: warm off-white on near-black, or the inverse by day
internal val Bg @Composable get(): Color {
    val base = if (isSystemInDarkTheme()) Color(0xFF0A0A0A) else Color(0xFFF4F2EE)
    return if (Look.theme == Look.THEME_NONE) base else androidx.compose.ui.graphics.lerp(base, Accent, 0.06f) // faint tint of the theme
}
/** Gradient background (settings → background → gradient): two hues, deep by night, pastel by day, corner to corner. */
@Composable
internal fun gradientBrush(from: Int = Look.gradFrom, to: Int = Look.gradTo): androidx.compose.ui.graphics.Brush {
    val dark = isSystemInDarkTheme()
    fun c(h: Int) = Color.hsv(h.toFloat(), if (dark) 0.6f else 0.22f, if (dark) 0.3f else 0.96f)
    return androidx.compose.ui.graphics.Brush.linearGradient(listOf(c(from), c(to)))
}
/** Theme accent (settings → appearance → theme): clock, chosen letter, bubble, underlines. Plain [Fg] when no theme. */
internal val Accent @Composable get(): Color {
    if (customText) return Color(Look.textColor) // a chosen text color wins: clock, picked letter, bubble too
    val dark = isSystemInDarkTheme()
    val ctx = LocalContext.current
    val raw = when (val t = Look.theme) {
        Look.THEME_NONE -> null
        // wallpaper: the launcher's own photo, else the phone's wallpaper (Material You palette on Android 12+)
        Look.THEME_WALL -> Look.photoAccent?.takeIf { Look.background == Look.BG_PHOTO }
            ?: if (Look.background == Look.BG_GRADIENT) android.graphics.Color.HSVToColor(floatArrayOf(Look.gradFrom.toFloat(), 0.5f, 0.9f)) else null
            ?: if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) ctx.getColor(android.R.color.system_accent1_200)
            else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) android.app.WallpaperManager.getInstance(ctx).getWallpaperColors(android.app.WallpaperManager.FLAG_SYSTEM)?.primaryColor?.toArgb()
            else null
        else -> Look.THEMES[t]
    } ?: return Fg
    // same lightness for every source: bright and soft on dark, deeper on light
    val hsv = FloatArray(3).also { android.graphics.Color.colorToHSV(raw, it) }
    hsv[1] = hsv[1].coerceIn(0.3f, 0.55f)
    hsv[2] = if (dark) 0.88f else 0.5f
    return Color(android.graphics.Color.HSVToColor(hsv))
}
/** True inside the settings page: custom home text color off there (it could vanish on the page's own background). */
internal val LocalPlainText = androidx.compose.runtime.staticCompositionLocalOf { false }
private val customText @Composable get() = Look.textColor != 0 && !LocalPlainText.current
internal val Fg @Composable get() = when {
    customText -> Color(Look.textColor)
    isSystemInDarkTheme() -> Color(0xFFE8E6E1)
    else -> Color(0xFF1C1B1A)
}
internal val Dim @Composable get() = when {
    customText -> Color(Look.textColor).copy(alpha = 0.68f)
    Look.background == Look.BG_NONE -> if (isSystemInDarkTheme()) Color(0xFF6B6965) else Color(0xFF8E8B86)
    else -> if (isSystemInDarkTheme()) Color(0xFFB5B2AC) else Color(0xFF4F4C48) // stronger over images
}
/** Soft halo in the theme color behind text, only when there's an image behind it. */
internal val TextShadow @Composable get() = if (Look.background == Look.BG_NONE) null else Shadow(Bg.copy(alpha = 0.75f), blurRadius = 10f)

// Variable fonts (OFL), one file each, instantiated at the weights we use (settings → appearance → font).
// Space Grotesk and Comfortaa only go 300–700, Manrope 200–800: thinner/heavier requests clamp to their ends.
internal val FONTS = listOf("jost" to R.font.jost, "fraunces" to R.font.fraunces, "jetbrains mono" to R.font.jetbrains_mono, "space grotesk" to R.font.space_grotesk,
    "outfit" to R.font.outfit, "urbanist" to R.font.urbanist, "manrope" to R.font.manrope, "montserrat" to R.font.montserrat,
    "raleway" to R.font.raleway, "comfortaa" to R.font.comfortaa)
@OptIn(ExperimentalTextApi::class)
internal val FontFamilies = FONTS.map { (_, res) ->
    FontFamily(
        listOf(FontWeight.Thin, FontWeight.ExtraLight, FontWeight.Light, FontWeight.Normal, FontWeight.Bold, FontWeight.Black).map {
            Font(res, it, variationSettings = FontVariation.Settings(FontVariation.weight(it.weight)))
        }
    )
}
/** The chosen font (name kept from when it was always thin Jost). */
internal val Thin get() = FontFamilies.getOrElse(Look.font) { FontFamilies[0] }
internal val RowText @Composable get() = TextStyle(color = Fg, fontSize = Look.textSp.sp, fontFamily = Thin, fontWeight = FontWeight.Light, letterSpacing = 0.5.sp, shadow = TextShadow)
internal val Grayscale = ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
/** App icons: gray by default, original colors with settings → appearance → color icons. */
internal val IconFilter get() = if (Look.iconStyle == Look.ICON_GRAY || Look.iconStyle == Look.ICON_NONE) Grayscale else null
/** Dim veil over a photo / wallpaper: even, or (Look.veilFade) light at the top and darkest under the list. */
internal fun veilBrush(bg: Color, dim: Int = Look.dim): Brush {
    val a = dim / 100f
    if (Look.veilSide) return Brush.horizontalGradient(0f to bg.copy(alpha = maxOf(a, 0.6f)), 0.55f to bg.copy(alpha = maxOf(a, 0.6f) * 0.55f), 1f to bg.copy(alpha = a * 0.2f))
    return if (!Look.veilFade) SolidColor(bg.copy(alpha = a))
    else Brush.verticalGradient(0f to bg.copy(alpha = a * 0.4f), 0.35f to bg.copy(alpha = a * 0.75f), 0.6f to bg.copy(alpha = a), 1f to bg.copy(alpha = maxOf(a, 0.96f)))
}
internal val SmallText @Composable get() = TextStyle(color = Dim, fontSize = 15.sp, fontFamily = Thin, letterSpacing = 1.sp, shadow = TextShadow)

@OptIn(ExperimentalFoundationApi::class)
class MainActivity : ComponentActivity() {
    private var apps by mutableStateOf(emptyList<App>())
    private var letter by mutableStateOf<String?>(null)
    private var query by mutableStateOf<String?>(null)   // null = not searching
    private var menuFor by mutableStateOf<String?>(null) // app id whose long-press menu is open
    private val prefs by lazy { getSharedPreferences("launcher", MODE_PRIVATE) }
    private var favorites by mutableStateOf(emptyList<String>()) // ordered app ids
    private var scrubbing by mutableStateOf(false) // finger on the letter bar: the background darkens behind the arc
    private var moving by mutableStateOf(false) // favorites in reorder mode: drag rows, "done" ends it
    private var folders by mutableStateOf(mapOf<String, Folder>()) // folder id → folder (pref "folders", JSON)
    private var openFolder by mutableStateOf<String?>(null) // folder shown open in the favorites
    private var renaming by mutableStateOf<String?>(null)   // app id, or "folder:<id>", whose name is being edited
    private var category by mutableStateOf<Category?>(null) // a category picked on the empty search screen
    private var catTick by mutableIntStateOf(0)             // bumps when an app's category is changed from its menu
    private var iconTick by mutableIntStateOf(0)            // bumps when a custom icon changes, so rows redraw
    private var iconFor: App? = null
    private val pickIcon = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        val app = iconFor ?: return@registerForActivityResult
        if (uri != null) saveIcon(app, uri)
    }
    private var resumes by mutableStateOf(0) // bumps on every resume so the status line refreshes
    private val askAny = registerForActivityResult(ActivityResultContracts.RequestPermission()) { resumes++ }
    private val askHome = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { resumes++ }
    private val askCalendar = registerForActivityResult(ActivityResultContracts.RequestPermission()) { resumes++ }

    // --- Widget area: one paged space. Pages are "w:<appWidgetId>" (other apps) or "n:<kind>" (built-in, see NativeWidgets.kt)
    private val widgetManager by lazy { AppWidgetManager.getInstance(this) }
    private val widgetHost by lazy {
        LauncherWidgetHost(applicationContext, onLongPress = { widgetMenu = "w:$it" }) { dx, dy ->
            when {
                kotlin.math.abs(dx) > kotlin.math.abs(dy) -> pageBy(if (dx < 0) 1 else -1)
                dy > 0 -> runGesture("down")
                else -> runGesture("up")
            }
        }
    }
    private var pages by mutableStateOf(emptyList<String>())
    private var widgetMenu by mutableStateOf<String?>(null) // page whose long-press menu is open
    private var choosingWidget by mutableStateOf(false)    // inline "which widget?" row is open
    private var pendingWidget = -1
    private var pageBy: (Int) -> Unit = {} // set by the pager; widget views can't reach Compose state directly

    // --- Settings & background
    private var settingsOpen by mutableStateOf(false)
    private var bgImage by mutableStateOf<ImageBitmap?>(null)
    private val bgFile by lazy { File(filesDir, "background.jpg") }

    private val pickPhoto = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri == null) return@registerForActivityResult
        lifecycleScope.launch {
            val bmp = withContext(Dispatchers.IO) { runCatching { importBackground(uri) }.getOrNull()?.also { Look.photoAccent = photoAccent(it) } }
            if (bmp != null) {
                bgImage = bmp.asImageBitmap()
                Look.background = Look.BG_PHOTO; Look.scene = ""; Look.save() // your own photo, not a painted scene
                applyWindowBackground()
            }
        }
    }

    /** Copies the chosen photo into app storage, scaled to just cover the screen (picker URIs don't last). */
    private fun importBackground(uri: Uri): android.graphics.Bitmap {
        val dm = resources.displayMetrics
        val bmp = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            ImageDecoder.decodeBitmap(ImageDecoder.createSource(contentResolver, uri)) { decoder, info, _ ->
                val scale = maxOf(dm.widthPixels.toFloat() / info.size.width, dm.heightPixels.toFloat() / info.size.height).coerceAtMost(1f)
                decoder.setTargetSize((info.size.width * scale).toInt().coerceAtLeast(1), (info.size.height * scale).toInt().coerceAtLeast(1))
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE // so it can be re-encoded below
            } // ImageDecoder also applies the photo's EXIF rotation
        } else {
            contentResolver.openInputStream(uri)!!.use { BitmapFactory.decodeStream(it) }
        }
        bgFile.outputStream().use { bmp.compress(android.graphics.Bitmap.CompressFormat.JPEG, 90, it) }
        return bmp
    }

    /** The window is always transparent (see themes.xml); this only decides whether Android draws the wallpaper behind it. */
    private fun applyWindowBlur() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
        val r = if (Look.background == Look.BG_SYSTEM) (Look.blur * resources.displayMetrics.density).toInt() else 0
        if (r > 0) window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND) else window.clearFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
        window.attributes = window.attributes.apply { blurBehindRadius = r }
    }

    private var suggestions by mutableStateOf(emptyList<String>())

    /** Up to four Google suggestions for [q]; empty when offline. */
    private fun fetchSuggestions(q: String): List<String> = runCatching {
        val url = java.net.URL("https://suggestqueries.google.com/complete/search?client=firefox&hl=" +
            java.util.Locale.getDefault().language + "&q=" + Uri.encode(q))
        val c = (url.openConnection() as java.net.HttpURLConnection).apply { connectTimeout = 2500; readTimeout = 2500 }
        val text = c.inputStream.use { it.readBytes().toString(Charsets.UTF_8) }.also { c.disconnect() }
        val a = org.json.JSONArray(text).getJSONArray(1)
        (0 until a.length()).map(a::getString).filter { !it.equals(q, ignoreCase = true) }.take(4)
    }.getOrDefault(emptyList())

    private fun applyWindowBackground() {
        if (Look.background == Look.BG_SYSTEM) window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER)
        else window.clearFlags(WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER)
    }

    // Home pressed while the launcher is already in front: close whatever is open
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        settingsOpen = false
        resetView()
        // Debug builds only: `adb shell am start -n com.jparedes.minimallauncher/.MainActivity --ei wx_test <WMO code>`
        // forces the inline weather glyph so each icon can be checked; any normal Home press clears it.
        weatherTestCode = if (applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE != 0 && intent.hasExtra("wx_test"))
            intent.getIntExtra("wx_test", 0) else null
        moonTestPhase = if (applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE != 0 && intent.hasExtra("moon"))
            intent.getFloatExtra("moon", 0f) else null
        // debug: --ei clock_style <0..3> previews a clock face without saving it (Home press keeps it until restart)
        if (applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE != 0 && intent.hasExtra("clock_style"))
            Look.clockStyle = intent.getIntExtra("clock_style", 0)
        if (applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE != 0) {
            intent.getStringExtra("theme")?.let { Look.theme = it }
            if (intent.hasExtra("font")) Look.font = intent.getIntExtra("font", 0)
            if (intent.hasExtra("onboarding")) Look.onboarded = !intent.getBooleanExtra("onboarding", false)
            if (intent.hasExtra("bar_left")) Look.barLeft = intent.getBooleanExtra("bar_left", false)
            // --es apply_theme builtin:dusk applies a built-in theme (saved, like tapping it)
            intent.getStringExtra("apply_theme")?.let { id -> Look.BUILTIN_THEMES.find { it.id == id }?.let(Look::applyTheme) }
        }
        // debug: --ez msg_test true shows a fake chat in the message card (gone with the next real notification change),
        // a new one each time (to see the swap animation); --ez msg_test false hides it
        if (applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE != 0 && intent.hasExtra("msg_test") && !intent.getBooleanExtra("msg_test", false))
            NotificationDots.messages.value = emptyList()
        if (applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE != 0 && intent.getBooleanExtra("msg_test", false)) {
            val pi = android.app.PendingIntent.getBroadcast(this, 0, Intent("test.noop").setPackage(packageName), android.app.PendingIntent.FLAG_MUTABLE)
            val input = android.app.RemoteInput.Builder("text").build()
            NotificationDots.messages.value = listOf(
                Message("test${System.nanoTime()}", packageName, "Niklas", "Hi, what's up?", System.currentTimeMillis(),
                    android.app.Notification.Action.Builder(null, "Reply", pi).addRemoteInput(input).build(),
                    listOf(android.app.Notification.Action.Builder(null, "Mark as read", pi).build(), android.app.Notification.Action.Builder(null, "Mute", pi).build()),
                    listOf("Nothing much", "Not much, you?", "How are you?"), null),
                Message("test2", packageName, "x", "", 0, null, emptyList(), emptyList(), null),
            )
        }
    }
    private var weatherTestCode by mutableStateOf<Int?>(null)
    private var moonTestPhase by mutableStateOf<Float?>(null) // debug: --ef moon <0..1> forces night + that phase

    private var weather by mutableStateOf<Weather?>(null)
    private var weatherLoading by mutableStateOf(false)
    private val askLocation = registerForActivityResult(ActivityResultContracts.RequestPermission()) { if (it) refreshWeather(force = true) }

    private fun savePages(list: List<String>) {
        pages = list
        prefs.edit().putString("pages", list.joinToString(",")).apply()
    }

    private fun addNative(w: NativeWidget) {
        savePages(pages + w.key)
        if (w == NativeWidget.WEATHER) refreshWeather(force = true)
    }

    // ponytail: refreshes at most every 30 min, only while the launcher is open — no background job
    private fun refreshWeather(force: Boolean = false) {
        if (weatherLoading || !hasLocation()) return
        val cached = weather ?: Weather.fromJson(prefs.getString("weather", null)).also { weather = it }
        if (!force && cached != null && System.currentTimeMillis() - cached.at < 30 * 60_000L) return
        weatherLoading = true
        lifecycleScope.launch {
            fetchWeather()?.let { weather = it; prefs.edit().putString("weather", it.toJson()).apply() }
            weatherLoading = false
        }
    }

    // Other apps' widgets: 1) system picker (it binds the widget itself) → 2) widget's config screen, if any → 3) keep it
    private fun addSystemWidget() {
        pendingWidget = widgetHost.allocateAppWidgetId()
        @Suppress("DEPRECATION")
        startActivityForResult(
            Intent(AppWidgetManager.ACTION_APPWIDGET_PICK)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, pendingWidget)
                // some pickers crash without these two
                .putParcelableArrayListExtra(AppWidgetManager.EXTRA_CUSTOM_INFO, arrayListOf())
                .putParcelableArrayListExtra(AppWidgetManager.EXTRA_CUSTOM_EXTRAS, arrayListOf()),
            REQ_PICK,
        )
    }

    private fun removePage(page: String) {
        if (page.startsWith("w:")) page.removePrefix("w:").toIntOrNull()?.let(widgetHost::deleteAppWidgetId)
        savePages(pages - page)
    }

    @Deprecated("Activity result API doesn't cover AppWidgetHost.startAppWidgetConfigureActivityForResult")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        @Suppress("DEPRECATION") super.onActivityResult(requestCode, resultCode, data)
        val id = pendingWidget
        if (id == -1 || (requestCode != REQ_PICK && requestCode != REQ_BIND && requestCode != REQ_CONFIG)) return
        fun cancel() { widgetHost.deleteAppWidgetId(id); pendingWidget = -1 }
        fun keep() { savePages(pages + "w:$id"); pendingWidget = -1 }
        if (resultCode != RESULT_OK) return cancel()
        when (requestCode) {
            REQ_PICK, REQ_BIND -> {
                val info = widgetManager.getAppWidgetInfo(id)
                when {
                    info == null -> {
                        // Not bound yet: ask the user for permission to place it (only when we know the provider)
                        val provider = data?.component
                        if (requestCode == REQ_PICK && provider != null && !widgetManager.bindAppWidgetIdIfAllowed(id, provider)) {
                            @Suppress("DEPRECATION")
                            startActivityForResult(
                                Intent(AppWidgetManager.ACTION_APPWIDGET_BIND)
                                    .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
                                    .putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, provider),
                                REQ_BIND,
                            )
                        } else if (widgetManager.getAppWidgetInfo(id) != null) keep() else cancel()
                    }
                    info.configure != null -> runCatching {
                        widgetHost.startAppWidgetConfigureActivityForResult(this, id, 0, REQ_CONFIG, null)
                    }.onFailure { keep() }
                    else -> keep()
                }
            }
            REQ_CONFIG -> keep()
        }
    }

    override fun onStart() { super.onStart(); widgetHost.startListening() }
    override fun onStop() { super.onStop(); runCatching { widgetHost.stopListening() } }

    /** "agenda · música · clima · otra app…" — built-ins not added yet, plus the system picker. */
    @Composable
    private fun WidgetChooser() {
        Row(Modifier.padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(22.dp)) {
            NativeWidget.entries.filter { it.key !in pages }.forEach { w -> MenuItem(stringResource(w.label)) { addNative(w) } }
            MenuItem(stringResource(R.string.other_app)) { addSystemWidget() }
        }
    }

    @Composable
    private fun WidgetPage(page: String) {
        val haptics = LocalHapticFeedback.current
        val longPress = Modifier.longPressFirst { haptics.performHapticFeedback(HapticFeedbackType.LongPress); widgetMenu = page }
        val calendar = { safeStart(Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_CALENDAR)); Unit }
        when (NativeWidget.of(page)) {
            NativeWidget.AGENDA -> Box(longPress) {
                val events = remember(resumes) { if (hasCalendar()) upcomingEvents(48, 3) else null }
                AgendaWidget(events, onAsk = { askCalendar.launch(Manifest.permission.READ_CALENDAR) }, onOpen = calendar)
            }
            NativeWidget.MUSIC -> Box(longPress) {
                MusicWidget(onNeedAccess = { safeStart(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) })
            }
            NativeWidget.WEATHER -> Box(longPress) {
                WeatherWidget(
                    hasPermission = hasLocation(), weather = weather, loading = weatherLoading,
                    onAsk = { askLocation.launch(Manifest.permission.ACCESS_COARSE_LOCATION) },
                    onOpen = ::openWeatherApp,
                )
            }
            null -> {
                val id = page.removePrefix("w:").toInt()
                AndroidView(
                    factory = { ctx ->
                        widgetHost.createView(ctx, id, widgetManager.getAppWidgetInfo(id)).apply {
                            val w = (resources.displayMetrics.widthPixels / resources.displayMetrics.density).toInt()
                            @Suppress("DEPRECATION") updateAppWidgetSize(null, w, 200, w, 200)
                        }
                    },
                    Modifier.fillMaxSize(),
                )
            }
        }
    }

    @Composable
    private fun WidgetArea() {
        if (pages.isEmpty()) {
            if (choosingWidget) WidgetChooser()
            else BasicText(stringResource(R.string.widget_plus), Modifier.clickable(interactionSource = null, indication = null) { choosingWidget = true }.padding(vertical = 8.dp), style = SmallText)
            return
        }
        val pager = rememberPagerState { pages.size }
        val scope = rememberCoroutineScope()
        SideEffect {
            pageBy = { d -> scope.launch { pager.animateScrollToPage((pager.currentPage + d).coerceIn(0, pages.lastIndex)) } }
        }
        Column {
            // ponytail: fixed page height; tall widgets get clipped — make it per-widget (info.minHeight) if that bites
            HorizontalPager(pager, Modifier.fillMaxWidth().height(200.dp), pageSpacing = 24.dp, key = { pages[it] }) { WidgetPage(pages[it]) }
            // page dots
            if (pages.size > 1) Row(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(pages.size) { i ->
                    Box(Modifier.size(5.dp).background(if (i == pager.currentPage) Accent else Dim, CircleShape))
                }
            }
            when {
                choosingWidget -> WidgetChooser()
                widgetMenu != null -> Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                    val page = widgetMenu!!
                    MenuItem(stringResource(R.string.remove)) { removePage(page) }
                    MenuItem(stringResource(R.string.add_widget)) { choosingWidget = true }
                }
            }
        }
    }

    private var hidden by mutableStateOf(emptySet<String>())
    private var recents by mutableStateOf(emptyList<App>())
    private var recentMenu by mutableStateOf<String?>(null) // recent app id whose long-press menu is open

    // Clearing works for both sources: the launcher's own history is edited, and for usage data
    // we remember "ignore uses before this moment" (whole row, or per app) since system history can't be deleted.
    private fun dismissRecent(app: App) {
        val history = prefs.getString("recent", "")!!.split("\n").filter { it.isNotEmpty() && it != app.id }
        prefs.edit().putString("recent", history.joinToString("\n")).putLong("rd:${app.pkg}", System.currentTimeMillis()).apply()
        loadRecents()
    }

    private fun clearRecents() {
        prefs.edit().putString("recent", "").putLong("recentClearedAt", System.currentTimeMillis()).apply()
        loadRecents()
    }

    private fun toggle(set: Set<String>, app: App, pref: String) =
        (if (app.id in set) set - app.id else set + app.id).also { prefs.edit().putStringSet(pref, it).apply() }

    private fun saveFavorites(list: List<String>) {
        favorites = list
        prefs.edit().putString("favOrder", list.joinToString("\n")).apply()
    }

    private fun toggleFavorite(app: App) = saveFavorites(if (app.id in favorites) favorites - app.id else favorites + app.id)

    /** Chats for the home message card. A favorite's chat shows in its own row instead (when previews are on). */
    private val cardMessages: List<Message> get() {
        val all = NotificationDots.messages.value
        if (!Look.showPreviews) return all
        val fav = favorites.map { it.substringBefore('/') }.toSet()
        return all.filter { it.pkg !in fav }
    }
    private var expanded by mutableStateOf<String?>(null) // notification key opened as a card in its app's row
    private var expandFocus = false                          // opened by swiping right: focus the reply field

    private fun resetView() { if (moving) { moving = false; saveFavorites(favorites) }; openFolder = null; renaming = null; expanded = null; letter = null; query = null; category = null; menuFor = null; widgetMenu = null; choosingWidget = false; recentMenu = null }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        Look.load(this)
        launcherApps.registerCallback(packageWatcher)
        audioManager.registerAudioDeviceCallback(headphoneWatcher, null)
        runCatching { cameraManager.registerTorchCallback(torchCallback, null) }
        applyWindowBackground()
        if (Look.background == Look.BG_PHOTO) lifecycleScope.launch {
            bgImage = withContext(Dispatchers.IO) { BitmapFactory.decodeFile(bgFile.path)?.also { Look.photoAccent = photoAccent(it) }?.asImageBitmap() }
        }
        setContent {
            LaunchedEffect(Look.hideStatusBar) { applyStatusBar() }
            LaunchedEffect(settingsOpen) { if (settingsOpen) resetView() } // the clean home view shows behind the settings sheet
            BackHandler { // home screen never exits
                when {
                    settingsOpen -> settingsOpen = false
                    menuFor != null -> menuFor = null
                    moving -> { moving = false; saveFavorites(favorites) }
                    else -> resetView()
                }
            }
            val visible = apps.filter { it.id !in hidden }
            val q = query
            val cats = remember(apps, hidden, catTick) { visible.groupBy { categoryOf(it) } }
            val listed = when {
                q != null -> if (q.isBlank()) category?.let { cats[it] }.orEmpty() else fold(q.trim()).let { f -> apps.filter { fold(it.label).contains(f, ignoreCase = true) } }
                letter == STAR -> favAppIds().mapNotNull { id -> apps.find { it.id == id } }
                letter == MORE -> visible.sortedByDescending { it.installed }.take(8) // newest installs
                else -> visible.filter { it.letter == letter }
            }
            val clean = letter == null && q == null
            val picking = letter != null && q == null // a bar entry chosen: clock out of the way, its apps centered
            // typing a reply (keyboard up, not searching): the clock steps aside so the notification and its field stay in view
            @OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
            val replying = q == null && WindowInsets.isImeVisible
            // ★ (favorites) heads the bar when there are any
            val barLetters = (if (favorites.isNotEmpty()) listOf(STAR) else emptyList()) + visible.map { it.letter }.distinct() + MORE
            // Layers: theme color, or photo / system wallpaper with a theme-colored veil so text stays readable
            Box(Modifier.fillMaxSize().then(when (Look.background) {
                Look.BG_NONE -> Modifier.background(Bg)
                Look.BG_GRADIENT -> Modifier.background(gradientBrush())
                else -> Modifier
            })) {
            if (Look.background == Look.BG_PHOTO) bgImage?.let {
                Image(it, null, Modifier.fillMaxSize().blur(Look.blur.dp, androidx.compose.ui.draw.BlurredEdgeTreatment.Rectangle), contentScale = ContentScale.Crop, colorFilter = if (Look.gray) Grayscale else null)
            }
            if (Look.veiled && (Look.dim > 0 || Look.veilSide)) Box(Modifier.fillMaxSize().background(veilBrush(Bg)))
            if (Look.background == Look.BG_GRADIENT && Look.gradDim > 0) Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = Look.gradDim / 100f)))
            // scrubbing the letter bar: the background sinks back so the arc and the list stand out
            val scrim by animateFloatAsState(if (scrubbing) 0.6f else 0f, tween(220), label = "scrim")
            if (scrim > 0f) Box(Modifier.fillMaxSize().background(Bg.copy(alpha = scrim)))
            // system wallpaper: the window blurs what's behind it (Android 12+, when the phone allows cross-window blur)
            LaunchedEffect(Look.background, Look.blur) { applyWindowBlur() }
            // icon pack: read its map off the main thread, then redraw the icons
            LaunchedEffect(Look.iconPack) { withContext(Dispatchers.IO) { IconPacks.load(this@MainActivity, Look.iconPack) }; iconTick++ }
            // search suggestions (settings → home), a moment after typing stops
            LaunchedEffect(q) {
                suggestions = emptyList()
                val t = q?.trim().orEmpty()
                if (Look.webSuggest && t.length >= 2) { delay(250); suggestions = withContext(Dispatchers.IO) { fetchSuggestions(t) } }
            }
            if (!Look.onboarded) Onboarding(
                resumeTick = resumes,
                onRequest = { askAny.launch(it) },
                onMakeHome = { i -> runCatching { askHome.launch(i) }.onFailure { safeStart(Intent(Settings.ACTION_HOME_SETTINGS)) } },
                onDone = { Look.onboarded = true; Look.save() },
            ) else {
            // the home is always drawn; settings slide up over it as a sheet, so each change shows behind it right away
            // Pieces shared by the portrait (one column) and landscape (two panes) layouts
            val listPane: @Composable (Modifier) -> Unit = { m ->
                    Box(m) {
                        run {
                            if (clean) Column {
                                // widgets (optional) under the clock, then the favorites
                                if (Look.showWidgets) WidgetArea()
                                val favState = rememberLazyListState()
                                // replying from a favorite's row: bring that row to the top of what's left above the keyboard
                                LaunchedEffect(replying) {
                                    if (replying) favorites.indexOfFirst { id -> NotificationDots.previews.value[id.substringBefore('/')]?.key == expanded }
                                        .takeIf { it >= 0 }?.let { favState.animateScrollToItem(it) }
                                }
                                FavoriteList(favState)
                            }
                            else key(letter, q == null) { // fresh scroll position per letter / search
                                val listState = rememberLazyListState()
                                // a chosen letter: always starts at the same height (~28% down), long lists scroll inside ~60% of the screen
                                val screenH = LocalConfiguration.current.screenHeightDp
                                val band = (screenH * 0.6f).dp
                                val sectionLabel: @Composable (Int) -> Unit = { res ->
                                    BasicText(stringResource(res), Modifier.padding(top = 20.dp, bottom = 6.dp), style = SmallText.copy(fontSize = 12.sp))
                                }
                                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopStart) {
                                LazyColumn(
                                    (if (picking) Modifier.padding(top = (screenH * 0.28f).dp).fillMaxWidth().heightIn(max = band) else Modifier.fillMaxSize()).fadeEdges(listState), listState,
                                ) {
                                    // ○ (last bar entry): launcher settings, then recently opened and recently installed apps
                                    if (letter == MORE) item(key = "more") {
                                        Column {
                                            Row(
                                                Modifier.fillMaxWidth().clickable(interactionSource = null, indication = null) { settingsOpen = true }.padding(vertical = 9.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(18.dp),
                                            ) {
                                                Box(Modifier.size(30.dp), contentAlignment = Alignment.Center) { MoreIcon(Fg, Modifier.size(14.dp)) }
                                                BasicText(stringResource(R.string.more_settings), style = RowText)
                                            }
                                            if (recentAll.isNotEmpty()) sectionLabel(R.string.more_opened)
                                        }
                                    }
                                    if (letter == MORE) {
                                        items(recentAll, key = { "o:" + it.id }) { AppRow(it) }
                                        item(key = "installedLabel") { sectionLabel(R.string.more_installed) }
                                        items(listed, key = { "i:" + it.id }) { AppRow(it) }
                                    } else {
                                        // empty search: the categories found among the apps; tap one to list its apps
                                        if (q != null && q.isBlank()) item(key = "cats") {
                                            val keyboard = androidx.compose.ui.platform.LocalSoftwareKeyboardController.current // a tap hides it: room for the list
                                            FlowRow(Modifier.padding(bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                                                Category.entries.filter { !cats[it].isNullOrEmpty() }.forEach { c ->
                                                    BasicText(
                                                        stringResource(c.label),
                                                        Modifier.clickable(interactionSource = null, indication = null) { category = if (category == c) null else c; menuFor = null; keyboard?.hide() }.padding(vertical = 6.dp),
                                                        style = SmallText.copy(color = if (category == c) Fg else Dim, fontSize = 15.sp),
                                                    )
                                                }
                                            }
                                        }
                                        items(listed, key = { it.id }) { AppRow(it) }
                                    }
                                    // nothing installed by that name, or not what you meant: the web
                                    if (q != null && q.isNotBlank()) item(key = "web") {
                                        BasicText(
                                            stringResource(R.string.web_search, q.trim()),
                                            Modifier.fillMaxWidth().clickable(interactionSource = null, indication = null) { webSearch(q) }.padding(vertical = 12.dp),
                                            style = RowText.copy(color = Dim), maxLines = 1, overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    if (q != null) items(suggestions, key = { "s:$it" }) { sug ->
                                        BasicText(
                                            "⌕  $sug",
                                            Modifier.fillMaxWidth().clickable(interactionSource = null, indication = null) { webSearch(sug) }.padding(vertical = 9.dp),
                                            style = SmallText.copy(fontSize = 17.sp), maxLines = 1, overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                                }
                            }
                        }
                    }
            }
            val recentsRow: @Composable () -> Unit = {
                    if (clean) MiniPlayer(Modifier.padding(top = 12.dp, end = 24.dp))
                    // headphones in: your music apps, one tap away
                    val music = if (clean && headphones && Look.musicOnHeadphones) remember(apps, hidden, resumes) { musicApps() } else emptyList()
                    AnimatedVisibility(music.isNotEmpty(), enter = expandVertically(tween(220)) + fadeIn(tween(220)), exit = shrinkVertically(tween(180)) + fadeOut(tween(150))) {
                        Column(Modifier.padding(top = 12.dp)) {
                            BasicText(stringResource(R.string.music_headphones), style = SmallText.copy(fontSize = 12.sp))
                            Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                                music.forEach { app ->
                                    Image(iconOf(app, Fg.toArgb(), Accent.toArgb()), app.label, Modifier.size(34.dp).clickable(interactionSource = null, indication = null) { open(app) }, colorFilter = IconFilter)
                                }
                            }
                        }
                    }
                    // Recent apps: small, dimmer icons so they read apart from favorites; only on the clean home view
                    if (clean && Look.showRecents && recents.isNotEmpty()) Column(Modifier.padding(top = 12.dp)) {
                        BasicText(stringResource(R.string.recents), style = SmallText.copy(fontSize = 12.sp))
                        Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                            val haptics = LocalHapticFeedback.current
                            recents.forEach { app ->
                                Image(
                                    iconOf(app, Fg.toArgb(), Accent.toArgb()), app.label,
                                    Modifier.size(34.dp).combinedClickable(
                                        interactionSource = null, indication = null,
                                        onLongClick = { haptics.performHapticFeedback(HapticFeedbackType.LongPress); recentMenu = app.id },
                                    ) { open(app) },
                                    alpha = if (recentMenu == app.id) 1f else 0.6f, colorFilter = IconFilter,
                                )
                            }
                        }
                        // long-press menu: drop this one, or wipe the row
                        recents.firstOrNull { it.id == recentMenu }?.let { app ->
                            Row(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                                MenuItem(stringResource(R.string.remove)) { dismissRecent(app) }
                                MenuItem(stringResource(R.string.clear_all)) { clearRecents() }
                            }
                        }
                    }
            }
            val bottomBar: @Composable () -> Unit = {
                    if (Look.barBottom) Box(Modifier.padding(top = 12.dp, end = 20.dp)) {
                        LetterBar(barLetters, letter, horizontal = true, onTouch = { scrubbing = it }) { letter = it; query = null; menuFor = null }
                    }
            }
            val messageCard: @Composable () -> Unit = {
                    // newest chat notification, answerable in place; only on the clean home view
                    val msgs = cardMessages
                    // appears: room opens, card drops in and settles; a newer chat pushes the old card up and out
                    AnimatedVisibility(
                        clean && Look.showMessages && msgs.isNotEmpty(),
                        enter = expandVertically(tween(320, easing = FastOutSlowInEasing)) + fadeIn(tween(260, delayMillis = 80)) +
                            slideInVertically(spring(Spring.DampingRatioLowBouncy, Spring.StiffnessMediumLow)) { -it / 5 } +
                            scaleIn(tween(320, easing = FastOutSlowInEasing), initialScale = 0.94f),
                        exit = fadeOut(tween(160)) + scaleOut(tween(200), targetScale = 0.96f) + shrinkVertically(tween(240, delayMillis = 60)),
                    ) {
                        AnimatedContent(
                            msgs.firstOrNull(), contentKey = { it?.key },
                            transitionSpec = {
                                (fadeIn(tween(240, delayMillis = 60)) + slideInVertically(tween(300, easing = FastOutSlowInEasing)) { it / 4 }) togetherWith
                                    (fadeOut(tween(150)) + slideOutVertically(tween(200)) { -it / 4 }) using SizeTransform(clip = false)
                            },
                            label = "msg",
                        ) { m ->
                            if (m != null) {
                                val app = apps.firstOrNull { it.pkg == m.pkg }
                                MessageCard(m, msgs.size - 1, app?.let { iconOf(it, Fg.toArgb(), Accent.toArgb()) }, app?.label ?: m.pkg, onMore = ::expandNotifications, modifier = Modifier.padding(end = 28.dp, bottom = 16.dp))
                            }
                        }
                    }
            }
            val homeGesturesMod = if (clean) Modifier.pointerInput(Unit) { homeGestures() }.then(homeMotion) else Modifier // input outside the moving layer
            // two panes in landscape, and on any screen 600 dp+ wide (unfolded Fold, tablets)
            val cfg = LocalConfiguration.current
            val wide = cfg.screenWidthDp > cfg.screenHeightDp || cfg.screenWidthDp >= 600
            val roomy = wide && cfg.screenHeightDp >= 600 // tall enough for the message card under the clock
            Row(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
                if (Look.barLeft && !Look.barBottom) LetterBar(barLetters, letter, left = true, onTouch = { scrubbing = it }) { letter = it; query = null; menuFor = null }
                val side = if (Look.barLeft && !Look.barBottom) Modifier.padding(start = 8.dp, end = 20.dp) else Modifier.padding(start = 36.dp)
                if (!wide) Column(Modifier.weight(1f).then(homeGesturesMod).then(side).padding(top = if (picking) 0.dp else if (replying) 12.dp else 40.dp + Look.clockTop.dp)) {
                    if (!picking && !replying) Clock()
                    if (q != null) SearchField(q) { listed.firstOrNull()?.let(::open) ?: webSearch(q) }
                    messageCard()
                    listPane(Modifier.weight(1f))
                    recentsRow()
                    bottomBar()
                    Spacer(Modifier.height(28.dp))
                } else Row(Modifier.weight(1f).then(homeGesturesMod).then(side).padding(top = if (roomy) 40.dp + Look.clockTop.dp else 20.dp)) {
                    // wide: clock (and, when tall, the message card) and recents on the left; widgets / list / search on the right
                    Column(Modifier.weight(1f).fillMaxHeight()) {
                        // phone landscape caps the clock (short screen); Fold / tablet use the chosen size
                        if (roomy) Clock(bottomGap = 32.dp) else Clock(bottomGap = 12.dp, maxSp = 88f)
                        if (roomy) messageCard()
                        Spacer(Modifier.weight(1f))
                        recentsRow()
                        bottomBar()
                        Spacer(Modifier.height(20.dp))
                    }
                    Column(Modifier.weight(1.3f).fillMaxHeight().padding(start = 24.dp, top = 12.dp)) {
                        if (q != null) SearchField(q) { listed.firstOrNull()?.let(::open) ?: webSearch(q) }
                        if (!roomy) messageCard()
                        listPane(Modifier.weight(1f))
                    }
                }
                if (!Look.barBottom && !Look.barLeft) LetterBar(barLetters, letter, onTouch = { scrubbing = it }) { letter = it; query = null; menuFor = null }
            }
            // long-press on an app: its menu slides up as a sheet, like settings (kept while it slides away)
            val menuApp = apps.find { it.id == menuFor }
            val shownMenuApp = remember { mutableStateOf<App?>(null) }.apply { if (menuApp != null) value = menuApp }
            MenuSheet(menuApp != null, onClose = { menuFor = null }) { shownMenuApp.value?.let { AppMenu(it) } }
            SettingsScreen(
                open = settingsOpen,
                onPickPhoto = { pickPhoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                onBackgroundChanged = ::applyWindowBackground,
                onThemeApplied = { photo ->
                    applyWindowBackground()
                    if (photo) lifecycleScope.launch {
                        bgImage = withContext(Dispatchers.IO) { BitmapFactory.decodeFile(bgFile.path)?.also { Look.photoAccent = photoAccent(it) }?.asImageBitmap() }
                    }
                },
                apps = apps,
                resumeTick = resumes,
                onClose = { settingsOpen = false },
            )
            } // home + settings sheet
            } // layers
        }
    }

    // App list is (re)built only on start and when a package is installed / updated / removed —
    // not on every Home press (loading ~150 labels each time was the main per-resume cost).
    private var appsDirty = true
    private val launcherApps by lazy { getSystemService(android.content.pm.LauncherApps::class.java) }
    private val packageWatcher = object : android.content.pm.LauncherApps.Callback() {
        private fun changed(vararg pkgs: String) {
            pkgs.forEach { pkg -> iconCache.keys.removeAll { it.substringAfterLast(':').startsWith("$pkg/") } } // new icon after an update
            appsDirty = true
            if (lifecycle.currentState.isAtLeast(androidx.lifecycle.Lifecycle.State.RESUMED)) { reloadApps(); loadRecents() }
        }
        override fun onPackageAdded(packageName: String, user: android.os.UserHandle) = changed(packageName)
        override fun onPackageRemoved(packageName: String, user: android.os.UserHandle) = changed(packageName)
        override fun onPackageChanged(packageName: String, user: android.os.UserHandle) = changed(packageName)
        override fun onPackagesAvailable(packageNames: Array<out String>, user: android.os.UserHandle, replacing: Boolean) = changed(*packageNames)
        override fun onPackagesUnavailable(packageNames: Array<out String>, user: android.os.UserHandle, replacing: Boolean) = changed(*packageNames)
    }

    private val userManager by lazy { getSystemService(android.os.UserManager::class.java) }
    private var profileKey = "" // profiles and their paused/locked state when the list was built

    private fun currentProfileKey() = runCatching {
        launcherApps.profiles.joinToString { "${userManager.getSerialNumberForUser(it)}:${userManager.isQuietModeEnabled(it)}" }
    }.getOrDefault("")

    // Every profile the launcher may show: the phone's own, work, Private space (when unlocked), Samsung's dual apps.
    // A paused work profile or a locked Private space shows nothing. Renamed apps take their "name:<id>" label.
    // --- Headphones: music apps show up on the home view while they're connected (settings → home)
    private var headphones by mutableStateOf(false)
    private val audioManager by lazy { getSystemService(android.media.AudioManager::class.java) }
    private val headphoneWatcher = object : android.media.AudioDeviceCallback() {
        private fun check() {
            val kinds = setOf(
                android.media.AudioDeviceInfo.TYPE_WIRED_HEADSET, android.media.AudioDeviceInfo.TYPE_WIRED_HEADPHONES,
                android.media.AudioDeviceInfo.TYPE_BLUETOOTH_A2DP, android.media.AudioDeviceInfo.TYPE_USB_HEADSET,
            ) + (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) setOf(android.media.AudioDeviceInfo.TYPE_BLE_HEADSET, android.media.AudioDeviceInfo.TYPE_BLE_SPEAKER) else emptySet())
            headphones = audioManager.getDevices(android.media.AudioManager.GET_DEVICES_OUTPUTS).any { it.type in kinds }
        }
        override fun onAudioDevicesAdded(added: Array<out android.media.AudioDeviceInfo>) = check()
        override fun onAudioDevicesRemoved(removed: Array<out android.media.AudioDeviceInfo>) = check()
    }

    /** Music apps (Play Store "audio" category), the last one that played first. */
    /** The owner's pick from the app menu ("cat:<pkg>", "-" = none), else Android's category or the built-in list. */
    private fun categoryOf(app: App): Category? =
        prefs.getString("cat:${app.pkg}", null)?.let { Category.of(it) } ?: if (prefs.contains("cat:${app.pkg}")) null else Category.detect(app.pkg, app.sysCat)

    private fun musicApps(): List<App> {
        val last = prefs.getString("lastPlayer", null)
        return apps.filter { it.user == null && it.id !in hidden && (it.audio || it.pkg == last) }
            .sortedByDescending { it.pkg == last }.distinctBy { it.pkg }.take(5)
    }

    // Only the very first build blocks (nothing to show yet). After that the labels load off the main thread:
    // after Play Store updates, rebuilding them inside onResume held the Home press for ~1.5 s.
    private var appsJob: kotlinx.coroutines.Job? = null
    private fun reloadApps() {
        appsDirty = false
        profileKey = currentProfileKey()
        if (apps.isEmpty()) { apps = buildApps(); return }
        appsJob?.cancel()
        appsJob = lifecycleScope.launch { apps = withContext(Dispatchers.Default) { buildApps() }; loadRecents() }
    }

    private fun buildApps(): List<App> {
        val me = android.os.Process.myUserHandle()
        return launcherApps.profiles.flatMap { user ->
            val other = user != me
            if (other && runCatching { userManager.isQuietModeEnabled(user) }.getOrDefault(false)) return@flatMap emptyList()
            val serial = if (other) userManager.getSerialNumberForUser(user) else 0L
            runCatching { launcherApps.getActivityList(null, user) }.getOrDefault(emptyList())
                .filter { other || it.componentName.packageName != packageName }
                .map { info ->
                    val app = App(info.label.toString(), info.componentName.packageName, info.componentName.className, info.firstInstallTime, user.takeIf { other }, serial,
                        audio = info.applicationInfo.category == android.content.pm.ApplicationInfo.CATEGORY_AUDIO, sysCat = info.applicationInfo.category)
                    prefs.getString("name:${app.id}", null)?.let { app.copy(label = it) } ?: app
                }
        }.sortedBy { fold(it.label).lowercase() }
    }

    /** Favorites plus the apps inside their folders. */
    private fun favAppIds() = favorites.flatMap { id -> if (id.startsWith(FOLDER)) folders[id.removePrefix(FOLDER)]?.apps.orEmpty() else listOf(id) }

    private fun loadFolders() {
        folders = runCatching {
            val o = org.json.JSONObject(prefs.getString("folders", "{}")!!)
            o.keys().asSequence().associateWith { k ->
                o.getJSONObject(k).let { f -> Folder(f.getString("name"), f.getJSONArray("apps").let { a -> (0 until a.length()).map(a::getString) }) }
            }
        }.getOrDefault(emptyMap())
    }

    /** Stores [fs] and [fav]; folders left empty disappear from both. */
    private fun saveFolders(fs: Map<String, Folder>, fav: List<String> = favorites) {
        val empty = fs.filterValues { it.apps.isEmpty() }.keys
        folders = fs - empty
        val o = org.json.JSONObject()
        folders.forEach { (k, f) -> o.put(k, org.json.JSONObject().put("name", f.name).put("apps", org.json.JSONArray(f.apps))) }
        prefs.edit().putString("folders", o.toString()).apply()
        saveFavorites(fav.filterNot { it.startsWith(FOLDER) && it.removePrefix(FOLDER) in empty })
    }

    private fun folderOf(appId: String) = folders.entries.firstOrNull { appId in it.value.apps }?.key

    /** Moves an app into folder [target] (null = a new folder that takes the app's place in the favorites). */
    private fun moveToFolder(appId: String, target: String?) {
        val from = folderOf(appId)
        var fs = folders.mapValues { (k, f) -> if (k == from) f.copy(apps = f.apps - appId) else f }
        var fav = favorites
        if (target == null) {
            val fid = "f${System.currentTimeMillis()}"
            val at = fav.indexOf(appId).takeIf { it >= 0 } ?: fav.size
            fav = fav.toMutableList().apply { add(at, FOLDER + fid) }
            fs = fs + (fid to Folder(getString(R.string.folder_default), listOf(appId)))
        } else fs[target]?.let { fs = fs + (target to it.copy(apps = it.apps + appId)) }
        saveFolders(fs, fav - appId)
    }

    /** Back to the favorites, right after its folder. */
    private fun takeOutOfFolder(appId: String) {
        val from = folderOf(appId) ?: return
        val at = favorites.indexOf(FOLDER + from) + 1
        saveFolders(folders.mapValues { (k, f) -> if (k == from) f.copy(apps = f.apps - appId) else f },
            favorites.toMutableList().apply { add(at.coerceIn(0, size), appId) })
    }

    /** Folder gone; its apps take its place in the favorites. */
    private fun ungroup(fid: String) {
        val f = folders[fid] ?: return
        val fav = favorites.flatMap { if (it == FOLDER + fid) f.apps else listOf(it) }
        saveFolders(folders.mapValues { (k, v) -> if (k == fid) v.copy(apps = emptyList()) else v }, fav)
    }

    /** Custom name; blank restores the app's own. Folders: "folder:<id>". */
    private fun setName(id: String, name: String) {
        renaming = null
        if (id.startsWith(FOLDER)) {
            val fid = id.removePrefix(FOLDER)
            folders[fid]?.let { saveFolders(folders + (fid to it.copy(name = name.trim().ifEmpty { getString(R.string.folder_default) }))) }
            return
        }
        prefs.edit().apply { if (name.isBlank()) remove("name:$id") else putString("name:$id", name.trim()) }.apply()
        reloadApps()
    }

    private fun iconFile(app: App) = File(filesDir, "icons/" + app.id.replace(Regex("[^A-Za-z0-9._@-]"), "_") + ".png")

    /** A photo from the gallery becomes the app's icon: center square, 192 px, kept in filesDir/icons. */
    private fun saveIcon(app: App, uri: Uri) {
        lifecycleScope.launch {
            withContext(Dispatchers.IO) {
                runCatching {
                    val o = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, o) }
                    o.inSampleSize = maxOf(1, minOf(o.outWidth, o.outHeight) / 384); o.inJustDecodeBounds = false
                    val src = contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, o) } ?: return@runCatching
                    val side = minOf(src.width, src.height)
                    val sq = Bitmap.createScaledBitmap(Bitmap.createBitmap(src, (src.width - side) / 2, (src.height - side) / 2, side, side), 192, 192, true)
                    iconFile(app).apply { parentFile?.mkdirs() }.outputStream().use { sq.compress(Bitmap.CompressFormat.PNG, 100, it) }
                }
            }
            iconTick++
        }
    }

    private fun webSearch(q: String) {
        if (q.isBlank()) return
        val ok = runCatching { startActivity(Intent(Intent.ACTION_WEB_SEARCH).putExtra(android.app.SearchManager.QUERY, q.trim()).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }.isSuccess
        if (!ok) safeStart(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=" + Uri.encode(q.trim()))))
    }

    override fun onDestroy() {
        runCatching { launcherApps.unregisterCallback(packageWatcher) }
        runCatching { audioManager.unregisterAudioDeviceCallback(headphoneWatcher) }
        super.onDestroy()
    }

    /** Status bar (time, battery, wifi) hidden by choice; swiping from the top edge shows it briefly. */
    private fun applyStatusBar() = WindowCompat.getInsetsController(window, window.decorView).run {
        systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        if (Look.hideStatusBar) hide(WindowInsetsCompat.Type.statusBars()) else show(WindowInsetsCompat.Type.statusBars())
    }

    override fun onResume() {
        super.onResume()
        resetView() // pressing Home always lands on the clean clock view
        applyStatusBar()
        hidden = prefs.getStringSet("hidden", emptySet())!!.toSet()
        if (appsDirty || currentProfileKey() != profileKey) reloadApps() // also when work apps are paused / Private space locks
        loadFolders()
        // Ordered list; first run migrates the old unordered set alphabetically
        favorites = prefs.getString("favOrder", null)?.split("\n")?.filter { it.isNotEmpty() }
            ?: prefs.getStringSet("favorites", emptySet())!!.sortedBy { id -> apps.find { it.id == id }?.label?.lowercase() ?: id }
        // Ordered pages; first run migrates the old "widgets" list. Drop system widgets whose app was uninstalled.
        pages = (prefs.getString("pages", null)?.split(",")
            ?: prefs.getString("widgets", "")!!.split(",").filter { it.isNotEmpty() }.map { "w:$it" })
            .filter { it.isNotEmpty() }
            .filter { p -> NativeWidget.of(p) != null || p.removePrefix("w:").toIntOrNull()?.let { widgetManager.getAppWidgetInfo(it) } != null }
        refreshWeather()
        loadRecents()
        resumes++
    }

    // Clean home view: swipe down → notifications, swipe up → search, double tap → lock
    // Each gesture runs whatever action is chosen for it in settings (Look.gestures)
    // The home content follows the finger a little (rubber band) and springs back; double tap gives a small press.
    private val pull = Animatable(Offset.Zero, Offset.VectorConverter)
    private val pulse = Animatable(1f)
    private val homeMotion = Modifier.graphicsLayer {
        translationX = pull.value.x; translationY = pull.value.y
        scaleX = pulse.value; scaleY = pulse.value
    }

    private suspend fun PointerInputScope.homeGestures() = coroutineScope {
        val threshold = 80.dp.toPx()
        val maxPull = 44.dp.toPx()
        fun rubber(d: Float) = maxPull * kotlin.math.tanh(d / (maxPull * 2.5f))
        // only directions that do something move the content
        fun follow(dx: Float, dy: Float) {
            val g = if (dx != 0f) (if (dx > 0) "right" else "left") else (if (dy > 0) "down" else "up")
            if ((Look.gestures[g] ?: "none") == "none") return
            launch { pull.snapTo(Offset(rubber(dx), rubber(dy))) }
        }
        fun release() { launch { pull.animateTo(Offset.Zero, spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMediumLow)) } }
        fun fire(g: String) { window.decorView.performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY); runGesture(g) }
        launch {
            detectTapGestures(onDoubleTap = {
                if ((Look.gestures["double"] ?: "none") != "none") launch { pulse.animateTo(0.97f, tween(70)); pulse.animateTo(1f, spring(dampingRatio = 0.5f)) }
                runGesture("double")
            })
        }
        launch {
            var dragged = 0f
            var fired = false
            detectHorizontalDragGestures(onDragStart = { dragged = 0f; fired = false }, onDragEnd = ::release, onDragCancel = ::release) { change, dx ->
                dragged += dx
                follow(dragged, 0f)
                if (fired) return@detectHorizontalDragGestures
                if (dragged > threshold) { fired = true; change.consume(); fire("right") }
                if (dragged < -threshold) { fired = true; change.consume(); fire("left") }
            }
        }
        var dragged = 0f
        var fired = false
        detectVerticalDragGestures(onDragStart = { dragged = 0f; fired = false }, onDragEnd = ::release, onDragCancel = ::release) { change, dy ->
            dragged += dy
            follow(0f, dragged)
            if (fired) return@detectVerticalDragGestures
            if (dragged > threshold) { fired = true; change.consume(); fire("down") }
            if (dragged < -threshold) { fired = true; change.consume(); fire("up") }
        }
    }

    private fun runGesture(gesture: String) {
        val action = Look.gestures[gesture] ?: return
        when {
            action == "lock" -> lockScreen()
            action == "notifications" -> expandNotifications()
            action == "search" -> query = ""
            action == "camera" -> safeStart(Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA))
            action == "torch" -> toggleTorch()
            action.startsWith("app:") -> apps.find { it.id == action.removePrefix("app:") }?.let(::open)
        }
    }

    // Flashlight: CameraManager needs no permission for the torch; the callback tracks its real state
    private val cameraManager by lazy { getSystemService(CameraManager::class.java) }
    private val torchId by lazy {
        runCatching { cameraManager.cameraIdList.firstOrNull { cameraManager.getCameraCharacteristics(it).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true } }.getOrNull()
    }
    private var torchOn = false
    private val torchCallback = object : CameraManager.TorchCallback() {
        override fun onTorchModeChanged(cameraId: String, enabled: Boolean) { if (cameraId == torchId) torchOn = enabled }
    }
    private fun toggleTorch() { torchId?.let { runCatching { cameraManager.setTorchMode(it, !torchOn) } } }

    @Composable
    private fun SearchField(q: String, onGo: () -> Unit) {
        val focus = remember { FocusRequester() }
        LaunchedEffect(Unit) { focus.requestFocus() } // opens the keyboard
        BasicTextField(
            q, { query = it; menuFor = null },
            Modifier.fillMaxWidth().padding(bottom = 16.dp).focusRequester(focus),
            textStyle = RowText,
            cursorBrush = SolidColor(Fg),
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
            keyboardActions = KeyboardActions(onGo = { onGo() }),
            decorationBox = { inner ->
                Box { if (q.isEmpty()) BasicText(stringResource(R.string.search), style = RowText.copy(color = Dim)); inner() }
            },
        )
    }

    // Tap opens; long-press shows: favorito · info · ocultar · desinstalar
    @Composable
    private fun AppRow(app: App) {
        val haptics = LocalHapticFeedback.current
        val dot = app.pkg in NotificationDots.packages.value
        // newest notification under the name (not the one the message card already shows on the clean home view)
        val cardKey = if (Look.showMessages && letter == null && query == null) cardMessages.firstOrNull()?.key else null
        val preview = if (Look.showPreviews) NotificationDots.previews.value[app.pkg]?.takeUnless { it.key == cardKey } else null
        val isHidden = app.id in hidden
        val press = remember { MutableInteractionSource() }
        val pressed by press.collectIsPressedAsState()
        val pressAlpha by animateFloatAsState(if (pressed) 0.45f else 1f, tween(120), label = "press")
        Column {
            // tapped (or swiped right): the row opens into the whole notification — conversation and reply field
            AnimatedContent(
                preview != null && expanded == preview.key,
                transitionSpec = { fadeIn(tween(220, delayMillis = 60)) togetherWith fadeOut(tween(120)) using SizeTransform(clip = false) },
                label = "notifCard",
            ) { open -> if (open && preview != null) NotificationCard(
                preview, app.label, iconOf(app, Fg.toArgb(), Accent.toArgb()), ago(preview.time), focusReply = expandFocus,
                onOpen = { openPreview(app, preview) },
                onDismiss = { NotificationDots.dismiss(preview.key); expanded = null },
                modifier = Modifier.padding(vertical = 6.dp).padding(end = 12.dp)
                    .swipeActions(preview.key, onLeft = { NotificationDots.dismiss(preview.key); expanded = null }, onRight = null),
            ) else Row(
                Modifier.fillMaxWidth()
                    // with a notification: swipe left dismisses all of the app's, swipe right opens it to reply; without: swipe right shows the menu
                    .then(if (preview == null) Modifier.swipeActions(app.id, onLeft = null, onRight = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress); menuFor = app.id
                    }) else Modifier.swipeActions(
                        preview.key, onLeft = { NotificationDots.dismissAll(app.pkg) }, // all of the app's, not just the newest
                        onRight = { expandFocus = preview.reply != null; expanded = preview.key },
                    ))
                    .graphicsLayer { alpha = pressAlpha }
                    .combinedClickable(
                        interactionSource = press, indication = null,
                        onLongClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            menuFor = if (menuFor == app.id) null else app.id
                        },
                    ) { if (preview == null) open(app) else { expandFocus = false; expanded = preview.key } }
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                if (Look.iconStyle != Look.ICON_NONE) Image(
                    iconOf(app, Fg.toArgb(), Accent.toArgb()), null, Modifier.size(if (Look.iconStyle == Look.ICON_COLOR || Look.iconStyle == Look.ICON_THEMED && Look.iconShape != Look.SHAPE_SYSTEM) 38.dp else 30.dp),
                    alpha = if (isHidden) 0.4f else if (Look.iconStyle == Look.ICON_GRAY) 0.8f else 1f, colorFilter = IconFilter,
                )
                val name = app.label.lowercase().replaceFirstChar { it.uppercase() }
                if (renaming == app.id) NameField(app.label, Modifier.weight(1f)) { setName(app.id, it) }
                else if (preview == null) BasicText(name + if (dot) "  •" else "", style = if (isHidden) RowText.copy(color = Dim) else RowText)
                else {
                    // name · age, then title and two lines of text, like a notification but in the row
                    Column(Modifier.weight(1f)) {
                        BasicText("$name · ${ago(preview.time)}", style = RowText.copy(fontSize = Look.textSp.sp * 0.78f))
                        BasicText(preview.title, Modifier.padding(top = 2.dp), style = SmallText.copy(color = Fg, fontSize = 15.sp), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        if (preview.text.isNotBlank()) BasicText(preview.text, style = SmallText.copy(fontSize = 14.sp), maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                    BasicText("›", Modifier.padding(end = 12.dp), style = RowText.copy(color = Dim))
                }
            } }
        }
    }

    /** Long-press menu of [app], inside a [MenuSheet]: icon and name, the app's own shortcuts, then the options. */
    @Composable
    private fun AppMenu(app: App) = key(app.id) {
        val cardKey = if (Look.showMessages && letter == null && query == null) cardMessages.firstOrNull()?.key else null
        val preview = if (Look.showPreviews) NotificationDots.previews.value[app.pkg]?.takeUnless { it.key == cardKey } else null
        var choosingFolder by remember { mutableStateOf(false) }
        var choosingCat by remember { mutableStateOf(false) }
        // a soft rounded button; most close the sheet, the ones that open a sub-choice keep it
        @Composable
        fun Btn(label: String, on: Boolean = false, keepOpen: Boolean = false, onClick: () -> Unit) = BasicText(
            label,
            Modifier.clip(CircleShape).background(if (on) Fg.copy(alpha = 0.85f) else Fg.copy(alpha = 0.07f))
                .clickable { if (!keepOpen) menuFor = null; onClick() }.padding(horizontal = 18.dp, vertical = 10.dp),
            style = SmallText.copy(color = if (on) Bg else Fg, fontSize = 15.sp, shadow = null),
        )
        Column {
            Row(Modifier.padding(bottom = 16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Image(iconOf(app, Fg.toArgb(), Accent.toArgb()), null, Modifier.size(40.dp), colorFilter = IconFilter)
                BasicText(app.label.lowercase().replaceFirstChar { it.uppercase() }, style = RowText.copy(fontSize = 26.sp, fontWeight = FontWeight.Thin), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            // the app's own shortcuts (new chat, navigate home…), like a long-press on the stock launcher: full-width rows
            val shortcuts = remember(app.id) { shortcutsOf(app) }
            if (!choosingCat && !choosingFolder) shortcuts.forEach { sc ->
                BasicText(
                    (sc.shortLabel ?: sc.longLabel ?: "").toString().lowercase(),
                    Modifier.padding(bottom = 8.dp).fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Fg.copy(alpha = 0.07f))
                        .clickable { menuFor = null; runCatching { launcherApps.startShortcut(sc, null, null) } }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    style = SmallText.copy(color = Fg, fontSize = 15.sp, shadow = null),
                )
            }
            FlowRow(
                Modifier.padding(top = if (shortcuts.isEmpty() || choosingCat || choosingFolder) 0.dp else 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (choosingCat) {
                    // automatic (Android / built-in list), a category, or none
                    val set = remember(catTick) { prefs.getString("cat:${app.pkg}", null) }
                    val pick = { v: String? -> prefs.edit().apply { if (v == null) remove("cat:${app.pkg}") else putString("cat:${app.pkg}", v) }.apply(); catTick++ }
                    Btn("‹", keepOpen = true) { choosingCat = false }
                    Btn(stringResource(R.string.cat_auto), on = set == null) { pick(null) }
                    Category.entries.forEach { c -> Btn(stringResource(c.label), on = set == c.key) { pick(c.key) } }
                    Btn(stringResource(R.string.cat_none), on = set == "-") { pick("-") }
                } else if (choosingFolder) {
                    // where to: a new folder or one of the existing ones
                    Btn("‹", keepOpen = true) { choosingFolder = false }
                    Btn(stringResource(R.string.folder_new)) { moveToFolder(app.id, null) }
                    folders.forEach { (fid, f) -> if (app.id !in f.apps) Btn(f.name) { moveToFolder(app.id, fid) } }
                } else {
                    Btn(stringResource(if (app.id in favorites) R.string.fav_remove else R.string.fav_add)) { toggleFavorite(app) }
                    if (app.id in favorites && favorites.size > 1 && letter == null && query == null) Btn(stringResource(R.string.fav_move)) { moving = true }
                    if (preview != null) Btn(stringResource(R.string.notif_dismiss)) { NotificationDots.dismiss(preview.key) }
                    if (folderOf(app.id) != null) Btn(stringResource(R.string.folder_out)) { takeOutOfFolder(app.id) }
                    else Btn(stringResource(R.string.folder), keepOpen = true) { choosingFolder = true }
                    Btn(stringResource(R.string.tm_rename)) { renaming = app.id }
                    Btn(stringResource(R.string.category), keepOpen = true) { choosingCat = true }
                    val custom = remember(iconTick, app.id) { iconFile(app).exists() }
                    Btn(stringResource(if (custom) R.string.icon_reset else R.string.icon_pick)) {
                        if (custom) { iconFile(app).delete(); iconTick++ }
                        else { iconFor = app; pickIcon.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
                    }
                    Btn(stringResource(R.string.info)) {
                        if (app.user != null) runCatching { launcherApps.startAppDetailsActivity(ComponentName(app.pkg, app.activity), app.user, null, null) }
                        else safeStart(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${app.pkg}")))
                    }
                    Btn(stringResource(if (app.id in hidden) R.string.show else R.string.hide)) { hidden = toggle(hidden, app, "hidden") }
                    Btn(stringResource(R.string.uninstall)) {
                        safeStart(Intent(Intent.ACTION_DELETE, Uri.parse("package:${app.pkg}")).apply { app.user?.let { putExtra(Intent.EXTRA_USER, it) } })
                    }
                }
            }
        }
    }

    /** A sheet that slides up over the home view (like settings): light scrim above, tap it, pull the sheet down or press back to close. */
    @OptIn(androidx.compose.animation.ExperimentalAnimationApi::class)
    @Composable
    private fun MenuSheet(open: Boolean, onClose: () -> Unit, content: @Composable () -> Unit) =
        AnimatedVisibility(open, enter = androidx.compose.animation.EnterTransition.None, exit = androidx.compose.animation.ExitTransition.None) {
            var pulled by remember { mutableFloatStateOf(0f) }
            val closeAt = with(LocalDensity.current) { 90.dp.toPx() }
            val maxH = (LocalConfiguration.current.screenHeightDp * 0.8f).dp
            Box(Modifier.fillMaxSize()) {
                Box(
                    Modifier.fillMaxSize().animateEnterExit(enter = fadeIn(tween(220)), exit = fadeOut(tween(180)))
                        .background(Color.Black.copy(alpha = 0.18f)).clickable(interactionSource = null, indication = null, onClick = onClose)
                )
                androidx.compose.runtime.CompositionLocalProvider(LocalPlainText provides true) {
                Column(
                    Modifier.align(Alignment.BottomCenter).animateEnterExit(
                        enter = slideInVertically(tween(280, easing = FastOutSlowInEasing)) { it },
                        exit = slideOutVertically(tween(200)) { it },
                    ).widthIn(max = 680.dp).fillMaxWidth()
                        .offset { IntOffset(0, pulled.roundToInt()) }
                        .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)).background(Bg)
                        .draggable(
                            androidx.compose.foundation.gestures.rememberDraggableState { d -> pulled = (pulled + d).coerceAtLeast(0f) },
                            androidx.compose.foundation.gestures.Orientation.Vertical,
                            onDragStopped = { v -> if (pulled > closeAt || v > 1800f) onClose() else pulled = 0f },
                        )
                        .pointerInput(Unit) { detectTapGestures { } } // taps on the sheet don't reach the scrim
                        .windowInsetsPadding(WindowInsets.safeDrawing.only(androidx.compose.foundation.layout.WindowInsetsSides.Horizontal + androidx.compose.foundation.layout.WindowInsetsSides.Bottom))
                        .heightIn(max = maxH).verticalScroll(rememberScrollState())
                        .padding(start = 32.dp, end = 28.dp, top = 12.dp, bottom = 28.dp)
                ) {
                    Box(Modifier.fillMaxWidth().padding(bottom = 16.dp), contentAlignment = Alignment.Center) {
                        Box(Modifier.size(width = 36.dp, height = 4.dp).clip(CircleShape).background(Dim.copy(alpha = 0.45f)))
                    }
                    content()
                }
                }
            }
        }

    /** Manifest and dynamic shortcuts of [pkg]; empty unless Minimal is the default home app (only it may read them). */
    private fun shortcutsOf(app: App): List<android.content.pm.ShortcutInfo> = runCatching {
        if (!launcherApps.hasShortcutHostPermission()) return emptyList()
        val q = android.content.pm.LauncherApps.ShortcutQuery().setPackage(app.pkg).setQueryFlags(
            android.content.pm.LauncherApps.ShortcutQuery.FLAG_MATCH_MANIFEST or android.content.pm.LauncherApps.ShortcutQuery.FLAG_MATCH_DYNAMIC
        )
        launcherApps.getShortcuts(q, app.user ?: android.os.Process.myUserHandle()).orEmpty()
            .filter { it.isEnabled }.sortedWith(compareBy({ it.isDynamic }, { it.rank })).take(4)
    }.getOrDefault(emptyList())

    /** Favorites on the clean home view. In reorder mode ("move" in a favorite's menu) every row drags up and down. */
    @Composable
    private fun FavoriteList(state: androidx.compose.foundation.lazy.LazyListState) {
        val haptics = LocalHapticFeedback.current
        var dragId by remember { mutableStateOf<String?>(null) }
        var dragY by remember { mutableFloatStateOf(0f) }
        // pulling down past the top of the favorites does the home "swipe down" (the list would swallow it otherwise)
        val pullDown = remember {
            object : androidx.compose.ui.input.nestedscroll.NestedScrollConnection {
                var pulled = 0f
                var fired = false
                override fun onPostScroll(consumed: Offset, available: Offset, source: androidx.compose.ui.input.nestedscroll.NestedScrollSource): Offset {
                    if (source != androidx.compose.ui.input.nestedscroll.NestedScrollSource.UserInput || moving) return Offset.Zero
                    if (available.y > 0f) pulled += available.y else if (consumed.y != 0f) pulled = 0f
                    if (!fired && pulled > 80.dp.value * resources.displayMetrics.density) {
                        fired = true
                        window.decorView.performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY)
                        runGesture("down")
                    }
                    return Offset.Zero
                }
                override suspend fun onPreFling(available: androidx.compose.ui.unit.Velocity): androidx.compose.ui.unit.Velocity {
                    pulled = 0f; fired = false
                    return androidx.compose.ui.unit.Velocity.Zero
                }
            }
        }
        LazyColumn(Modifier.nestedScroll(pullDown).fadeEdges(state), state) {
            val entries = favorites.filter { id -> if (id.startsWith(FOLDER)) id.removePrefix(FOLDER) in folders else apps.any { it.id == id } }
            items(entries, key = { it }) { id ->
                val app = apps.find { it.id == id }
                val dragging = dragId == id
                Box(
                    Modifier.animateItem(placementSpec = if (dragging) null else spring(stiffness = Spring.StiffnessMediumLow))
                        .zIndex(if (dragging) 1f else 0f)
                        .graphicsLayer { if (dragging) { translationY = dragY; scaleX = 1.03f; scaleY = 1.03f } },
                ) {
                    if (app != null) AppRow(app) else FolderRow(id.removePrefix(FOLDER))
                    if (moving) {
                        BasicText("≡", Modifier.align(Alignment.CenterEnd).padding(end = 16.dp), style = RowText.copy(color = Dim))
                        // ponytail: swaps after 60% of this row's own height; rows with notification previews are taller
                        Box(Modifier.matchParentSize().pointerInput(id) {
                            detectDragGestures(
                                onDragStart = {
                                    favorites = entries // drop uninstalled ids so swaps are visible
                                    dragId = id; dragY = 0f
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                },
                                onDragEnd = { dragId = null; dragY = 0f },
                                onDragCancel = { dragId = null; dragY = 0f },
                            ) { change, d ->
                                change.consume()
                                dragY += d.y
                                val i = favorites.indexOf(id)
                                val h = size.height * 0.6f
                                val to = if (dragY > h && i < favorites.lastIndex) i + 1 else if (dragY < -h && i > 0) i - 1 else return@detectDragGestures
                                favorites = favorites.toMutableList().apply { add(to, removeAt(i)) }
                                dragY -= size.height * (to - i)
                                haptics.performHapticFeedback(HapticFeedbackType.SegmentFrequentTick)
                            }
                        })
                    }
                }
            }
            if (moving) item(key = "done") {
                BasicText(
                    stringResource(R.string.fav_done),
                    Modifier.clickable(interactionSource = null, indication = null) { moving = false; saveFavorites(favorites) }
                        .padding(vertical = 14.dp),
                    style = SmallText.copy(color = Accent),
                )
            }
        }
    }

    /** Inline name editor (rename an app or a folder): done saves, blank restores the original. */
    @Composable
    private fun NameField(initial: String, modifier: Modifier, onDone: (String) -> Unit) {
        var text by remember { mutableStateOf(androidx.compose.ui.text.input.TextFieldValue(initial, androidx.compose.ui.text.TextRange(initial.length))) }
        val focus = remember { FocusRequester() }
        LaunchedEffect(Unit) { focus.requestFocus() }
        BasicTextField(
            text, { text = it }, modifier.focusRequester(focus),
            textStyle = RowText, cursorBrush = SolidColor(Fg), singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onDone(text.text) }),
        )
    }

    @Composable
    private fun FolderChoice(label: String, onClick: () -> Unit) = BasicText(
        label,
        Modifier.clickable(interactionSource = null, indication = null) { menuFor = null; onClick() }.padding(vertical = 6.dp),
        style = SmallText.copy(color = Fg),
    )

    /** A folder among the favorites: up to four tiny icons and its name; tap opens it in place, long-press for its menu. */
    @Composable
    private fun FolderRow(fid: String) {
        val f = folders[fid] ?: return
        val inside = f.apps.mapNotNull { id -> apps.find { it.id == id } }
        val haptics = LocalHapticFeedback.current
        val open = openFolder == fid
        val dot = inside.any { it.pkg in NotificationDots.packages.value }
        Column {
            Row(
                Modifier.fillMaxWidth().combinedClickable(
                    interactionSource = null, indication = null,
                    onLongClick = { haptics.performHapticFeedback(HapticFeedbackType.LongPress); menuFor = if (menuFor == FOLDER + fid) null else FOLDER + fid },
                ) { openFolder = if (open) null else fid; menuFor = null }.padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                if (Look.iconStyle != Look.ICON_NONE) Box(Modifier.size(30.dp)) {
                    inside.take(4).forEachIndexed { i, a ->
                        Image(
                            iconOf(a, Fg.toArgb(), Accent.toArgb()), null,
                            Modifier.size(14.dp).offset(x = if (i % 2 == 0) 0.dp else 16.dp, y = if (i < 2) 0.dp else 16.dp),
                            alpha = if (Look.iconStyle == Look.ICON_GRAY) 0.8f else 1f, colorFilter = IconFilter,
                        )
                    }
                }
                if (renaming == FOLDER + fid) NameField(f.name, Modifier.weight(1f)) { setName(FOLDER + fid, it) }
                else BasicText(f.name.lowercase().replaceFirstChar { it.uppercase() } + if (dot && !open) "  •" else "", style = RowText)
                if (renaming != FOLDER + fid) BasicText(if (open) "‹" else "${inside.size}", style = RowText.copy(color = Dim, fontSize = Look.textSp.sp * 0.7f))
            }
            AnimatedVisibility(menuFor == FOLDER + fid, enter = expandVertically(tween(180)) + fadeIn(tween(180)), exit = shrinkVertically(tween(150)) + fadeOut(tween(120))) {
                FlowRow(Modifier.padding(bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                    MenuItem(stringResource(R.string.tm_rename)) { renaming = FOLDER + fid }
                    if (favorites.size > 1) MenuItem(stringResource(R.string.fav_move)) { moving = true }
                    MenuItem(stringResource(R.string.folder_ungroup)) { ungroup(fid) }
                }
            }
            // open: its apps float in a card to the right of the folder, kept on screen (a last folder opens upward)
            if (open && !moving && (menuFor == null || menuFor!!.startsWith(FOLDER))) androidx.compose.ui.window.Popup( // steps aside while an app's menu sheet is up
                popupPositionProvider = FolderPopupPosition(with(LocalDensity.current) { 12.dp.roundToPx() }),
                onDismissRequest = { openFolder = null },
                properties = androidx.compose.ui.window.PopupProperties(focusable = true),
            ) {
                val shown = remember { MutableTransitionState(false).apply { targetState = true } }
                val bg = Bg
                AnimatedVisibility(shown, enter = fadeIn(tween(160)) + scaleIn(tween(200), initialScale = 0.92f, transformOrigin = TransformOrigin(0f, 0.5f))) {
                    val shape = RoundedCornerShape(22.dp)
                    Column(
                        Modifier.width(250.dp).heightIn(max = (LocalConfiguration.current.screenHeightDp * 0.6f).dp)
                            .shadow(18.dp, shape).clip(shape).background(bg.copy(alpha = 0.96f))
                            .border(0.5.dp, Dim.copy(alpha = 0.35f), shape)
                            .verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 12.dp),
                    ) {
                        BasicText(f.name.lowercase(), Modifier.padding(bottom = 4.dp), style = SmallText.copy(fontSize = 12.sp, shadow = null))
                        inside.forEach { key(it.id) { AppRow(it) } }
                    }
                }
            }
        }
    }

    @Composable
    private fun MenuItem(label: String, onClick: () -> Unit) = BasicText(
        label,
        Modifier.clickable(interactionSource = null, indication = null) { menuFor = null; widgetMenu = null; choosingWidget = false; recentMenu = null; onClick() }
            .padding(vertical = 6.dp),
        style = SmallText,
    )

    // Plain map cache keyed by style:shape:color:app; an app's entries are dropped when it's updated (see packageWatcher)
    private val iconCache = HashMap<String, ImageBitmap>()

    /**
     * The app's icon as drawn in the list (settings → appearance → icons / shape). Themed = the app's monochrome
     * glyph in [fg] (Android 13+; apps without one fall back to gray). Shapes re-mask adaptive icons; others stay as they are.
     */
    private fun iconOf(app: App, fg: Int, tile: Int) = iconCache.getOrPut("$iconTick:${Look.iconPack}:${Look.iconStyle}:${Look.iconShape}:$fg:$tile:${app.id}") {
        val px = (48 * resources.displayMetrics.density).toInt()
        // a picked photo (menu → icon): the chosen shape, rounded square for "system"
        iconFile(app).takeIf { it.exists() }?.let { BitmapFactory.decodeFile(it.path) }?.let { src ->
            val out = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888)
            Canvas(out).apply {
                clipPath(android.graphics.Path().apply {
                    if (Look.iconShape == Look.SHAPE_CIRCLE) addCircle(px / 2f, px / 2f, px / 2f, android.graphics.Path.Direction.CW)
                    else addRoundRect(0f, 0f, px.toFloat(), px.toFloat(), px * 0.24f, px * 0.24f, android.graphics.Path.Direction.CW)
                })
                drawBitmap(src, null, android.graphics.Rect(0, 0, px, px), android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG))
            }
            return@getOrPut (if (app.user != null) badged(out, app.user) else out).asImageBitmap()
        }
        val cn = ComponentName(app.pkg, app.activity)
        val d = IconPacks.icon(this, Look.iconPack, cn) ?: (if (app.user != null) runCatching { launcherApps.resolveActivity(Intent().setComponent(cn), app.user)?.getIcon(0) }.getOrNull() else null)
            ?: runCatching { packageManager.getActivityIcon(cn) }.getOrElse { packageManager.defaultActivityIcon }
        val bmp = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val adaptive = d as? android.graphics.drawable.AdaptiveIconDrawable
        val themed = Look.iconStyle == Look.ICON_THEMED
        val mono = if (themed && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) adaptive?.monochrome else null
        val inset = px / 4 // adaptive layers are 108 units for a 72-unit visible area
        fun layer(l: android.graphics.drawable.Drawable) { l.setBounds(-inset, -inset, px + inset, px + inset); l.draw(c) }
        // themed + a shape: the glyph in a tile of the theme color (light tile → dark glyph and the other way round)
        if (themed && Look.iconShape != Look.SHAPE_SYSTEM) {
            val ink = if (android.graphics.Color.luminance(tile) > 0.45f) 0xFF1A1918.toInt() else 0xFFF5F3EE.toInt()
            c.drawPath(android.graphics.Path().apply {
                if (Look.iconShape == Look.SHAPE_CIRCLE) addCircle(px / 2f, px / 2f, px / 2f, android.graphics.Path.Direction.CW)
                else addRoundRect(0f, 0f, px.toFloat(), px.toFloat(), px * 0.28f, px * 0.28f, android.graphics.Path.Direction.CW)
            }, android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply { color = tile })
            val s = (px * 0.14f).toInt() // glyph a little smaller than the tile
            // ponytail: apps without a monochrome layer use their foreground as a silhouette; legacy square icons become a blob
            val glyph = (mono ?: adaptive?.foreground)?.mutate()
            if (glyph != null) { glyph.setTint(ink); glyph.setBounds(-inset + s, -inset + s, px + inset - s, px + inset - s); glyph.draw(c) }
            else {
                val tmp = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888).also { d.setBounds(0, 0, px, px); d.draw(Canvas(it)) }
                c.drawBitmap(tmp, null, android.graphics.Rect(s * 2, s * 2, px - s * 2, px - s * 2),
                    android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG).apply { colorFilter = android.graphics.PorterDuffColorFilter(ink, android.graphics.PorterDuff.Mode.SRC_IN) })
            }
            return@getOrPut (if (app.user != null) badged(bmp, app.user) else bmp).asImageBitmap()
        }
        when {
            mono != null -> layer(mono.mutate().apply { setTint(fg) })
            adaptive != null && Look.iconShape != Look.SHAPE_SYSTEM -> {
                c.clipPath(android.graphics.Path().apply {
                    if (Look.iconShape == Look.SHAPE_CIRCLE) addCircle(px / 2f, px / 2f, px / 2f, android.graphics.Path.Direction.CW)
                    else addRoundRect(0f, 0f, px.toFloat(), px.toFloat(), px * 0.24f, px * 0.24f, android.graphics.Path.Direction.CW)
                })
                adaptive.background?.let(::layer); adaptive.foreground?.let(::layer)
            }
            else -> { d.setBounds(0, 0, px, px); d.draw(c) }
        }
        val out = if (themed && mono == null) { // no glyph: gray, baked in (themed icons get no filter)
            val gray = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888)
            Canvas(gray).drawBitmap(bmp, 0f, 0f, android.graphics.Paint().apply {
                colorFilter = android.graphics.ColorMatrixColorFilter(android.graphics.ColorMatrix().apply { setSaturation(0f) })
            })
            gray
        } else bmp
        (if (app.user != null) badged(out, app.user) else out).asImageBitmap()
    }

    /** The profile's badge (briefcase, lock, dual-app mark) on an icon from another profile. */
    private fun badged(b: Bitmap, user: android.os.UserHandle): Bitmap {
        val d = packageManager.getUserBadgedIcon(android.graphics.drawable.BitmapDrawable(resources, b), user)
        return Bitmap.createBitmap(b.width, b.height, Bitmap.Config.ARGB_8888).also { d.setBounds(0, 0, b.width, b.height); d.draw(Canvas(it)) }
    }


    // Tap time → alarms, tap date → calendar, long-press date → notification-dot access
    @Composable
    private fun Clock(bottomGap: Dp = 64.dp, maxSp: Float = Float.MAX_VALUE) {
        val clockSp = minOf(Look.clockSp, maxSp)
        // Restarts on every resume: coroutine delays run on uptime, which stops in deep sleep, so after the phone
        // slept the pending wake-up came late and the clock showed an old minute until it fired.
        val now by produceState(LocalDateTime.now(), resumes) {
            while (true) {
                value = LocalDateTime.now()
                delay(60_000L - (value.second * 1000L + value.nano / 1_000_000) + 20) // wake just after the next minute
            }
        }
        Column(Modifier.padding(bottom = bottomGap)) {
            val style = ClockStyle.entries.getOrElse(Look.clockStyle) { ClockStyle.THIN }
            val timeText = now.format(DateTimeFormatter.ofPattern(Look.timePattern())).lowercase()
            val shortDate = now.format(DateTimeFormatter.ofPattern("d MMM")).trimEnd('.')
            // big element: tap → alarms, long-press → launcher settings
            ClockFace(
                style, now, clockSp,
                band = listOfNotNull(timeText.uppercase(), shortDate.uppercase(), weather?.let { "${it.temp}°" }),
                actions = Modifier.combinedClickable(
                    interactionSource = null, indication = null,
                    onLongClick = { settingsOpen = true },
                ) { safeStart(Intent(AlarmClock.ACTION_SHOW_ALARMS)) },
            )
            // line under it: the date (DAY also carries the time; SPLIT already shows time/date/temp in its band)
            val info = Look.info // what the owner chose to show under the time (settings → home)
            val showDate = Look.INFO_DATE in info
            val date = when {
                style == ClockStyle.DAY || style.timeBelow -> if (showDate) "$timeText  ·  ${shortDate.lowercase()}" else timeText
                style == ClockStyle.SPLIT -> ""
                else -> if (showDate) now.format(DateTimeFormatter.ofPattern("EEEE d MMMM")).lowercase() else ""
            }
            Row(Modifier.padding(top = if (style == ClockStyle.SPLIT) 6.dp else 0.dp), verticalAlignment = Alignment.CenterVertically) {
                if (date.isNotEmpty()) BasicText(
                    date,
                    Modifier.alignInk(date, 16.sp, 400).combinedClickable(
                        interactionSource = null, indication = null,
                        onLongClick = { safeStart(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) },
                    ) { safeStart(Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_CALENDAR)) },
                    style = SmallText.copy(fontSize = 16.sp),
                )
                // current temperature with a sun / cloud / rain glyph; tap opens the weather app (forecast)
                val wx = weather
                val wxCode = weatherTestCode ?: wx?.code
                if (Look.INFO_WEATHER in info && wx != null && wxCode != null && style != ClockStyle.SPLIT) Row(
                    Modifier.padding(start = if (date.isEmpty()) 0.dp else 14.dp).clickable(interactionSource = null, indication = null) { openWeatherApp() },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val kind = weatherKind(wxCode)
                    // clear sky at night → the moon in today's phase
                    if (kind == WeatherKind.SUN && (moonTestPhase != null || wx.isNight(now))) MoonIcon(moonTestPhase ?: moonPhase(), Dim, Modifier.size(20.dp))
                    else WeatherIcon(kind, Dim, Modifier.size(20.dp))
                    BasicText("${wx.temp}°", Modifier.padding(start = 5.dp), style = SmallText.copy(fontSize = 16.sp))
                }
                // sound · vibrate · silent; tap shows the system volume panel (where the mode can be switched)
                // wifi (with its signal) · mobile data · offline; tap opens the system internet panel
                if (Look.INFO_NET in info) {
                    val (kind, level) = network(now)
                    NetIcon(
                        kind, level, Dim,
                        Modifier.padding(start = if (date.isEmpty()) 0.dp else 10.dp).size(26.dp).clip(CircleShape)
                            .clickable(interactionSource = null, indication = null) {
                                safeStart(Intent(if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) Settings.Panel.ACTION_INTERNET_CONNECTIVITY else Settings.ACTION_WIRELESS_SETTINGS))
                            }
                            .padding(5.dp),
                    )
                }
                if (Look.INFO_RINGER in info) RingerIcon(
                    ringerMode(), Dim,
                    Modifier.padding(start = if (date.isEmpty()) 0.dp else 12.dp).size(26.dp).clip(CircleShape)
                        .clickable(interactionSource = null, indication = null) {
                            audio.adjustStreamVolume(AudioManager.STREAM_RING, AudioManager.ADJUST_SAME, AudioManager.FLAG_SHOW_UI)
                        }
                        .padding(5.dp),
                )
            }
            // battery · next event (tap: grant calendar access, then opens the calendar) · • n notifications
            val (level, charging) = battery()
            val event = if (Look.INFO_EVENT in info) remember(now, resumes) { nextEvent() } else null
            val alarm = if (Look.INFO_ALARM in info) remember(now, resumes) { nextAlarm() } else null
            val notified = if (Look.INFO_NOTIF in info) NotificationDots.packages.value.size else 0
            val tomorrow = stringResource(R.string.tomorrow)
            fun clock(at: LocalDateTime) = (if (at.toLocalDate() != now.toLocalDate()) "$tomorrow " else "") +
                at.format(DateTimeFormatter.ofPattern(Look.timePattern())).lowercase()
            val status = listOfNotNull(
                    if (Look.INFO_BATTERY in info) stringResource(if (charging) R.string.battery_charging else R.string.battery, level) else null,
                    alarm?.let { stringResource(R.string.alarm_at, clock(it)) },
                    event?.let { (title, at) -> "${clock(at)} $title" },
                ).joinToString("  ·  ")
            if (status.isNotEmpty() || notified > 0) Row(Modifier.padding(top = 6.dp).alignInk(status, 14.sp, 400)) {
                BasicText(
                    status,
                    Modifier.weight(1f, fill = false).clickable(interactionSource = null, indication = null) {
                        if (hasCalendar()) safeStart(Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_CALENDAR))
                        else askCalendar.launch(Manifest.permission.READ_CALENDAR)
                    },
                    style = SmallText.copy(fontSize = 14.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                // How many apps have notifications; tap opens the shade
                if (notified > 0) BasicText(
                    (if (status.isEmpty()) "" else "  ·  ") + "• $notified",
                    Modifier.clickable(interactionSource = null, indication = null) { expandNotifications() },
                    style = SmallText.copy(fontSize = 14.sp, color = Fg),
                )
            }
        }
    }

    private val audio by lazy { getSystemService(AudioManager::class.java) }

    /** Current ringer mode, kept live with the system broadcast. */
    @Composable
    private fun ringerMode(): Int {
        var mode by remember { mutableIntStateOf(audio.ringerMode) }
        DisposableEffect(Unit) {
            val receiver = object : BroadcastReceiver() {
                override fun onReceive(c: Context, i: Intent) { mode = audio.ringerMode }
            }
            val filter = IntentFilter(AudioManager.RINGER_MODE_CHANGED_ACTION)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) registerReceiver(receiver, filter, RECEIVER_EXPORTED)
            else registerReceiver(receiver, filter)
            onDispose { unregisterReceiver(receiver) }
        }
        return mode
    }

    /** Network kind (NET_*) and signal level 0–3, kept live with the default-network callback. */
    @Composable
    private fun network(now: LocalDateTime): Pair<Int, Int> {
        val cm = remember { getSystemService(android.net.ConnectivityManager::class.java) }
        fun kindOf(c: android.net.NetworkCapabilities?) = when {
            c == null -> NET_NONE
            c.hasTransport(android.net.NetworkCapabilities.TRANSPORT_WIFI) -> NET_WIFI
            c.hasTransport(android.net.NetworkCapabilities.TRANSPORT_CELLULAR) -> NET_CELL
            else -> NET_OTHER
        }
        var caps by remember { mutableStateOf(cm.getNetworkCapabilities(cm.activeNetwork)) }
        DisposableEffect(Unit) {
            val cb = object : android.net.ConnectivityManager.NetworkCallback() {
                override fun onCapabilitiesChanged(n: android.net.Network, c: android.net.NetworkCapabilities) { caps = c }
                override fun onLost(n: android.net.Network) { caps = null }
            }
            runCatching { cm.registerDefaultNetworkCallback(cb, android.os.Handler(mainLooper)) }
            onDispose { runCatching { cm.unregisterNetworkCallback(cb) } }
        }
        val kind = kindOf(caps)
        val level = remember(kind, caps, now) {
            when (kind) {
                NET_WIFI -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && caps!!.signalStrength != android.net.NetworkCapabilities.SIGNAL_STRENGTH_UNSPECIFIED)
                    @Suppress("DEPRECATION") android.net.wifi.WifiManager.calculateSignalLevel(caps!!.signalStrength, 4) else 3
                // phone signal 0–4 → 0–3 (no permission needed); refreshed once a minute with the clock
                NET_CELL -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P)
                    ((getSystemService(android.telephony.TelephonyManager::class.java).signalStrength?.level ?: 4) * 3 + 3) / 4 else 3
                else -> 0
            }
        }
        return kind to level
    }

    @Composable
    private fun battery(): Pair<Int, Boolean> {
        var state by remember { mutableStateOf(0 to false) }
        DisposableEffect(Unit) {
            val receiver = object : BroadcastReceiver() {
                override fun onReceive(c: Context, i: Intent) {
                    val level = i.getIntExtra(BatteryManager.EXTRA_LEVEL, 0) * 100 / i.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
                    val status = i.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
                    state = level to (status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL)
                }
            }
            registerReceiver(receiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))?.let { receiver.onReceive(this@MainActivity, it) }
            onDispose { unregisterReceiver(receiver) }
        }
        return state
    }

    // Next alarm set in the clock app, if it rings within 24h
    private fun nextAlarm(): LocalDateTime? {
        val at = getSystemService(android.app.AlarmManager::class.java).nextAlarmClock?.triggerTime ?: return null
        if (at - System.currentTimeMillis() > 24 * 3_600_000L) return null
        return LocalDateTime.ofInstant(java.time.Instant.ofEpochMilli(at), java.time.ZoneId.systemDefault())
    }

    private fun hasCalendar() = checkSelfPermission(Manifest.permission.READ_CALENDAR) == PackageManager.PERMISSION_GRANTED

    // Next timed (non all-day) event starting within 24h, or null
    // ponytail: queried on the main thread once a minute; one tiny indexed query
    private fun nextEvent(): Pair<String, LocalDateTime>? {
        if (!hasCalendar()) return null
        val now = System.currentTimeMillis()
        val uri = CalendarContract.Instances.CONTENT_URI.buildUpon()
            .also { ContentUris.appendId(it, now); ContentUris.appendId(it, now + 24 * 3_600_000L) }.build()
        return runCatching {
            contentResolver.query(
                uri, arrayOf(CalendarContract.Instances.TITLE, CalendarContract.Instances.BEGIN),
                "${CalendarContract.Instances.ALL_DAY} = 0 AND ${CalendarContract.Instances.BEGIN} >= ?",
                arrayOf(now.toString()), "${CalendarContract.Instances.BEGIN} ASC",
            )?.use { c ->
                if (!c.moveToFirst()) null
                else (c.getString(0) ?: "").lowercase() to LocalDateTime.ofInstant(Instant.ofEpochMilli(c.getLong(1)), ZoneId.systemDefault())
            }
        }.getOrNull()
    }

    private fun lockScreen() {
        val service = LockService.instance
        if (service == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            Toast.makeText(this, R.string.lock_toast, Toast.LENGTH_LONG).show()
            safeStart(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        } else {
            service.performGlobalAction(AccessibilityService.GLOBAL_ACTION_LOCK_SCREEN)
        }
    }

    // Hidden API, but the standard way launchers do this; needs EXPAND_STATUS_BAR (normal permission)
    @android.annotation.SuppressLint("WrongConstant")
    private fun expandNotifications() = runCatching {
        val sb = getSystemService("statusbar")
        Class.forName("android.app.StatusBarManager").getMethod("expandNotificationsPanel").invoke(sb)
    }

    // Samsung Weather (no launcher icon): its own "open app" action, else its detail screen; elsewhere just refresh ours
    private fun openWeatherApp() {
        val opened = listOf("com.samsung.android.weather.intent.action.internal.APP", "com.samsung.android.weather.intent.action.DETAIL")
            .any { safeStart(Intent(it).setPackage("com.sec.android.daemonapp")).isSuccess }
        if (!opened) refreshWeather(force = true)
    }

    /** Opens what the notification points to (as tapping it in the shade would), else the app. */
    private fun openPreview(app: App, p: Preview) {
        if (!NotificationDots.send(this, p.open)) return open(app)
        if (p.autoCancel) NotificationDots.dismiss(p.key)
    }

    // ponytail: computed when the row composes (notification changes, Home); can lag a few minutes while the list sits open
    @Composable
    private fun ago(time: Long): String {
        val min = (System.currentTimeMillis() - time) / 60_000
        return when {
            min < 1 -> stringResource(R.string.notif_now)
            min < 60 -> "${min}m"
            min < 24 * 60 -> "${min / 60}h"
            else -> "${min / (24 * 60)}d"
        }
    }

    private fun safeStart(intent: Intent) = runCatching { startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }

    private fun open(app: App) {
        if (app.user != null) runCatching { launcherApps.startMainActivity(ComponentName(app.pkg, app.activity), app.user, null, null) }
        else safeStart(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setClassName(app.pkg, app.activity))
        // launcher's own history: used for the recents row when usage access isn't granted
        val history = listOf(app.id) + (prefs.getString("recent", "")!!.split("\n").filter { it.isNotEmpty() && it != app.id })
        prefs.edit().putString("recent", history.take(12).joinToString("\n")).apply()
    }

    /**
     * Last apps used, newest first, without favorites or hidden apps. With usage access granted it's every app
     * the phone brought to the foreground in the last 3 days; otherwise only what was opened from this launcher.
     */
    private var recentAll by mutableStateOf(emptyList<App>()) // last opened, favorites included (the ○ list)

    private fun loadRecents() {
        // snapshot UI state on the main thread, do the work on a background thread
        val byPkg = apps.reversed().associateBy { it.pkg } // the phone's own app wins over a dual / work copy
        val byId = apps.associateBy { it.id }
        val fav = favAppIds().toSet()
        val hid = hidden
        lifecycleScope.launch {
            val ordered = withContext(Dispatchers.Default) {
                if (hasUsageAccess()) recentPackages().mapNotNull { byPkg[it] }
                else prefs.getString("recent", "")!!.split("\n").mapNotNull { byId[it] }
            }
            recents = if (Look.showRecents) ordered.filter { it.id !in fav && it.id !in hid }.distinctBy { it.pkg }.take(5) else emptyList()
            recentAll = ordered.filter { it.id !in hid }.distinctBy { it.pkg }.take(8)
        }
    }

    // Usage history cache: the first call reads 3 days of events, later calls only what happened since the last read.
    private val usageLast = HashMap<String, Long>() // package → last time it came to the foreground
    private var usageReadUntil = 0L

    private fun recentPackages(): List<String> = synchronized(usageLast) {
        val usm = getSystemService(UsageStatsManager::class.java)
        val now = System.currentTimeMillis()
        val window = 3 * 86_400_000L
        val events = usm.queryEvents(if (usageReadUntil == 0L) now - window else usageReadUntil, now)
        val e = UsageEvents.Event()
        while (events.hasNextEvent()) {
            events.getNextEvent(e)
            @Suppress("DEPRECATION") // == ACTIVITY_RESUMED (API 29) with the same value
            if (e.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND && e.packageName != packageName) usageLast[e.packageName] = e.timeStamp
        }
        usageReadUntil = now
        usageLast.entries.removeAll { it.value < now - window }
        // apply "remove" / "clear all" cut-offs to the view, not the cache
        val clearedAt = prefs.getLong("recentClearedAt", 0)
        usageLast.entries.filter { (pkg, time) -> time > maxOf(clearedAt, prefs.getLong("rd:$pkg", 0)) }
            .sortedByDescending { it.value }.map { it.key }
    }
}

/** Main color of a photo (for the wallpaper theme), or null before Android 8.1. */
private fun photoAccent(bmp: android.graphics.Bitmap): Int? =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) runCatching { android.app.WallpaperColors.fromBitmap(bmp).primaryColor.toArgb() }.getOrNull() else null

internal const val STAR = "★" // bar entry that lists the favorites
internal const val MORE = "○" // last bar entry: launcher settings + newest installs

/** Thin ring: the last entry of the letter bar. */
@Composable
private fun MoreIcon(color: Color, modifier: Modifier) = Canvas(modifier) {
    drawCircle(color, size.minDimension / 2 - 0.6.dp.toPx(), style = Stroke(1.2.dp.toPx()))
}
private val BEND_SIDE = 110.dp  // how far the side bar arcs into the screen at the finger
private val BEND_BOTTOM = 44.dp // same for the bottom bar (upward)

/** Thin five-pointed star outline (the favorites entry of the letter bar). */
@Composable
private fun StarIcon(color: Color, modifier: Modifier) = Canvas(modifier) {
    val c = Offset(size.width / 2, size.height * 0.54f)
    val outer = size.minDimension / 2
    val path = Path()
    for (k in 0 until 10) {
        val r = if (k % 2 == 0) outer else outer * 0.45f
        val a = Math.toRadians(-90.0 + k * 36.0)
        val p = Offset(c.x + r * kotlin.math.cos(a).toFloat(), c.y + r * kotlin.math.sin(a).toFloat())
        if (k == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y)
    }
    path.close()
    drawPath(path, color, style = Stroke(1.2.dp.toPx(), join = StrokeJoin.Round))
}

// A–Z strip: vertical at the right edge, or horizontal above the favorites (settings → letter bar).
// Tap or slide along it to pick a letter; while touching, a bubble with the letter follows the finger.
/** An open folder's card: right of the folder's name (over the row's empty side), never past the screen's edges. */
private class FolderPopupPosition(val margin: Int) : androidx.compose.ui.window.PopupPositionProvider {
    override fun calculatePosition(anchorBounds: androidx.compose.ui.unit.IntRect, windowSize: androidx.compose.ui.unit.IntSize, layoutDirection: androidx.compose.ui.unit.LayoutDirection, popupContentSize: androidx.compose.ui.unit.IntSize): IntOffset {
        val x = (anchorBounds.left + anchorBounds.width * 0.4f).toInt().coerceIn(margin, maxOf(margin, windowSize.width - popupContentSize.width - margin))
        val y = (anchorBounds.center.y - popupContentSize.height / 2).coerceIn(margin * 4, maxOf(margin * 4, windowSize.height - popupContentSize.height - margin * 6))
        return IntOffset(x, y)
    }
}

@Composable
private fun LetterBar(letters: List<String>, selected: String?, horizontal: Boolean = false, left: Boolean = false, onTouch: (Boolean) -> Unit = {}, onSelect: (String) -> Unit) {
    val haptics = LocalHapticFeedback.current
    var touch by remember { mutableStateOf<Float?>(null) } // finger position along the strip, null when not touching
    val touching = touch != null
    LaunchedEffect(touching) { onTouch(touching) }
    // landscape leaves ~380dp of height for ~22 letters: smaller margins and letters so they all fit
    val tight = LocalConfiguration.current.run { screenWidthDp > screenHeightDp }
    val pad = if (horizontal) 0.dp else if (tight) 12.dp else 48.dp
    // settings → home → letter bar: spacing (cell size), letter size, and ABC / abc
    val cell = Look.barCell.dp
    val barH = (Look.barCell * 2.2f).coerceAtLeast(30f).dp
    val textSp = Look.barTextSp - if (tight && !horizontal) 2f else 0f
    fun shownCase(l: String) = if (Look.barLower) l.lowercase() else l
    val strip = Modifier.pointerInput(letters, horizontal) {
        var last: String? = null
        fun length() = (if (horizontal) size.width else size.height).toFloat()
        fun pick(pos: Float) {
            if (letters.isEmpty()) return
            touch = pos.coerceIn(0f, length())
            val l = letters[(pos / length() * letters.size).toInt().coerceIn(letters.indices)]
            if (l != last) {
                when (Look.barHaptics) { // settings → home → vibration
                    1 -> haptics.performHapticFeedback(HapticFeedbackType.SegmentFrequentTick)
                    2 -> haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    3 -> haptics.performHapticFeedback(HapticFeedbackType.VirtualKey)
                }
                last = l; onSelect(l)
            }
        }
        // Nothing is selected on touch-down (a back swipe from the edge, or a swipe across the strip, starts here too).
        // Select while sliding along the strip, or on a tap (on release); movement across the strip selects nothing.
        awaitEachGesture {
            try {
                last = null // first pick always selects (selected may be stale in this closure)
                val down = awaitFirstDown()
                var sliding = false
                var across = false
                val slop = viewConfiguration.touchSlop
                do {
                    val event = awaitPointerEvent()
                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                    val d = change.position - down.position
                    val alongD = if (horizontal) d.x else d.y
                    val acrossD = if (horizontal) d.y else d.x
                    if (!sliding && !across && (abs(alongD) > slop || abs(acrossD) > slop)) {
                        if (abs(alongD) >= abs(acrossD)) sliding = true else across = true
                    }
                    if (sliding) { pick(if (horizontal) change.position.x else change.position.y); change.consume() }
                    else if (!change.pressed && !across && change.uptimeMillis - down.uptimeMillis < 500) {
                        pick(if (horizontal) down.position.x else down.position.y) // tap
                    }
                } while (event.changes.any { it.pressed })
            } finally {
                touch = null
            }
        }
    }
    val fg = Fg
    val accent = Accent
    val dim = Dim
    val shadow = TextShadow
    var stripLen by remember { mutableFloatStateOf(0f) }
    @Composable
    fun Letter(l: String, i: Int) {
        val on = l == selected
        val scale by animateFloatAsState(if (on) 1.55f else 1f, spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMediumLow), label = "letter")
        val base by animateColorAsState(if (on) accent else dim, tween(160), label = "letterColor")
        // Bend: the whole strip arcs toward the screen around the finger (left for the side bar, up for the bottom one):
        // a wide gaussian (~8 letters) so it reads as one smooth curve, easing back when the finger lifts.
        val t = touch
        val near = if (t == null || stripLen <= 0f) 0f else {
            val cell = stripLen / letters.size
            val d = (t - (i + 0.5f) * cell) / (cell * 8f)
            kotlin.math.exp(-d * d)
        }
        val bend by animateFloatAsState(near, spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessHigh), label = "bend") // tracks the finger closely
        val bent = Modifier.graphicsLayer {
            val s = scale * (1f + 0.12f * bend)
            scaleX = s; scaleY = s
            if (horizontal) translationY = -bend * BEND_BOTTOM.toPx() else translationX = (if (left) bend else -bend) * BEND_SIDE.toPx()
        }
        val color = if (on) base else androidx.compose.ui.graphics.lerp(base, fg, 0.55f * bend)
        if (l == STAR) StarIcon(color, bent.size((textSp).dp))
        else if (l == MORE) MoreIcon(color, bent.size((textSp * 0.67f).dp))
        else BasicText(
            shownCase(l), bent,
            style = TextStyle(
                color = color, fontFamily = Thin, shadow = shadow, fontSize = textSp.sp,
                fontWeight = if (on) FontWeight.Normal else FontWeight.Light,
            ),
        )
    }
    BoxWithConstraints(if (horizontal) Modifier.fillMaxWidth().height(barH) else Modifier.width(44.dp).fillMaxHeight()) {
        // side bar: compact cells (18dp by default), sitting low (thumb reach) — not stretched over the whole height
        val stripH = minOf(maxHeight - pad * 2, cell * letters.size)
        val top = pad + (maxHeight - pad * 2 - stripH) * 0.8f
        if (horizontal) {
            // fixed-width cells so the strip doesn't shift when the selected letter grows
            Row(Modifier.fillMaxSize().onSizeChanged { stripLen = it.width.toFloat() }.then(strip), verticalAlignment = Alignment.CenterVertically) {
                letters.forEachIndexed { i, l -> Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { Letter(l, i) } }
            }
        } else {
            // fixed-height cells: every letter fits and the finger→letter mapping (pos / height * count) matches the drawing
            Column(Modifier.fillMaxWidth().padding(top = top).height(stripH).onSizeChanged { stripLen = it.height.toFloat() }.then(strip)) {
                letters.forEachIndexed { i, l -> Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) { Letter(l, i) } }
            }
        }
        // Bubble: grows out of the strip (from under the finger) to its spot beside it, and sinks back on release.
        // The last letter/position are kept so the bubble can finish its way back after the finger lifts.
        val t = touch
        val bubble = 52.dp
        val emerge = remember { Animatable(0f) }
        var lastPos by remember { mutableFloatStateOf(0f) }
        var lastLetter by remember { mutableStateOf<String?>(null) }
        if (t != null) lastPos = t
        if (t != null && selected != null) lastLetter = selected
        LaunchedEffect(t != null) {
            if (t != null) emerge.animateTo(1f, spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMediumLow))
            else emerge.animateTo(0f, tween(170, easing = FastOutSlowInEasing))
        }
        val shown = lastLetter
        if (emerge.value > 0.01f && shown != null) {
            Box(
                Modifier
                    .offset {
                        val p = emerge.value
                        val b = bubble.toPx()
                        if (horizontal) {
                            val fromY = (barH.toPx() - b) / 2         // centered on the strip
                            val toY = -(b + BEND_BOTTOM.toPx() + 10.dp.toPx()) // just above the bent letter under the finger
                            IntOffset((lastPos - b / 2).toInt(), (fromY + (toY - fromY) * p).toInt())
                        } else {
                            val fromX = (44.dp.toPx() - b) / 2         // centered on the strip
                            val toX = if (left) 44.dp.toPx() + BEND_SIDE.toPx() - 6.dp.toPx() else -(b + BEND_SIDE.toPx() - 6.dp.toPx()) // just past the bent letter under the finger
                            IntOffset((fromX + (toX - fromX) * p).toInt(), (lastPos + top.toPx() - b / 2).toInt())
                        }
                    }
                    .graphicsLayer {
                        val p = emerge.value
                        val scale = 0.2f + 0.8f * p                    // spring overshoot gives a small pop
                        scaleX = scale; scaleY = scale
                        alpha = p.coerceIn(0f, 1f)
                    }
                    .requiredSize(bubble) // the strip is only 44dp wide / 40dp tall: plain size() got squashed into an oval
                    .background(accent, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                if (shown == STAR) StarIcon(Bg, Modifier.size(26.dp))
                else if (shown == MORE) MoreIcon(Bg, Modifier.size(16.dp))
                else BasicText(shownCase(shown.uppercase()), style = TextStyle(color = Bg, fontSize = 30.sp, fontFamily = Thin, fontWeight = FontWeight.Normal))
            }
        }
    }
}

// Long-press that wins over the children: watched in the Initial pass (before any clickable inside sees the touch),
// and once it fires the rest of the gesture is swallowed so the child doesn't also get a click.
// A normal tap or a drag (pager swipe) passes through untouched.
private fun Modifier.longPressFirst(onLongPress: () -> Unit) = pointerInput(Unit) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        val released = withTimeoutOrNull(viewConfiguration.longPressTimeoutMillis) {
            while (true) {
                val change = awaitPointerEvent(PointerEventPass.Initial).changes.firstOrNull { it.id == down.id } ?: break
                if (!change.pressed || (change.position - down.position).getDistance() > viewConfiguration.touchSlop) break
            }
            true
        }
        if (released == null) { // timed out with the finger still down and still → long press
            onLongPress()
            do {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                event.changes.forEach { it.consume() }
            } while (event.changes.any { it.pressed })
        }
    }
}

// Soft fade at top and bottom so the list dissolves at its edges
// Fades an edge only while there's more list behind it — at the end of the list the last row stays fully visible
@Composable
private fun Modifier.fadeEdges(state: LazyListState): Modifier {
    val top by animateFloatAsState(if (state.canScrollBackward) 1f else 0f, tween(150), label = "fadeTop")
    val bottom by animateFloatAsState(if (state.canScrollForward) 1f else 0f, tween(150), label = "fadeBottom")
    return graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
        .drawWithContent {
            drawContent()
            drawRect(
                Brush.verticalGradient(
                    0f to Color.Black.copy(alpha = 1f - top), 0.06f to Color.Black,
                    0.85f to Color.Black, 1f to Color.Black.copy(alpha = 1f - bottom),
                ),
                blendMode = BlendMode.DstIn,
            )
        }
}

internal const val NET_NONE = 0
internal const val NET_WIFI = 1
internal const val NET_CELL = 2
internal const val NET_OTHER = 3 // ethernet, VPN-only…: shown as wifi

/**
 * Sideways swipe on a notification, like in the shade: it follows the finger; let go past ~96dp to the left and it
 * slides out and [onLeft] runs (dismiss); to the right it springs back and [onRight] runs (reply). No [onRight] = right
 * only stretches a little. Input is read outside the moving layer.
 */
@Composable
internal fun Modifier.swipeActions(key: Any?, onLeft: (() -> Unit)?, onRight: (() -> Unit)?): Modifier {
    val x = remember(key) { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    return pointerInput(key, onLeft != null, onRight != null) {
        val threshold = 96.dp.toPx()
        var past = false
        fun back() { scope.launch { x.animateTo(0f, spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow)) } }
        detectHorizontalDragGestures(
            onDragStart = { past = false },
            onDragEnd = {
                when {
                    x.value < -threshold && onLeft != null -> scope.launch {
                        x.animateTo(-size.width.toFloat(), tween(180))
                        onLeft()
                        delay(1500); x.snapTo(0f) // still here (dismiss refused): come back
                    }
                    x.value > threshold && onRight != null -> { back(); onRight() }
                    else -> back()
                }
            },
            onDragCancel = ::back,
        ) { change, dx ->
            change.consume()
            val next = x.value + dx
            val to = if (next > 0) (if (onRight == null) next * 0.2f else minOf(next, threshold * 1.4f)) else if (onLeft == null) next * 0.2f else next
            val nowPast = to < -threshold || to > threshold
            if (nowPast && !past) haptics.performHapticFeedback(HapticFeedbackType.SegmentFrequentTick)
            past = nowPast
            scope.launch { x.snapTo(to) }
        }
    }.graphicsLayer {
        translationX = x.value
        if (x.value < 0) alpha = 1f - (-x.value / size.width).coerceIn(0f, 1f) * 0.9f // fades as it leaves
    }
}

/** Thin wifi fan or phone-signal bars; arcs/bars above [level] (0–3) are faint. Offline: faint bars crossed out. */
@Composable
private fun NetIcon(kind: Int, level: Int, color: Color, modifier: Modifier) = Canvas(modifier) {
    val w = size.width
    val h = size.height
    val sw = 1.4.dp.toPx()
    val faint = color.copy(alpha = 0.3f)
    if (kind == NET_WIFI || kind == NET_OTHER) {
        val c = Offset(w / 2, h * 0.82f)
        drawCircle(color, sw * 0.9f, c)
        for (i in 1..3) {
            val r = h * 0.22f * i
            drawArc(if (i <= level || kind == NET_OTHER) color else faint, 225f, 90f, false, Offset(c.x - r, c.y - r), Size(r * 2, r * 2), style = Stroke(sw, cap = StrokeCap.Round))
        }
    } else {
        // four rising bars (strokes), filled up to the level; lowest one always on when connected
        for (i in 0 until 4) {
            val x = w * (0.2f + i * 0.2f)
            val top = h * (0.72f - i * 0.16f)
            val on = kind == NET_CELL && i <= level
            drawLine(if (on) color else faint, Offset(x, h * 0.82f), Offset(x, top), sw * 1.3f, StrokeCap.Round)
        }
        if (kind == NET_NONE) drawLine(color, Offset(w * 0.12f, h * 0.18f), Offset(w * 0.88f, h * 0.86f), sw, StrokeCap.Round)
    }
}

/** Hand-drawn thin bell (sound), bell with a slash (silent), or phone with waves (vibrate) — matches the Jost strokes. */
@Composable
private fun RingerIcon(mode: Int, color: Color, modifier: Modifier) = Canvas(modifier) {
    val w = size.width
    val h = size.height
    val stroke = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    if (mode == AudioManager.RINGER_MODE_VIBRATE) {
        drawRoundRect(color, Offset(w * 0.34f, h * 0.14f), Size(w * 0.32f, h * 0.72f), CornerRadius(w * 0.06f), style = stroke)
        listOf(0.16f, 0.06f).forEachIndexed { i, x ->
            val y0 = h * (0.34f - i * 0.08f); val y1 = h * (0.66f + i * 0.08f)
            drawLine(color, Offset(w * x + w * 0.04f, y0), Offset(w * x + w * 0.04f, y1), stroke.width, StrokeCap.Round)
            drawLine(color, Offset(w * (1 - x) - w * 0.04f, y0), Offset(w * (1 - x) - w * 0.04f, y1), stroke.width, StrokeCap.Round)
        }
    } else {
        val bell = Path().apply {
            moveTo(w * 0.2f, h * 0.72f)
            lineTo(w * 0.8f, h * 0.72f)
            quadraticTo(w * 0.7f, h * 0.62f, w * 0.7f, h * 0.45f)
            cubicTo(w * 0.7f, h * 0.22f, w * 0.3f, h * 0.22f, w * 0.3f, h * 0.45f)
            quadraticTo(w * 0.3f, h * 0.62f, w * 0.2f, h * 0.72f)
            close()
        }
        drawPath(bell, color, style = stroke)
        drawLine(color, Offset(w * 0.5f, h * 0.18f), Offset(w * 0.5f, h * 0.24f), stroke.width, StrokeCap.Round)
        drawLine(color, Offset(w * 0.43f, h * 0.82f), Offset(w * 0.57f, h * 0.82f), stroke.width, StrokeCap.Round)
        if (mode == AudioManager.RINGER_MODE_SILENT) drawLine(color, Offset(w * 0.18f, h * 0.15f), Offset(w * 0.82f, h * 0.88f), stroke.width, StrokeCap.Round)
    }
}
