# Insta Opener — Android WebView App

A lightweight Android app that wraps Instagram's mobile web version, with your own
custom **Name + URL shortcut buttons** that instantly load any page (profile, reel,
hashtag, DM inbox, etc.) inside the app.

## Features
- Loads `instagram.com` with a mobile user agent (proper mobile layout, not desktop site)
- Persistent login/cookies — log in once, stays logged in
- **Instant link opener bar**: tap `+` to add a shortcut (e.g. Name: `Profile`,
  URL: `https://instagram.com/yourname`), tap it anytime to jump straight there
- Long-press a shortcut to delete it
- Back / forward / home / refresh toolbar
- Pull-to-refresh
- Loading progress bar
- Downloads (images/videos) save via Android's Download Manager
- Double-back-press to exit (prevents accidental closes)
- Dark, glassmorphic UI matching Instagram's gradient branding

## How to build the APK

You'll need **Android Studio** (free, from developer.android.com) on a PC — this
project won't build purely inside Termux since it needs the full Android SDK/Gradle
toolchain and emulator/device tooling.

1. Install Android Studio.
2. Open Android Studio → `Open` → select this `InstaOpener` folder.
3. Let Gradle sync (it will download dependencies automatically — needs internet).
4. Plug in your Android phone (USB debugging enabled) or use an emulator.
5. Click the green **Run ▶** button, or `Build > Build Bundle(s)/APK(s) > Build APK(s)`
   to get an installable `.apk` in `app/build/outputs/apk/debug/`.
6. Transfer that APK to your phone and install it (allow "install unknown apps" if asked).

## Customizing
- **Package name**: change `applicationId`/`namespace` in `app/build.gradle` and the
  Kotlin package folder if you want your own branding (e.g. `com.errorxff.yourapp`).
- **App icon**: right-click `res` in Android Studio → `New > Image Asset` to generate
  a launcher icon (none is bundled by default, so Android will use a system default
  until you add one).
- **Default shortcuts**: edit `defaultShortcuts` in `ShortcutStore.kt` to pre-load
  your own set of buttons on first install.
- **Colors/theme**: all glass/gradient colors live in `res/values/colors.xml`.

## Project structure
```
app/src/main/java/com/errorxff/instaopener/
  MainActivity.kt      - WebView, toolbar, downloads, back button handling
  ShortcutModel.kt     - simple Name/URL data class
  ShortcutStore.kt     - saves/loads your shortcuts (SharedPreferences + JSON)
  ShortcutAdapter.kt   - RecyclerView adapter for the shortcut button bar
app/src/main/res/layout/
  activity_main.xml        - main screen layout
  item_shortcut.xml        - one shortcut chip/button
  dialog_add_shortcut.xml  - "add shortcut" popup form
```

## Notes
- Instagram may occasionally show a "use the app" banner on the mobile site — this is
  normal for any WebView wrapper and not something this app controls.
- This uses Instagram's public web interface as-is; it doesn't use any private/undocumented
  API, so it should keep working as long as Instagram's mobile site does.
