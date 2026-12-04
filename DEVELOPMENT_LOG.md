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

---

## Phase 1: Professional UI Design and Navigation

**Date:** 2026-12-04  
**Status:** Completed (Pending Git commit & Phase 2 approval)  
**Suggested Commit:** `feat: implement Phase 1 Material 3 UI and bottom navigation`

### What Was Implemented
1. **Bottom Navigation & Fragment Host:** Updated `MainActivity.java` and `activity_main.xml` with `FragmentContainerView` and Material 3 `BottomNavigationView` (`res/menu/bottom_nav_menu.xml`) switching between 4 Java Fragments (`HomeFragment`, `DictionaryFragment`, `MyWordsFragment`, `PracticeFragment`) while preserving state across rotation.
2. **Design System & Reusable Components:**
   - Added `res/values/styles.xml` for consistent typography and `Widget.FluentPath.Card`.
   - Added 15 vector icon drawables and 5 rounded pill/gradient drawables (`bg_hero_card.xml`, `bg_pill_*`, `bg_icon_circle_teal.xml`).
   - Created reusable `item_word_card.xml` and `SampleWordAdapter.java` (`androidx.recyclerview:recyclerview:1.4.0`), shared by both Home and My Words screens.
   - Created `SampleWord.java` and `SampleDataProvider.java` strictly for Phase 1 UI preview data.
3. **Four Core Screens:**
   - **Home (`HomeFragment` + `fragment_home.xml`):** Greeting header, Navy-to-Teal hero card with `LinearProgressIndicator`, streak & saved stats cards, and sample daily words `RecyclerView`.
   - **Dictionary (`DictionaryFragment` + `fragment_dictionary.xml`):** Search bar, sample word chips, detailed word card (pronunciation, part of speech, meaning, example, synonyms, antonyms), and an on-demand **Translate** toggle panel (kept hidden until clicked).
   - **My Words (`MyWordsFragment` + `fragment_my_words.xml`):** Real-time text filter, single-selection `ChipGroup` (`All`, `Bookmarked`, `Difficult`, `Learned`), `RecyclerView`, live count label, and empty state view.
   - **Practice (`PracticeFragment` + `fragment_practice.xml`):** Daily revision challenge banner and 4 exercise mode cards (Multiple Choice, Flashcards, Fill in the Blanks, Word Matching).

### Important Technical Decisions
- Used `BottomNavigationView` + `getSupportFragmentManager()` instead of complex XML navigation graphs so navigation logic stays transparent and easy to follow in Java.
- Avoided theme/fragment background overdraw by relying on `Theme.FluentPath`'s `android:colorBackground`.
- Used string resources with placeholders (`formatted="false"` where needed) so `./gradlew lintDebug` passes with zero errors.

### Errors Fixed
- Fixed `StringFormatInvalid` lint error on `practice_hero_stats` (`85% Sample Accuracy`) by setting `formatted="false"`.
- Fixed `SetTextI18n`, `HardcodedText`, and `Overdraw` lint warnings across layouts and `MyWordsFragment`.

### What I Learned
- How `FragmentContainerView` and `BottomNavigationView` work together in `MainActivity.java` using `savedInstanceState == null`.
- How `RecyclerView.Adapter` + `ViewHolder` + `LayoutInflater` recycle a single XML card (`item_word_card.xml`) across multiple screens.
- How `ChipGroup` and `TextWatcher` filter lists interactively in Java.

### Next Steps
- Review, test on an emulator or phone, and commit Phase 1 to GitHub.
- Begin **Phase 2: Daily Vocabulary Functionality** upon approval.
