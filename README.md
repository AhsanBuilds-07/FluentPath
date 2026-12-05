# FluentPath

> *"Learn words. Build confidence. Speak naturally."*

**FluentPath** is a personal English-learning Android application built natively using **Java**, **XML layouts**, **Android Views**, and **Material Design 3**.

---

## Project Overview

FluentPath helps learners build everyday English vocabulary, understand unfamiliar words through simple English definitions, view Indian-language translations on demand, track their vocabulary history, practice through quizzes, and eventually converse with an AI English tutor and practice speaking.

---

## Problem Statement

Many English learners struggle to retain new vocabulary because dictionary lookups and daily practice tools are disconnected:
- Searching a word once rarely leads to long-term retention.
- Immediately relying on direct translations makes learners dependent instead of helping them think in English first.
- Tracking daily words, favourites, and weak areas manually is tedious and inconsistent.

---

## Objectives

1. Provide **10 curated intermediate-level everyday English words daily**, stored automatically without repeating previous sets.
2. Build a **Smart Dictionary** that shows simple English meanings, pronunciation, examples, synonyms, and antonyms first, and reveals Indian-language translations only when requested.
3. Organize vocabulary automatically by date with search, bookmarks, difficult words, and revision tools.
4. Strengthen memory through interactive quizzes, flashcards, and daily reminders.
5. Expand into AI conversation practice and speech/pronunciation exercises in later phases.
6. Keep the codebase clean, modular, and beginner-friendly in **Java and XML**.

---

## Planned Features

- **Daily Vocabulary:** 10 fresh intermediate English words every day from a 120-word A–Z bank (12 full days without repeats before cycling), with pronunciation, part of speech, simple English meaning, real-life example sentence, synonyms, antonyms, common phrases, audio pronunciation, learned tracking, and bookmarks.
- **A–Z Smart Dictionary & Inline Translation:** Search any English word from A to Z (such as *kite*, *courage*, or *serendipity*) with guaranteed real-life examples, bookmark any searched word straight into **My Words**, and reveal **side-by-side translations** of the word, meaning, and example into 12 Indian languages (Hindi, Gujarati, Kannada, Marathi, Bengali, Tamil, Telugu, Malayalam, Punjabi, Urdu, Odia, and Assamese).
- **Vocabulary History ("My Words"):** Date-based history, search across past vocabulary, favourites, difficult-words collection, and revision.
- **Gamified Practice Arena:** Interactive quizzes (MCQ, Guess the Word, Fill in the Blanks, Word Matching, Sentence Building, Quick Mix), 3D flip flashcards, live combo multipliers, XP, Levels & Ranks (*Word Explorer* → *Word Grandmaster*), Daily Quests, and Level-Up celebration dialogs.
- **Interactive App Guide Bot:** Animated 5-step walkthrough tour on first launch (and replayable anytime from Home) with quick-ask Guide Bot buttons.
- **AI English Tutor (Future Phase):** Topic-based conversation, interview preparation, grammar correction, and sentence improvement via a secure backend.
- **Speaking & Pronunciation (Future Phase):** Speech-to-text practice and spoken sentence feedback.

---

## Technology Stack

Dependencies are introduced **only when needed** by the active development phase.

| Layer | Technology | Status |
| :--- | :--- | :--- |
| **Language** | Java (Java 17 toolchain) | Configured (Phase 0) |
| **UI & Layouts** | Android Views + XML Layouts | Configured (Phase 0) |
| **Design System** | Material Design 3 (`com.google.android.material:material`) | Configured (Phase 0) |
| **Lists** | `RecyclerView` (`1.4.0`) | Configured (Phase 1) |
| **Navigation** | `BottomNavigationView` + Java `FragmentManager` | Configured (Phase 1) |
| **Local Database** | Room Database (`2.8.5`) | Configured (Phase 3) |
| **API Integration** | Retrofit (`3.0.0`) + Gson Converter | Configured (Phase 4) |
| **Background Tasks** | WorkManager (`2.12.0`) | Configured (Phase 6) |
| **Local Preferences** | `SharedPreferences` (streak & migration flag) | Configured (Phase 2) |

---

## Installation Instructions

### Prerequisites
- **OS:** Ubuntu Linux (or Windows/macOS)
- **IDE:** Android Studio
- **JDK:** Java 17
- **Android SDK:** Compile SDK `37`, Minimum SDK `24` (Android 7.0+)

### Setup Steps
1. Clone the repository:
   ```bash
   git clone https://github.com/AhsanBuilds-07/FluentPath.git
   cd FluentPath
   ```
2. Open the `FluentPath` directory in **Android Studio**.
3. Wait for Gradle Sync to finish.
4. Build and run unit tests from the terminal:
   ```bash
   ./gradlew assembleDebug testDebugUnitTest
   ```
5. To run on a device or emulator, connect an Android phone with **USB Debugging** enabled (or start an emulator) and click **Run** in Android Studio.

---

## Project Structure

### Current Structure (Phase 6 + Product Upgrade)

```text
FluentPath/
├── app/
│   ├── build.gradle                              # App module Gradle config & dependencies
│   ├── proguard-rules.pro                        # Release shrinking rules
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml               # App metadata, INTERNET & POST_NOTIFICATIONS permissions
│       │   ├── java/com/ahsan/fluentpath/
│       │   │   ├── MainActivity.java             # BottomNavigationView + Fragment host
│       │   │   ├── data/
│       │   │   │   ├── local/
│       │   │   │   │   ├── DailyWordEntry.java   # Room date-to-word history entity
│       │   │   │   │   ├── FluentPathDatabase.java # Room database singleton & executor
│       │   │   │   │   ├── WordDao.java          # Room SQLite queries & updates
│       │   │   │   │   └── WordEntity.java       # Room word entity with learning flags
│       │   │   │   ├── remote/
│       │   │   │   │   ├── ApiClient.java        # Retrofit singleton instances
│       │   │   │   │   ├── DictionaryApiResponse.java # Free Dictionary API DTOs
│       │   │   │   │   ├── DictionaryApiService.java  # Retrofit dictionary endpoint
│       │   │   │   │   ├── DictionaryEntryMapper.java # Maps API DTOs + guaranteed real-life examples
│       │   │   │   │   ├── IndianLanguage.java   # 12 supported Indian languages
│       │   │   │   │   ├── TranslationApiResponse.java # MyMemory translation DTO
│       │   │   │   │   └── TranslationApiService.java  # Retrofit translation endpoint
│       │   │   │   ├── DailyVocabularyRepository.java # Room + streak + A-Z save coordinator
│       │   │   │   ├── DailyWordSelector.java    # Non-repeating 10-word daily selector
│       │   │   │   ├── DictionaryRepository.java # Live API + offline fallback + inline translations
│       │   │   │   └── VocabularyBank.java       # 120 curated A-Z intermediate everyday words
│       │   │   ├── game/
│       │   │   │   ├── GameProgressManager.java  # XP, Levels, Ranks & Daily Quests persistence
│       │   │   │   └── LevelUpDialogHelper.java  # Animated Level-Up celebration popup
│       │   │   ├── model/
│       │   │   │   └── Word.java                 # Core Word data model with status flags
│       │   │   ├── practice/
│       │   │   │   ├── MatchRound.java           # Word Matching round model
│       │   │   │   ├── PracticeMode.java         # Quiz/flashcard exercise modes enum
│       │   │   │   ├── PracticeProgressStore.java # Quiz accuracy & best score SharedPreferences
│       │   │   │   ├── PracticeSource.java       # Today's 10 / Revision / All Unlocked enum
│       │   │   │   ├── QuizGenerator.java        # Pure Java generator for quizzes & matching
│       │   │   │   └── QuizQuestion.java         # Immutable quiz question model
│       │   │   ├── reminder/
│       │   │   │   ├── DailyReminderNotificationHelper.java # Notification channel & builder
│       │   │   │   ├── DailyReminderScheduler.java # WorkManager daily sync & reminder scheduling
│       │   │   │   ├── DailyVocabularyWorker.java # Background daily word sync & reminder worker
│       │   │   │   └── ReminderPreferences.java  # Reminder time/toggle SharedPreferences & delay math
│       │   │   ├── ui/
│       │   │   │   ├── adapter/
│       │   │   │   │   └── WordAdapter.java      # Reusable RecyclerView word card adapter
│       │   │   │   ├── detail/
│       │   │   │   │   └── WordDetailBottomSheet.java # Word detail modal & status toggles
│       │   │   │   ├── dictionary/
│       │   │   │   │   └── DictionaryFragment.java# A-Z search, bookmarking, inline translation & TTS
│       │   │   │   ├── home/
│       │   │   │       └── HomeFragment.java     # Daily 10 words, Level/XP HUD & Daily Quests
│       │   │   │   ├── mywords/
│       │   │   │   │   └── MyWordsFragment.java  # Unlocked, saved, difficult & learned words
│       │   │   │   ├── practice/
│       │   │   │   │   ├── PracticeFragment.java # Game Arena dashboard & XP rewards
│       │   │   │   │   └── PracticeSessionActivity.java # Quizzes, 3D flashcards & combo host
│       │   │   │   └── tutorial/
│       │   │   │       └── AppTutorialDialogFragment.java # First-launch animated App Guide Bot
│       │   │   └── util/
│       │   │       ├── PronunciationHelper.java  # Android TextToSpeech audio wrapper
│       │   │       └── UiAnimations.java         # Card entrances, 3D flips, shakes & XP popups
│       │   └── res/
│       │       ├── drawable/                     # Vector icons, pill shapes, hero gradient
│       │       ├── layout/
│       │       │   ├── activity_main.xml         # FragmentContainerView + BottomNavigationView
│       │       │   ├── activity_practice_session.xml # Session header, combo/XP HUD + ViewStubs
│       │       │   ├── bottom_sheet_word_detail.xml # Word detail modal bottom sheet
│       │       │   ├── dialog_app_tutorial.xml   # Interactive App Guide Bot tour dialog
│       │       │   ├── dialog_level_up.xml       # Level-Up trophy celebration dialog
│       │       │   ├── fragment_home.xml
│       │       │   ├── fragment_dictionary.xml
│       │       │   ├── fragment_my_words.xml
│       │       │   ├── fragment_practice.xml
│       │       │   ├── item_word_card.xml        # Reusable Material 3 word card
│       │       │   ├── layout_practice_choice.xml # MCQ / Guess / Fill-Blank panel
│       │       │   ├── layout_practice_flashcards.xml # 3D flippable flashcard panel
│       │       │   ├── layout_practice_match.xml # Two-column Word Matching panel
│       │       │   ├── layout_practice_sentence.xml # Sentence Building chip panel
│       │       │   └── layout_practice_summary.xml # Session results summary panel
│       │       ├── menu/
│       │       │   └── bottom_nav_menu.xml       # 4-tab bottom navigation items
│       │       ├── mipmap-*/                     # App launcher icons
│       │       ├── values/
│       │       │   ├── colors.xml                # Navy/Teal/Mint Material 3 palette
│       │       │   ├── strings.xml               # App & screen text resources
│       │       │   ├── styles.xml                # Reusable typography & card styles
│       │       │   └── themes.xml                # Theme.FluentPath (Material3 Light)
│       │       └── xml/                          # Android backup & data extraction rules
│       ├── test/java/com/ahsan/fluentpath/
│       │   ├── DailyWordSelectorTest.java        # Unit tests for daily selection & cycle reset
│       │   ├── DictionaryEntryMapperTest.java    # Unit tests for API DTO mapping & 12 languages
│       │   ├── ExampleUnitTest.java              # Local JVM unit test
│       │   ├── GameProgressTest.java             # Unit tests for XP, levels & daily quests
│       │   ├── QuizGeneratorTest.java            # Unit tests for all quiz & match generators
│       │   └── ReminderPreferencesTest.java      # Unit tests for reminder formatting & delay math
│       └── androidTest/java/com/ahsan/fluentpath/
│           ├── ExampleInstrumentedTest.java      # On-device instrumentation test
│           └── VocabularyDatabaseTest.java       # Room database persistence & filter tests
├── gradle/
│   ├── libs.versions.toml                        # Centralized dependency versions
│   └── wrapper/                                  # Gradle Wrapper (9.1.0)
├── build.gradle                                  # Root Gradle configuration
├── settings.gradle                               # Module & repository configuration
├── gradle.properties                             # Gradle & AndroidX flags
├── .gitignore
├── README.md
├── PROJECT_ROADMAP.md
└── DEVELOPMENT_LOG.md
```

---

## Development Roadmap

See [PROJECT_ROADMAP.md](PROJECT_ROADMAP.md) for detailed phase tasks and current status.

- **Phase 0:** Project reset, Java/XML setup, documentation and build verification *(Completed)*
- **Phase 1:** Professional UI design and navigation *(Completed)*
- **Phase 2:** Daily vocabulary functionality *(Completed)*
- **Phase 3:** Room database and vocabulary history *(Completed)*
- **Phase 4:** Smart dictionary and multilingual translation *(Completed)*
- **Phase 5:** Quizzes, revision and progress tracking *(Completed)*
- **Phase 6:** Daily reminders and notifications *(Completed)*
- **Phase 7:** AI English tutor
- **Phase 8:** Speaking and pronunciation practice
- **Phase 9:** Testing, optimization and APK generation

---

## Future Enhancements

- Cloud backup and sync across devices.
- Offline dictionary packs.
- Goal-based word tracks (Business English, Interview Prep, Academic Writing).
- Additional regional and international languages.
