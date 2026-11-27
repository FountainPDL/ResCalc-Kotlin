# ResCalc Kotlin
Native Android resolution utility built in Kotlin and Jetpack Compose.

## Features
- Resolution inputs and aspect ratio recognition
- Pixel-density estimate from diagonal size
- Preset resolutions for common screens
- Scale variants (75%, 50%, 25% smaller; original; 25%, 50%, 100%, 200% larger)
- Percent increase/decrease helper
- Percentage comparison against a new resolution
- Recent calculation history (session state)
- GitHub Actions debug APK build

## Build
Run `gradle assembleDebug`. GitHub Actions builds the APK on push to `main`.

This project is a Kotlin-native rewrite inspired by the feature set in the original ResCalc web app.
