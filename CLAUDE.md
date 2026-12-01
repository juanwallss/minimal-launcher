# CLAUDE.md

Guidance for Claude Code sessions working on this repo.

## What this is

**Minimal** — a personal, minimalist Android home-screen launcher (Kotlin + Jetpack Compose, one Activity).
Built for and installed on the owner's Samsung Galaxy (One UI, gesture navigation). The owner
speaks **Spanish** — reply in Spanish. Their phone UI is in **English**, so the launcher shows English there.

Look: near-black / warm off-white (follows the system dark/light mode), thin type (Jost by default), lowercase labels
(app names capitalized), grayscale icons by default, no chrome. Themes, painted/online wallpapers, icon styles and
text color are all opt-in on top of that. Keep every addition in that style: small text options
(`favorito · info · ocultar`) instead of buttons/dialogs, hand-drawn thin icons on `Canvas` (no icon library),
subtle animations. Avoid adding dependencies — the app uses only `activity-compose` + `compose-foundation`.

## Build, install, run

No standalone Java on the Mac — use Android Studio's JDK. SDK is at `~/Library/Android/sdk`.

```bash
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
./gradlew assembleDebug      # compile check
./gradlew installDebug       # build + install (emulator / quick checks)
./gradlew installFast        # owner's phone: R8 + not debuggable, debug-signed (installs over debug, keeps settings)
adb shell cmd package compile -m speed -f com.jparedes.minimallauncher   # then precompile: smooth from the first swipe
```

The phone is reached over **wireless debugging** (`~/Library/Android/sdk/platform-tools/adb`):
- `adb devices` / `adb mdns services` to find it. When it's
  missing, `adb kill-server && adb start-server` often fixes discovery, then `adb connect <ip:port from mdns>`.
- If it refuses the connection, the owner must re-pair (`adb pair IP:PORT` from the phone's "pair with code"
  dialog). **Never type the pairing code yourself** — the owner runs that command.
- With an installed-but-not-front launcher, `installDebug` still works; changes show next time they press Home.

There are no tests. "Done" for a change = `assembleDebug` compiles, `installDebug` succeeds, `adb logcat -d | grep FATAL`
is clean, and a commit. Say clearly when you could not see the change on screen.

## Working on the owner's real phone (important)

The phone is in daily use. Before **any** `adb shell input …` (tap/swipe/keyevent):
1. Check `adb shell dumpsys window | grep -m1 mCurrentFocus` contains `minimallauncher`; otherwise don't touch it
   (earlier, test swipes landed in WhatsApp).
2. Re-check between steps of a sequence; abort if focus changes.

Screenshots (`adb exec-out screencap -p`) of the real phone can show private notifications, apps and the
wallpaper. Prefer `uiautomator dump` text checks; if you need pixels, crop to the area you need, don't describe
personal content, and delete the image afterwards. Don't put the owner's app list or wallpaper in docs/README.

## Code map

| File | What's in it |
|---|---|
| `MainActivity.kt` | Everything on the home screen: state, layout layers, app list (all profiles via `LauncherApps`), letter bar, clock/status line, gestures, favorites (drag to reorder) + folders, app menu (shortcuts, rename, custom icon), notification rows (`swipeActions`, `NotificationCard`), recents, headphones music row, search (accent-folded, web + suggestions), icons (`iconOf`: styles, shapes, glyph tiles, icon packs, profile badges), widget area + system widget hosting, settings entry, animations helpers (`longPressFirst`, `alignInk`, `fadeEdges`). Palette/type tokens (`Bg`, `Fg`, `Accent` (theme color; `Fg` when no theme), `Dim`, `RowText`, `SmallText`, `TextShadow`, `Grayscale`) are `internal` top-level vals here. |
| `Settings.kt` | `Look` object (all user settings as Compose state + `load`/`save` to prefs; saved/built-in themes) and the settings screen (long-press the time): opaque, a category list (appearance · home · gestures · permissions) with per-category pages, live background preview, themes, icon packs, text color, blur/dim, phone wallpaper (home/lock via `WallpaperManager`), backup export/import, gesture app picker, permissions status, `hasUsageAccess()`, two-tap "reset to defaults" (`Look.reset`: keeps favorites, hidden apps, widgets), and the wallpaper browser UI at the end. |
| `Wallpapers.kt` | Wallhaven client (portrait, SFW, people/suggestive tags excluded), thumbnail cache, crop-to-screen save. The browser UI (`WallpaperBrowser`) is at the end of `Settings.kt`. |
| `Scenes.kt` | Wallpapers painted in code (dusk, night, dunes, waves, street) for the built-in themes; written to `background.jpg`. Debug: `--es apply_theme builtin:dusk`. |
| `IconPacks.kt` | Third-party icon packs: finds installed packs, parses `appfilter.xml`, returns a pack's icon for a component. |
| `NativeWidgets.kt` | Built-in widget pages: agenda (calendar), music (media sessions + seekable progress + drawn controls), weather (Open-Meteo, coarse location). `NativeWidget` enum. |
| `WidgetHost.kt` | `AppWidgetHost` subclass + host view that detects long-press and swipes on top of other apps' widgets. |
| `LockService.kt` | Accessibility service used only for double-tap-to-lock (`GLOBAL_ACTION_LOCK_SCREEN`). |
| `NotificationDots.kt` | Notification listener: which packages have notifications (dots, `• n` count), plus in-memory chat `Message`s (reply action, app actions, system smart replies from `Ranking`) and `reply`/`send` helpers — also grants media-session access for the music widget. |
| `MessageCard.kt` | Home-view card for the newest chat notification (non-favorite apps), `NotificationCard` (a favorite's notification opened in its row) and the shared `ReplyField`. Debug: `--ez msg_test true` shows a fake chat. |
| `Clocks.kt` | `ClockStyle` + `ClockFace`: thin, bold, day, split, analog, stacked, day progress, binary, rings, orbit, dots, horizon (`timeBelow` = no digits, time goes to the line under it). Debug extras: `--ei clock_style N`, `--es theme sea`, `--ez bar_left true`. |
| `Onboarding.kt` | First-run intro (welcome · make it home via `RoleManager` · how it works · optional permissions). Shown while `Look.onboarded` is false. Debug: `--ez onboarding true` shows it, `false` skips it. |
| `res/values/strings.xml` + `values-es/` | **Every visible string**, English base + Spanish. Add new strings to both. |
| `res/values/themes.xml` | Transparent window theme — see gotchas. |

## Data & settings

All in `SharedPreferences("launcher")`: `favOrder` (ordered favorites), `hidden`, `pages` (widget area, see below),
`recent` (launcher-opened history), `recentClearedAt` / `rd:<pkg>` (recents clearing cut-offs), `weather` (cached
JSON), `lastPlayer`, and the `Look` keys (`bg`, `bgDim` 80–98, `bgGray`, `clockSize`, `textSize`, `clock24`,
`barBottom`, `barLeft`, `barHaptics` (0–3), `onboarded`, `font` (index in `FONTS`: jost, fraunces, jetbrains mono, space grotesk, outfit, urbanist, manrope, montserrat, raleway, comfortaa — `Thin` returns the chosen one), `infoOff` (comma list of what's hidden under the time — stored as OFF so new items appear by default; old `info` key migrated), `theme` (none|wall|amber|sage|sea|rose|lilac), `showRecents`, `showMessages`, `showWidgets`, `hideStatusBar` (default true), `blur` (dp, 0–40), `textColor` (ARGB, 0 = auto; off inside settings via `LocalPlainText`), `iconPack` (package; `IconPacks.kt` reads its appfilter), `webSuggest` (Google suggestions while searching), `musicOnHeadphones`, `veilSide` (veil strongest behind the text), `gradDim` (gradient darkening), `scene` (painted wallpaper in use), `name:<appId>` (custom names), `lastPlayer`, `g_<gesture>`). Photo background is copied to `filesDir/background.jpg`. Saved themes: `themes` (JSON list of id · name · `Look.snapshot()` values); each theme with a photo keeps its own copy in `filesDir/themes/<id>.jpg`; built-in ones live in `Look.BUILTIN_THEMES`.

Folders: `folders` (JSON `{id: {name, apps:[ids]}}`), listed in `favOrder` as `folder:<id>`. Custom names: `name:<appId>`.
Custom icons: `filesDir/icons/<sanitized id>.png`. Apps from other profiles (work, Private space, dual apps) have ids
ending in `@<user serial>` and open through `LauncherApps`. Backup (settings → home) = every pref + custom icons as JSON.

Widget area pages are strings: `w:<appWidgetId>` (other apps' widgets) or `n:agenda|n:music|n:weather` (built-in).
Gesture actions: `none|lock|notifications|search|camera|torch|app:<pkg>/<activity>`.

## Gotchas (each one was a real bug)

- **Window must be transparent from creation** (`@style/Launcher`). The system-wallpaper background only toggles
  `FLAG_SHOW_WALLPAPER` at runtime. Switching pixel format at runtime made every frame paint over the last (ghosting).
- **Letter bar never selects on touch-down**: only on tap-release or when sliding *along* the strip. Otherwise the
  system back gesture (right edge) flashes a letter. Closures in `pointerInput(letters)` see stale `selected` — track
  locally.
- **Long-press on built-in widget pages** uses `longPressFirst` (Initial pass), because the pages' own clickables
  consume the touch first. Other apps' widgets report gestures through `GestureWidgetView` (they swallow touches, so
  Compose never sees them).
- Font side bearing makes the big thin clock look indented: `alignInk` measures real ink bounds and offsets text.
- `SET_ALARM` permission is needed for Samsung's clock to accept `ACTION_SHOW_ALARMS`.
- `ACCESSIBILITY` / notification access / usage access / calendar / location are user-granted; never toggle them via
  adb — send the user to the right settings screen instead.
- **Keep `onResume` cheap** (it runs on every Home press): the app list is rebuilt only when `LauncherApps`
  reports a package change (`packageWatcher`), and recents read usage events incrementally off the main thread.
- Respect system animation scale (Compose does by default); keep animations short (≤ ~450 ms).

## Conventions

- Commit after each change (`git -c user.name="Juan Paredes" commit`), messages in English, one line + body.
- Prefer small, surgical edits; the owner tests on-device and iterates fast.
- README.md (Spanish) documents gestures/permissions for the owner; update it when user-facing behavior changes
  significantly. Screenshots in `docs/` must not show personal data — take them on the `Medium_Phone` emulator with sample apps
  (450 px wide). Recipe: debug build, seed `favOrder` / `folders` / `hidden` in `shared_prefs/launcher.xml` with
  `run-as`, hide the emulator's dev apps, SystemUI demo mode for a clean status bar, `--es apply_theme builtin:<id>`.

## Releases

`./gradlew assembleRelease` → minified APK signed with the keystore that `keystore.properties` (git-ignored) points to;
the keystore lives outside the repo (`~/.android-keystores/`). **Never commit either.** Bump `versionCode` +
`versionName` in `app/build.gradle.kts`, then a GitHub release `vX.Y.Z` with `minimal-X.Y.Z.apk` attached
(repo `juanwallss/minimal-launcher`, private; use that account's token: `GH_TOKEN=$(gh auth token --user juanwallss)`).
Release builds can't update a debug install (different signature): uninstall first.

**Every push to GitHub ships a release** — people download from Releases → latest, so it must never lag `master`:
1. Bump `versionCode` (+1) and `versionName` (patch for fixes, minor for features) in `app/build.gradle.kts`; commit.
2. `./gradlew assembleRelease`; check it's signed with the release key
   (`apksigner verify --print-certs`, SHA-256 `5f32cb04…fcd97`) — a different key breaks updates over older installs.
3. `git push`, then `gh release create vX.Y.Z app/build/outputs/apk/release/app-release.apk#minimal-X.Y.Z.apk
   --title "Minimal X.Y.Z" --notes …` (notes in Spanish: what's new since the last release, and that it installs on
   top of the previous one without losing settings). Attach the APK as `minimal-X.Y.Z.apk`.
4. `./gradlew installFast` (+ `adb shell cmd package compile -m speed -f com.jparedes.minimallauncher`) on the owner's phone so it
   runs the same code at release speed (the phone has the debug-signed install; a release build can't update it).
