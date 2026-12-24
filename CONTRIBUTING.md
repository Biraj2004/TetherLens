# Contributing to TetherLens

Thank you for helping improve USB tethering diagnostics across Android devices and desktop hosts!

## Development Prerequisites
- JDK 17+ (Temurin 21 LTS verified)
- Android SDK 36 (`compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`)
- Node.js 20+ (only if rebuilding the `docs/` Tailwind CSS v4 stylesheet)

## Running Tests & Lint
```bash
./gradlew testDebugUnitTest lintDebug assembleDebug
```

## Code Standards
- Keep `UsbTetherAnalyzer` pure Kotlin (zero Android framework imports) so every diagnostic verdict stays 100% unit-tested.
- Never add `android.permission.INTERNET` or analytics SDKs.
- Follow edge-to-edge WindowInsets guidelines (`Scaffold` `innerPadding`, no double padding).
