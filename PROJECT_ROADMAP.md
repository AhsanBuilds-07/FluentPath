# FluentPath — Project Roadmap

This roadmap tracks every development phase of **FluentPath**. Phases are completed strictly one at a time, tested, and documented before moving forward.

---

## Status Legend

- `[x]` Completed & Verified
- `[ ]` Not Started

---

## Phase 0: Project Setup and Documentation
**Status:** Completed (Pending Git commit & Phase 1 approval)

- [x] Inspect project directory and environment
- [x] Initialize Android Jetpack Compose project (`com.ahsan.fluentpath`, `minSdk = 24`)
- [x] Verify Kotlin (`2.3.20`), Compose BOM (`2026.03.01`), Material 3, and AGP (`9.0.1`) configuration
- [x] Establish clean starter package structure (`data/`, `ui/main/`, `ui/theme/`)
- [x] Configure `.gitignore` (protecting build outputs, local configs, and keystores/secrets)
- [x] Create `README.md`, `PROJECT_ROADMAP.md`, and `DEVELOPMENT_LOG.md`
- [x] Verify project compiles and unit tests pass (`./gradlew assembleDebug testDebugUnitTest`)

---

## Phase 1: Premium UI and Navigation
**Status:** Not Started

- [ ] Implement FluentPath color palette (Navy `#173B43`, Teal `#278C7B`, Light `#F5F7F6`, Card `#FFFFFF`, Mint `#70D6B7`) and typography
- [ ] Build reusable UI components (word cards, action chips, section headers, bottom bar)
- [ ] Implement bottom navigation across core tabs (Home, Daily, Dictionary, My Words, Practice)
- [ ] Build Home screen UI (daily progress summary, quick actions)
- [ ] Build Daily Vocabulary screen UI (with clearly labeled sample data)
- [ ] Build Smart Dictionary screen UI (with sample placeholder state)
- [ ] Build My Words (Vocabulary History) screen UI
- [ ] Build Practice screen UI

---

## Phase 2: Daily Vocabulary Logic
**Status:** Not Started

- [ ] Define vocabulary data models (`Word`, daily set state)
- [ ] Provide curated intermediate-level everyday vocabulary dataset
- [ ] Implement daily selection of exactly 10 words without repeating previously selected words
- [ ] Implement word detail view (meaning, pronunciation, example, synonyms, antonyms, phrases)
- [ ] Add audio pronunciation (Android `TextToSpeech`)
- [ ] Implement Mark as Learned, Bookmark, and daily progress tracking

---

## Phase 3: Room Database
**Status:** Not Started

- [ ] Add Room dependencies to `libs.versions.toml` and `app/build.gradle.kts`
- [ ] Create Room `@Entity` tables for words, daily sets, and user states
- [ ] Create DAO interfaces for querying by date, search, bookmarks, and learned status
- [ ] Create Room `Database` class and repository integration
- [ ] Persist learned, bookmarked, and difficult-word states across app restarts
- [ ] Ensure daily words are automatically saved when generated/scheduled

---

## Phase 4: Dictionary Integration
**Status:** Not Started

- [ ] Add Retrofit dependencies
- [ ] Connect a real English dictionary API
- [ ] Display definitions, phonetics/pronunciation, examples, synonyms, and antonyms
- [ ] Implement on-demand **Translate** button (hidden until clicked) for the 12 Indian languages
- [ ] Handle loading, empty results, and network error states gracefully

---

## Phase 5: Revision and Quiz System
**Status:** Not Started

- [ ] Implement interactive quizzes (MCQ, guess meaning, fill in the blanks, match words, sentence building)
- [ ] Build flashcards and spaced repetition scheduling
- [ ] Track correct/incorrect answers, quiz scores, and learning statistics
- [ ] Implement daily streak tracking

---

## Phase 6: Notifications
**Status:** Not Started

- [ ] Add WorkManager and DataStore dependencies
- [ ] Schedule daily vocabulary generation & learning reminders using WorkManager
- [ ] Allow user-configurable reminder time in Settings
- [ ] Handle Android 13+ (`POST_NOTIFICATIONS`) runtime permission properly

---

## Phase 7: AI English Tutor
**Status:** Not Started

- [ ] Design AI chat UI (everyday conversation, topic-based practice, interview prep)
- [ ] Build/connect secure backend proxy for AI API calls (zero secret keys in APK)
- [ ] Implement grammar correction and sentence improvement feedback

---

## Phase 8: Speaking and Pronunciation
**Status:** Not Started

- [ ] Integrate Android `SpeechRecognizer` and microphone permission handling
- [ ] Build spoken English practice exercises
- [ ] Add pronunciation and spoken sentence feedback

---

## Phase 9: Final Testing and APK
**Status:** Not Started

- [ ] End-to-end testing of all modules and database persistence
- [ ] Performance, UI polish, and accessibility audit
- [ ] Configure release signing and generate release APK
- [ ] Verify APK installation and upgrade flow on physical Android device
