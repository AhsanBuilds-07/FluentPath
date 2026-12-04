# FluentPath — Development Log

A chronological record of project milestones, technical decisions, files changed, issues resolved, and learning notes.

---

## Phase 0: Project Reset, Java/XML Setup, Documentation & Build Verification

**Date:** 2026-12-04  
**Status:** Completed (Pending Git commit & Phase 1 approval)  
**Suggested Commit:** `chore: reset FluentPath to Java and XML foundation`

### What Was Implemented
1. **Inspected Existing Project:** Identified the previous Kotlin + Jetpack Compose setup (`app/src/main/kotlin/`, Kotlin tests, Compose BOM, Navigation 3, and `.kts` build scripts) while confirming `.git/` history (`89b31f1`) and remote `origin` were intact.
2. **Safe Reset to Java + XML:** Removed all `.kt` source/test files, `.kotlin/` cache, and `.kts` build scripts without touching `.git/`.
3. **Rebuilt Gradle & Project Structure:**
   - Created Groovy-based `settings.gradle`, `build.gradle`, `app/build.gradle`, and updated `gradle/libs.versions.toml` with pure Android Views dependencies (`appcompat`, `material`, `activity`, `constraintlayout`, `junit`, `ext-junit`, `espresso-core`).
   - Created `app/proguard-rules.pro`.
   - Created `MainActivity.java`, `activity_main.xml`, `colors.xml`, `ExampleUnitTest.java`, and `ExampleInstrumentedTest.java`.
   - Updated `themes.xml`, `strings.xml`, and `AndroidManifest.xml` for Material Design 3 (`Theme.Material3.Light.NoActionBar`) and FluentPath's Navy/Teal/Mint palette.
4. **Documentation:** Rewrote `README.md`, `PROJECT_ROADMAP.md`, and `DEVELOPMENT_LOG.md` to match the Java + XML architecture.
5. **Verified Build:** Ran `./gradlew clean assembleDebug testDebugUnitTest` — **BUILD SUCCESSFUL**.

### Files Removed
- `app/src/main/kotlin/**` (`MainActivity.kt`, `Navigation.kt`, `NavigationKeys.kt`, `DataRepository.kt`, `MainScreen.kt`, `MainScreenViewModel.kt`, `Color.kt`, `Theme.kt`, `Type.kt`)
- `app/src/test/kotlin/**` (`MainScreenViewModelTest.kt`)
- `app/src/androidTest/kotlin/**` (`MainScreenTest.kt`)
- `build.gradle.kts`, `settings.gradle.kts`, `app/build.gradle.kts`
- `.kotlin/` cache directory

### Files Created or Updated
- `build.gradle`, `settings.gradle`, `app/build.gradle`, `gradle/libs.versions.toml`, `app/proguard-rules.pro`
- `app/src/main/java/com/ahsan/fluentpath/MainActivity.java`
- `app/src/main/res/layout/activity_main.xml`
- `app/src/main/res/values/colors.xml`, `themes.xml`, `strings.xml`
- `app/src/main/AndroidManifest.xml`
- `app/src/test/java/com/ahsan/fluentpath/ExampleUnitTest.java`
- `app/src/androidTest/java/com/ahsan/fluentpath/ExampleInstrumentedTest.java`
- `README.md`, `PROJECT_ROADMAP.md`, `DEVELOPMENT_LOG.md`

### Important Technical Decisions
- Chose **Groovy Gradle scripts (`build.gradle`, `settings.gradle`)** and removed all Kotlin plugins/dependencies so the codebase is 100% Java + XML with zero Kotlin/Compose artifacts.
- Set up **Material Design 3** (`Theme.Material3.Light.NoActionBar`) with FluentPath's palette directly in `colors.xml` and `themes.xml`.
- Replaced `paddingHorizontal` / `layout_marginHorizontal` (API 26+) in `activity_main.xml` with `paddingStart`/`paddingEnd`/`paddingTop`/`paddingBottom` and `layout_marginStart`/`layout_marginEnd` so the layout respects `minSdk = 24`.

### Errors / Warnings Encountered
- Initial XML layout used API 26 attributes (`paddingHorizontal`, `layout_marginHorizontal`), which we updated to `Start`/`End`/`Top`/`Bottom` attributes for full API 24 compatibility.
- AGP `9.0.1` prints a non-blocking compatibility warning for `compileSdk 37` (tested up to `36.1`), which does not affect compilation or testing.

### What I Learned
- How a Java-based Android app connects `MainActivity.java` to `activity_main.xml` via `setContentView(R.layout.activity_main)`.
- Why `AppCompatActivity`, Material Components (`com.google.android.material:material`), and `ConstraintLayout` are needed in an Empty Views Activity project.
- How `colors.xml` and `themes.xml` define reusable Material 3 design tokens across the app.

### Next Steps
- Review and commit Phase 0 changes to GitHub.
- Begin **Phase 1: Professional UI Design and Navigation** upon approval.
