# FluentPath

**FluentPath** is a personal Android English-learning application built with **Kotlin**, **Jetpack Compose**, and **Material 3**. It is designed to help learners build everyday English vocabulary, understand unfamiliar words with Indian-language translations, revise saved words, practice with quizzes, and eventually converse with an AI English tutor.

---

## Problem Statement

Many English learners struggle to retain new vocabulary because dictionary apps and study tools are disconnected:
- Looking up a word once does not help long-term retention.
- Learners often need simple English explanations first, with regional/Indian-language translations available on demand rather than as a crutch.
- Most apps require manual effort to organize daily learning sets, track progress, and revise older words consistently.

---

## Project Objectives

1. Deliver a clean, distraction-free, premium mobile experience for daily English learning.
2. Provide **10 curated intermediate-level everyday words per day**, stored automatically and never repeated.
3. Build a smart dictionary that prioritizes simple English definitions and reveals Indian-language translations on demand.
4. Maintain a searchable, date-organized vocabulary history with bookmarks and difficult-word collections.
5. Reinforce learning through interactive quizzes, flashcards, spaced repetition, and daily reminders.
6. Expand into AI-powered English conversation and speech/pronunciation practice in later phases.
7. Build the project step-by-step using clean, maintainable, beginner-friendly Kotlin and Jetpack Compose architecture.

---

## Planned Features

- **Module A — Daily Vocabulary:** 10 daily intermediate-level English words with pronunciation, part of speech, simple English meaning, real-life example sentence, synonyms, antonyms, common phrases, audio pronunciation, learned status, and bookmarks.
- **Module B — Smart Dictionary:** Search English words for simple meanings, pronunciation, examples, synonyms, and antonyms, plus an on-demand **Translate** action supporting Hindi, Gujarati, Kannada, Marathi, Bengali, Tamil, Telugu, Malayalam, Punjabi, Urdu, Odia, and Assamese.
- **Module C — Vocabulary History ("My Words"):** Automatic date-based saving, calendar/date history, search, favourites, difficult words, and revision.
- **Module D — Practice & Quizzes:** Multiple-choice questions, meaning guessing, fill-in-the-blanks, word matching, sentence building, flashcards, spaced repetition, and score/streak tracking.
- **Module E — AI English Tutor (Future Phase):** Conversational AI chatbot via a secure backend (no API keys in the APK), grammar correction, sentence improvement, topic-based chats, and interview practice.
- **Module F — Speaking & Pronunciation (Future Phase):** Speech-to-text input, spoken sentence analysis, and pronunciation practice.

---

## Technology Stack

Dependencies are added **only when required by the active phase**.

| Layer | Technology | Status |
| :--- | :--- | :--- |
| **Language** | Kotlin (`2.3.20`) | Configured (Phase 0) |
| **UI Toolkit** | Jetpack Compose (BOM `2026.03.01`) | Configured (Phase 0) |
| **Design System** | Material 3 | Configured (Phase 0) |
| **Navigation** | Jetpack Navigation 3 (`1.0.1`) | Configured (Phase 0) |
| **Build System** | Gradle (`9.1.0`) & AGP (`9.0.1`) | Configured (Phase 0) |
| **Local Database** | Room | Planned (Phase 3) |
| **Networking** | Retrofit | Planned (Phase 4) |
| **Preferences** | DataStore | Planned (Phase 5/6) |
| **Background Work** | WorkManager | Planned (Phase 6) |
| **AI Backend** | Secure REST/HTTPS Backend | Planned (Phase 7) |
| **Speech Input** | Android `SpeechRecognizer` | Planned (Phase 8) |

---

## Project Architecture

FluentPath follows a straightforward, layered Android architecture without overengineering:

- **UI Layer (`ui/`):** Jetpack Compose screens, reusable components, Material 3 theme, and `ViewModel` classes holding UI state (`StateFlow`).
- **Navigation (`Navigation.kt`, `NavigationKeys.kt`):** Type-safe screen navigation using Navigation 3.
- **Data Layer (`data/`):** Repositories that provide data to ViewModels. Starts with in-memory/sample data in early phases and connects to Room (local storage) and Retrofit (network APIs) in later phases.
- **Domain/Model Layer (`model/`, added in Phase 2):** Plain Kotlin data classes representing vocabulary words, dictionary entries, and quiz items.

---

## Folder Structure

### Current Structure (Phase 0)

```text
FluentPath/
├── app/
│   ├── build.gradle.kts              # App module Gradle configuration & dependencies
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml   # App metadata, launcher activity, permissions
│       │   ├── kotlin/com/ahsan/fluentpath/
│       │   │   ├── MainActivity.kt   # Single-activity entry point for Compose
│       │   │   ├── Navigation.kt     # Navigation graph (NavDisplay)
│       │   │   ├── NavigationKeys.kt # Type-safe navigation route keys
│       │   │   ├── data/
│       │   │   │   └── DataRepository.kt
│       │   │   └── ui/
│       │   │       ├── main/
│       │   │       │   ├── MainScreen.kt
│       │   │       │   └── MainScreenViewModel.kt
│       │   │       └── theme/
│       │   │           ├── Color.kt
│       │   │           ├── Theme.kt
│       │   │           └── Type.kt
│       │   └── res/                  # App icons, strings, XML themes
│       ├── test/                     # Local JVM unit tests
│       └── androidTest/              # On-device Compose UI tests
├── gradle/
│   ├── libs.versions.toml            # Centralized dependency & plugin versions
│   └── wrapper/                      # Gradle wrapper scripts & properties
├── build.gradle.kts                  # Root Gradle plugin declarations
├── settings.gradle.kts               # Repository sources & included modules
├── gradle.properties                 # Gradle & AndroidX build flags
├── README.md
├── PROJECT_ROADMAP.md
└── DEVELOPMENT_LOG.md
```

### Target Structure (Planned Across Phases 1–9)

As features are implemented, `app/src/main/kotlin/com/ahsan/fluentpath/` will grow cleanly into:
- `model/` — Data models (`Word`, `DictionaryEntry`, `QuizQuestion`, etc.)
- `data/local/` — Room entities, DAOs, database, DataStore preferences
- `data/remote/` — Retrofit API services and DTOs
- `data/repository/` — Repositories coordinating local & remote data
- `ui/theme/` — FluentPath Navy/Teal Material 3 palette & typography
- `ui/components/` — Reusable cards, badges, audio buttons, search bars
- `ui/screens/` — `home/`, `daily/`, `dictionary/`, `mywords/`, `practice/`, `tutor/`, `speaking/`
- `worker/` — WorkManager background tasks (daily reminders & daily word refresh)

---

## Development Phases

See [PROJECT_ROADMAP.md](PROJECT_ROADMAP.md) for detailed checklists and current status.

- **Phase 0:** Project Setup and Documentation *(Completed)*
- **Phase 1:** Premium UI and Navigation
- **Phase 2:** Daily Vocabulary Logic
- **Phase 3:** Room Database
- **Phase 4:** Dictionary Integration
- **Phase 5:** Revision and Quiz System
- **Phase 6:** Notifications
- **Phase 7:** AI English Tutor
- **Phase 8:** Speaking and Pronunciation
- **Phase 9:** Final Testing and APK

---

## Installation Instructions (Development)

### Prerequisites
- **OS:** Ubuntu 24.04 (or Linux/macOS/Windows)
- **Android Studio:** Latest stable release
- **JDK:** Java 17 (configured in project toolchain)
- **Android SDK:** Compile SDK 37, Minimum SDK 24 (Android 7.0+)

### Setup Steps
1. Clone the repository:
   ```bash
   git clone https://github.com/AhsanBuilds-07/FluentPath.git
   cd FluentPath
   ```
2. Open the `FluentPath` folder in **Android Studio**.
3. Wait for Gradle Sync to finish.
4. Build from the terminal at any time to verify:
   ```bash
   ./gradlew assembleDebug
   ```

---

## How to Run the Application

1. Connect an Android phone via USB (with **Developer Options** and **USB Debugging** enabled) or start an Android Emulator in Android Studio.
2. Select the `app` run configuration in Android Studio and click **Run** (`Shift + F10`), or run:
   ```bash
   ./gradlew installDebug
   ```
3. Run unit tests:
   ```bash
   ./gradlew testDebugUnitTest
   ```

---

## APK Installation Instructions (Direct Phone Install)

*(Detailed release APK signing and installation steps will be finalized in Phase 9. For debug testing right now:)*
1. Build a debug APK:
   ```bash
   ./gradlew assembleDebug
   ```
2. Locate the APK at:
   `app/build/outputs/apk/debug/app-debug.apk`
3. Transfer the `.apk` file to your Android phone (USB, ADB, or local transfer) and open it to install (enable *"Install unknown apps"* for your file manager if prompted).

---

## Future Enhancements

- Cloud backup / cross-device sync for learned words and streaks.
- Offline downloadable dictionary packs.
- Additional Indian & international translation languages.
- Custom vocabulary lists (e.g., IELTS, Business English, Tech Interviews).

---

## Contribution

FluentPath is currently a personal learning project. Suggestions, bug reports, and ideas are welcome via GitHub Issues once the core phases are underway.

---

## License

This project is currently unlicensed / for personal educational use. A formal open-source license (such as MIT) may be added later.
