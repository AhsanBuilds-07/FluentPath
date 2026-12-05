# FluentPath — Project Roadmap

This document tracks every phase of **FluentPath** (Java + XML + Material Design 3). Each phase is completed, verified, and approved before moving to the next phase.

---

## Status Legend

- `[x]` Completed & Verified
- `[ ]` Not Started

---

## Phase 0: Project Reset, Java/XML Setup, Documentation & Build Verification
**Status:** Completed (Pending review & Git commit)

- [x] Inspect existing Kotlin/Compose project and Git repository state
- [x] Safely remove old Kotlin source files, Jetpack Compose dependencies, and `.kts` build scripts while preserving `.git/`
- [x] Rebuild project using **Java** and **XML** (`Empty Views Activity` structure, package `com.ahsan.fluentpath`, `minSdk = 24`)
- [x] Configure Material Design 3 theme and FluentPath color palette (`#173B43`, `#278C7B`, `#F5F7F6`, `#FFFFFF`, `#70D6B7`)
- [x] Create/update `README.md`, `PROJECT_ROADMAP.md`, and `DEVELOPMENT_LOG.md`
- [x] Verify clean build and unit tests (`./gradlew clean assembleDebug testDebugUnitTest`)

---

## Phase 1: Professional UI Design and Navigation
**Status:** Completed (Pending review & Git commit)

- [x] Design bottom navigation bar (`BottomNavigationView`) and Fragment-based screen switching (`Home`, `Dictionary`, `My Words`, `Practice`)
- [x] Build reusable XML layout styles/components (`styles.xml`, `item_word_card.xml`, `SampleWordAdapter`, vector icons, pill shapes)
- [x] Design Home screen XML layout & `HomeFragment` (hero progress card, streak/saved summary, sample daily words preview)
- [x] Design Smart Dictionary screen XML layout & `DictionaryFragment` (search bar, sample suggestions, hidden-until-requested translation panel)
- [x] Design My Words screen XML layout & `MyWordsFragment` (search filter, `ChipGroup` filters, `RecyclerView`, empty state)
- [x] Design Practice screen XML layout & `PracticeFragment` (challenge banner and 4 exercise mode cards)

---

## Phase 2: Daily Vocabulary Functionality
**Status:** Completed (Pending review & Git commit)

- [x] Create Java `Word` model class (`model/Word.java`) and 30-word `VocabularyBank`
- [x] Display 10 intermediate everyday words daily (`DailyWordSelector`) without repeating previously selected sets
- [x] Build word detail bottom sheet (`WordDetailBottomSheet` + `bottom_sheet_word_detail.xml`) with meaning, pronunciation, example, synonyms, antonyms, and common phrases
- [x] Add live audio pronunciation using Android `TextToSpeech` (`PronunciationHelper`)
- [x] Implement Mark as Learned, Bookmark, Difficult status, and `SharedPreferences` progress/streak tracking (`DailyVocabularyRepository`)

---

## Phase 3: Room Database and Vocabulary History
**Status:** Completed (Pending review & Git commit)

- [x] Add Room dependencies (`room-runtime`, `room-compiler`)
- [x] Create Room `@Entity`, `@Dao`, and `@Database` classes in Java (`WordEntity`, `DailyWordEntry`, `WordDao`, `FluentPathDatabase`)
- [x] Persist daily word sets automatically with dates
- [x] Implement search, date/calendar filtering, favourites, and difficult-words list
- [x] Verify data persistence across app restarts and Room instrumented tests

---

## Phase 4: Smart Dictionary and Multilingual Translation
**Status:** Completed (Pending review & Git commit)

- [x] Add Retrofit dependencies (`retrofit`, `converter-gson`)
- [x] Integrate real English dictionary API (`https://api.dictionaryapi.dev/`)
- [x] Display definitions, pronunciation, examples, synonyms, and antonyms
- [x] Add on-demand **Translate** button (hidden until clicked) for the 12 Indian languages
- [x] Handle loading, empty results, and network error states cleanly (plus offline Room fallback)

---

## Phase 5: Quizzes, Revision and Progress Tracking
**Status:** Completed (Pending review & Git commit)

- [x] Build interactive quizzes (MCQ, guess meaning, fill in the blanks, match words, sentence building)
- [x] Add flashcards and revision mode
- [x] Track scores, accuracy, and daily streaks

---

## Phase 6: Daily Reminders and Notifications
**Status:** Completed (Pending review & Git commit)

- [x] Add WorkManager dependency
- [x] Schedule daily word generation & reminder notifications
- [x] Allow users to choose reminder time
- [x] Handle Android 13+ notification runtime permission

---

## Market-Ready Product Upgrade (Post-Phase 6 Polish)
**Status:** Completed & Verified (Pending review & Git commit)

- [x] Expand `VocabularyBank` to **120 curated A–Z everyday words** (12 days of non-repeating daily words before cycle reset)
- [x] Guarantee real-life examples for every A–Z dictionary lookup (`DictionaryEntryMapper` fallback) and allow bookmarking searched words into **My Words**
- [x] Add **inline side-by-side translation** next to the English word, below the English meaning, and below the real-life example across 12 Indian languages
- [x] Add full **Game Structure** (`GameProgressManager`, XP, Levels & Ranks, Daily Quests, combo multipliers, and `LevelUpDialogHelper` celebration)
- [x] Add smooth animations (`UiAnimations` card entrances, 3D flashcard flips, animated progress bars, XP popups, and error shakes)
- [x] Add first-launch animated **App Guide Bot** walkthrough (`AppTutorialDialogFragment`, replayable anytime from Home)

---

## Phase 7: AI English Tutor
**Status:** Not Started

- [ ] Build chat screen UI using `RecyclerView`
- [ ] Connect to a secure backend for AI API requests (never store API keys inside the APK)
- [ ] Support everyday conversation, topic practice, interview prep, and grammar correction

---

## Phase 8: Speaking and Pronunciation Practice
**Status:** Not Started

- [ ] Integrate Android `SpeechRecognizer` and microphone permission handling
- [ ] Build speaking practice exercises and spoken sentence feedback

---

## Phase 9: Testing, Optimization and APK Generation
**Status:** Not Started

- [ ] Test all core workflows and database persistence
- [ ] Check UI responsiveness, performance, and accessibility
- [ ] Generate signed release APK and verify direct phone installation
