# FluentPath — Development Log

A chronological record of what was built, key Android/Kotlin concepts learned, issues resolved, and Git commits per phase.

---

## Phase 0: Project Setup and Documentation

**Date:** 2026-12-04  
**Status:** Completed  
**Planned Commit:** `chore: initialize FluentPath project and documentation`

### What Was Implemented
1. **Inspected Existing Project:** Found an empty workspace containing only `.git/` (branch `main`, remote `origin` pointing to `FluentPath.git`) and `.idea/` IDE metadata.
2. **Initialized Project Structure:** Generated a modern Kotlin + Jetpack Compose + Material 3 project using the official `empty-activity` template with:
   - Application ID & Package Name: `com.ahsan.fluentpath`
   - Minimum SDK: `24` (Android 7.0)
   - Compile & Target SDK: `37` (matching the locally installed `android-37.0` SDK platform)
   - Gradle `9.1.0`, Android Gradle Plugin `9.0.1`, Kotlin `2.3.20`, Compose BOM `2026.03.01`, Navigation 3 `1.0.1`
3. **Updated `.gitignore`:** Added rules for `.kotlin/`, `out/`, `*.apk`, `*.aab`, `*.ap_`, `*.jks`, `*.keystore`, and `secrets.properties` to prevent committing build outputs or credentials.
4. **Created Documentation:** Added `README.md`, `PROJECT_ROADMAP.md`, and `DEVELOPMENT_LOG.md`.
5. **Verified Build & Unit Tests:** Ran `./gradlew assembleDebug testDebugUnitTest` — build and unit tests succeeded.

### Key Concepts Covered
- Role of `settings.gradle.kts`, root `build.gradle.kts`, `app/build.gradle.kts`, and `gradle/libs.versions.toml` (Version Catalog).
- Purpose of `AndroidManifest.xml`, `MainActivity.kt`, and `res/` resources.
- How Jetpack Compose renders UI declaratively via `setContent { ... }` without XML layout files.
- Difference between `minSdk`, `compileSdk`, and `targetSdk`.

### Notes & Observations
- Gradle printed a benign compatibility warning because AGP `9.0.1` was tested up to SDK `36.1` while the local SDK has `android-37.0` installed. Build and unit tests pass cleanly.
- The generated template includes a small text mismatch in `app/src/androidTest/.../MainScreenTest.kt` (`"Hello $it!"` vs `"Hello $name !"` in `MainScreen.kt`); this placeholder screen will be replaced in Phase 1.
