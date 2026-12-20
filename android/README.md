# E-Shopmine Android

Native Kotlin + Jetpack Compose implementation of the E-Shopmine transaction manager built inside `android/` per `Android-Plan.pdf`, without modifying `backend/` or `Frontend/`.

## Configuration

Base URLs default in `gradle.properties` and can be overridden in `android/local.properties` or via `-P`:

- `ESHOPMINE_DEBUG_API_URL` (default: `http://10.0.2.2:8000/`)
- `ESHOPMINE_RELEASE_API_URL` (default: `https://e-shopmine-api.onrender.com/`)

Trailing slashes are normalized automatically in `app/build.gradle.kts`. Cleartext HTTP is permitted only in the `debug` build type (`src/debug/res/xml/network_security_config.xml`) for `10.0.2.2`, `localhost`, and `127.0.0.1`.

## Opening & Building

1. Open the `android/` directory in Android Studio (Meerkat+ / JDK 17+) to download Gradle (`8.11.1`) and sync dependencies, or run `gradle wrapper` from `android/` if Gradle is installed globally.
2. Run unit & `MockWebServer` contract tests:
   ```bash
   ./gradlew testDebugUnitTest
   ```
3. Build debug APK:
   ```bash
   ./gradlew assembleDebug
   ```
4. Run instrumented Compose UI tests (with an emulator/device connected):
   ```bash
   ./gradlew connectedDebugAndroidTest
   ```

## Fonts & Branding Assets

- The in-app navbar and login header reuse `Frontend/src/assets/logo.png` copied to `app/src/main/res/drawable-nodpi/brand_logo.png`.
- Launcher and Android 12+ splash screen drawables use scalable vector assets (`ic_launcher_foreground.xml`, `ic_splash_brand.xml`) sized for the `66dp` safe zone.
- Typography mirrors the web app's effective rendering (`SansSerif`, `Serif`, `Monospace`). To bundle `Inter` and `Playfair Display`, drop static `.ttf` weights into `app/src/main/res/font/` and reference them in `ui/theme/Type.kt`.
