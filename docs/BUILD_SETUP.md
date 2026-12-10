# Build and Signing Setup

## Android foundation
- Native Kotlin / Jetpack Compose.
- `applicationId`: `com.example.sitelead`
- `versionCode`: 1
- `versionName`: `0.1.0-foundation`
- `minSdk`: 26; `targetSdk`: 35; compile SDK 35.
- CI build number is injected from `GITHUB_RUN_NUMBER` and displayed in the app. Local builds display Build #1.

## GitHub Actions secrets required before signed CI release
Configure these four repository Actions secrets:
1. `SITELEAD_KEYSTORE_BASE64`
2. `SITELEAD_KEYSTORE_PASSWORD`
3. `SITELEAD_KEY_ALIAS`
4. `SITELEAD_KEY_PASSWORD`

The workflow intentionally fails before release assembly if any secret is missing. It does not fall back to debug signing. Keep the same keystore and alias for all future updates. Increment `versionCode` on each distributable release.

## Local development
Use JDK 17 and Android SDK 35:
```bash
gradle testDebugUnitTest
gradle assembleDebug
```

## Current scope
The first milestone is a navigation and design-system foundation only. It is not yet a data-entry or operational release. No Room database has been introduced in this milestone; when it is added, every schema upgrade must have an explicit migration and tests. Never use destructive migration fallback.
