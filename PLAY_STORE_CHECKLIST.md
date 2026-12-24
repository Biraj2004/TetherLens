# Google Play Store Readiness Checklist (`dev.biraj.tetherlens`)

Use this checklist whenever you decide to submit TetherLens to Google Play Console. Everything below is already configured in the repository so the binary is ready without code changes.

## 1. Binary & Technical Compliance
- **Application ID:** `dev.biraj.tetherlens`
- **Target API:** `36` (`compileSdk = 36`, `targetSdk = 36`), **Min API:** `26`
- **Build Artifact:** `.\gradlew.bat bundleRelease` produces the Android App Bundle (`.aab`) with R8 minification & resource shrinking (`isMinifyEnabled = true`, `isShrinkResources = true`).
- **Signing:** Sign the `.aab` using your Play App Signing upload key in Android Studio or via Gradle signing environment variables (keystore files stay local and are `.gitignore`d).

## 2. Permissions & Manifest Audit
- **`android.permission.ACCESS_NETWORK_STATE`**: Normal permission only, used strictly to show active Cellular / Wi-Fi / VPN upstream state on-device.
- **No `INTERNET` Permission**: Intentionally omitted from [`app/src/main/AndroidManifest.xml`](./app/src/main/AndroidManifest.xml).
- **No Root / No Private API Bypass / No Telemetry**: All Intent launches use documented `Settings` actions with safe package fallbacks; optional Shizuku integration is user-triggered only (`<queries>` declares `moe.shizuku.privileged.api`).
- **`android:allowBackup="false"`**: Prevents inadvertent backup of app state.

## 3. Data Safety & Policy Forms (Play Console Inputs)
- **Does your app collect or share any of the required user data types?** -> **No** (`None collected`, `None shared`).
- **Public Privacy Policy URL:** `https://biraj2004.github.io/TetherLens/privacy.html`
- **Terms of Use URL:** `https://biraj2004.github.io/TetherLens/terms.html`
- **Legal & Upstream Credits URL:** `https://biraj2004.github.io/TetherLens/legal.html`
- **Play Feature Graphic / Social Preview:** [`docs/og-image.png`](./docs/og-image.png) (`1200x630`), **Hi-Res App Icon:** [`docs/android-chrome-512x512.png`](./docs/android-chrome-512x512.png) (`512x512`).
