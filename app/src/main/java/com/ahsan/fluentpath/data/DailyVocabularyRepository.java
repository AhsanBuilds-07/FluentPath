package com.ahsan.fluentpath.data;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;

import com.ahsan.fluentpath.data.local.DailyWordEntry;
import com.ahsan.fluentpath.data.local.FluentPathDatabase;
import com.ahsan.fluentpath.data.local.WordDao;
import com.ahsan.fluentpath.data.local.WordEntity;
import com.ahsan.fluentpath.model.Word;
import com.ahsan.fluentpath.practice.PracticeSource;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutorService;

/**
 * Coordinates vocabulary persistence using Room Database (words & daily date history)
 * while keeping lightweight streak preferences in SharedPreferences.
 */
public class DailyVocabularyRepository {

    public static final int FILTER_ALL = 0;
    public static final int FILTER_BOOKMARKED = 1;
    public static final int FILTER_DIFFICULT = 2;
    public static final int FILTER_LEARNED = 3;

    private static final String PREFS_NAME = "fluentpath_vocab_prefs";
    private static final String KEY_LAST_GENERATED_DATE = "last_generated_date";
    private static final String KEY_TODAY_WORD_IDS = "today_word_ids";
    private static final String KEY_USED_WORD_IDS = "used_word_ids";
    private static final String KEY_LEARNED_IDS = "learned_word_ids";
    private static final String KEY_BOOKMARKED_IDS = "bookmarked_word_ids";
    private static final String KEY_DIFFICULT_IDS = "difficult_word_ids";
    private static final String KEY_STREAK_DAYS = "streak_days";
    private static final String KEY_LAST_ACTIVE_DATE = "last_active_date";
    private static final String KEY_MIGRATED_TO_ROOM = "migrated_to_room_v1";

    public interface Callback<T> {
        void onResult(T result);
    }

    public static class HomeDashboardData {
        private final String todayDate;
        private final List<Word> todayWords;
        private final int learnedCount;
        private final int bookmarkedCount;
        private final int streakDays;

        public HomeDashboardData(
                String todayDate,
                List<Word> todayWords,
                int learnedCount,
                int bookmarkedCount,
                int streakDays
        ) {
            this.todayDate = todayDate;
            this.todayWords = todayWords;
            this.learnedCount = learnedCount;
            this.bookmarkedCount = bookmarkedCount;
            this.streakDays = streakDays;
        }

        public String getTodayDate() {
            return todayDate;
        }

        public List<Word> getTodayWords() {
            return todayWords;
        }

        public int getLearnedCount() {
            return learnedCount;
        }

        public int getBookmarkedCount() {
            return bookmarkedCount;
        }

        public int getStreakDays() {
            return streakDays;
        }
    }

    public static class DateSummary {
        private final String date;
        private final int wordCount;

        public DateSummary(String date, int wordCount) {
            this.date = date;
            this.wordCount = wordCount;
        }

        public String getDate() {
            return date;
        }

        public int getWordCount() {
            return wordCount;
        }
    }

    public static class HistoryData {
        private final List<Word> words;
        private final List<DateSummary> availableDates;

        public HistoryData(List<Word> words, List<DateSummary> availableDates) {
            this.words = words;
            this.availableDates = availableDates;
        }

        public List<Word> getWords() {
            return words;
        }

        public List<DateSummary> getAvailableDates() {
            return availableDates;
        }
    }

    public static class PracticeOverviewData {
        private final int streakDays;
        private final int totalLearnedCount;
        private final int revisionWordCount;

        public PracticeOverviewData(int streakDays, int totalLearnedCount, int revisionWordCount) {
            this.streakDays = streakDays;
            this.totalLearnedCount = totalLearnedCount;
            this.revisionWordCount = revisionWordCount;
        }

        public int getStreakDays() {
            return streakDays;
        }

        public int getTotalLearnedCount() {
            return totalLearnedCount;
        }

        public int getRevisionWordCount() {
            return revisionWordCount;
        }
    }

    public static class PracticePoolData {
        private final List<Word> words;
        private final List<Word> distractorBank;
        private final boolean usedFallbackToToday;

        public PracticePoolData(
                List<Word> words,
                List<Word> distractorBank,
                boolean usedFallbackToToday
        ) {
            this.words = words;
            this.distractorBank = distractorBank;
            this.usedFallbackToToday = usedFallbackToToday;
        }

        public List<Word> getWords() {
            return words;
        }

        public List<Word> getDistractorBank() {
            return distractorBank;
        }

        public boolean isUsedFallbackToToday() {
            return usedFallbackToToday;
        }
    }

    private final SharedPreferences prefs;
    private final FluentPathDatabase database;
    private final WordDao wordDao;
    private final ExecutorService executor;
    private final Handler mainHandler;

    public DailyVocabularyRepository(Context context) {
        this(
                context.getApplicationContext(),
                FluentPathDatabase.getInstance(context),
                FluentPathDatabase.getDatabaseExecutor()
        );
    }

    DailyVocabularyRepository(
            Context context,
            FluentPathDatabase database,
            ExecutorService executor
    ) {
        this.prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        this.database = database;
        this.wordDao = database.wordDao();
        this.executor = executor;
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    public void loadHomeDashboard(Callback<HomeDashboardData> callback) {
        executor.execute(() -> {
            HomeDashboardData data = loadHomeDashboardSync();
            postResult(callback, data);
        });
    }

    public void loadHistory(
            String dateFilter,
            int filterMode,
            String query,
            Callback<HistoryData> callback
    ) {
        executor.execute(() -> {
            HistoryData data = loadHistorySync(dateFilter, filterMode, query);
            postResult(callback, data);
        });
    }

    public void loadWordById(String wordId, Callback<Word> callback) {
        executor.execute(() -> {
            ensureInitializedSync();
            WordEntity entity = wordId == null ? null : wordDao.getWordById(wordId);
            postResult(callback, entity == null ? null : entity.toWord());
        });
    }

    public void loadAllDictionaryWords(Callback<List<Word>> callback) {
        executor.execute(() -> {
            ensureInitializedSync();
            List<Word> words = toWordModels(wordDao.getAllWords());
            postResult(callback, words);
        });
    }

    public void findDictionaryWord(String query, Callback<Word> callback) {
        executor.execute(() -> {
            ensureInitializedSync();
            String normalized = query == null ? "" : query.trim();
            WordEntity entity = normalized.isEmpty() ? null : wordDao.getWordByExactName(normalized);
            postResult(callback, entity == null ? null : entity.toWord());
        });
    }

    public void saveSearchedWordAndToggleBookmark(Word word, Callback<Word> callback) {
        executor.execute(() -> {
            if (word == null) {
                postResult(callback, null);
                return;
            }
            ensureInitializedSync();
            WordEntity existing = wordDao.getWordByExactName(word.getWord());
            if (existing != null) {
                boolean next = !existing.isBookmarked();
                wordDao.updateBookmarked(existing.getId(), next);
                Word updated = existing.toWord();
                updated.setBookmarked(next);
                postResult(callback, updated);
            } else {
                Word toSave = word.copy();
                toSave.setBookmarked(true);
                List<WordEntity> list = new ArrayList<>();
                list.add(WordEntity.fromWord(toSave, false));
                wordDao.insertWords(list);
                postResult(callback, toSave);
            }
        });
    }

    public void setWordLearned(String wordId, boolean learned, Callback<Void> callback) {
        executor.execute(() -> {
            ensureInitializedSync();
            wordDao.updateLearned(wordId, learned);
            if (learned) {
                updateDailyStreak();
            }
            postResult(callback, null);
        });
    }

    public void setWordBookmarked(String wordId, boolean bookmarked, Callback<Void> callback) {
        executor.execute(() -> {
            ensureInitializedSync();
            wordDao.updateBookmarked(wordId, bookmarked);
            postResult(callback, null);
        });
    }

    public void setWordDifficult(String wordId, boolean difficult, Callback<Void> callback) {
        executor.execute(() -> {
            ensureInitializedSync();
            wordDao.updateDifficult(wordId, difficult);
            postResult(callback, null);
        });
    }

    public void loadPracticeOverview(Callback<PracticeOverviewData> callback) {
        executor.execute(() -> {
            ensureInitializedSync();
            int streakDays = prefs.getInt(KEY_STREAK_DAYS, 0);
            int totalLearned = wordDao.getTotalLearnedCount();
            int revisionCount = wordDao.getRevisionWords().size();
            postResult(callback, new PracticeOverviewData(streakDays, totalLearned, revisionCount));
        });
    }

    public void loadPracticePool(PracticeSource source, Callback<PracticePoolData> callback) {
        executor.execute(() -> {
            ensureInitializedSync();
            String todayDate = getTodayDateString();
            List<Word> distractorBank = toWordModels(wordDao.getAllWords());

            List<Word> words;
            boolean usedFallback = false;
            if (source == PracticeSource.REVISION) {
                words = toWordModels(wordDao.getRevisionWords());
                if (words.isEmpty()) {
                    words = toWordModels(wordDao.getWordsForDate(todayDate));
                    usedFallback = true;
                }
            } else if (source == PracticeSource.ALL_UNLOCKED) {
                words = toWordModels(wordDao.queryHistoryWords(null, false, false, false, ""));
                if (words.isEmpty()) {
                    words = toWordModels(wordDao.getWordsForDate(todayDate));
                    usedFallback = true;
                }
            } else {
                words = toWordModels(wordDao.getWordsForDate(todayDate));
            }

            postResult(callback, new PracticePoolData(words, distractorBank, usedFallback));
        });
    }

    public void recordPracticeActivity(Callback<Integer> callback) {
        executor.execute(() -> {
            updateDailyStreak();
            int streakDays = prefs.getInt(KEY_STREAK_DAYS, 0);
            postResult(callback, streakDays);
        });
    }

    public String getTodayDateString() {
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        return formatter.format(new Date());
    }

    /**
     * Synchronously ensures today's 10-word set is generated in Room and returns dashboard summary.
     * Intended for background WorkManager workers.
     */
    public HomeDashboardData prepareDailyWordsSync() {
        return loadHomeDashboardSync();
    }

    HomeDashboardData loadHomeDashboardSync() {
        ensureInitializedSync();
        String todayDate = getTodayDateString();
        List<Word> todayWords = toWordModels(wordDao.getWordsForDate(todayDate));
        int learnedCount = wordDao.getLearnedCountForDate(todayDate);
        int bookmarkedCount = wordDao.getBookmarkedCount();
        int streakDays = prefs.getInt(KEY_STREAK_DAYS, 0);

        return new HomeDashboardData(
                todayDate,
                todayWords,
                learnedCount,
                bookmarkedCount,
                streakDays
        );
    }

    HistoryData loadHistorySync(String dateFilter, int filterMode, String query) {
        ensureInitializedSync();

        String normalizedDate = (dateFilter == null || dateFilter.trim().isEmpty())
                ? null
                : dateFilter.trim();
        String normalizedQuery = query == null ? "" : query.trim();

        boolean onlyBookmarked = filterMode == FILTER_BOOKMARKED;
        boolean onlyDifficult = filterMode == FILTER_DIFFICULT;
        boolean onlyLearned = filterMode == FILTER_LEARNED;

        List<Word> filtered = toWordModels(
                wordDao.queryHistoryWords(
                        normalizedDate,
                        onlyBookmarked,
                        onlyDifficult,
                        onlyLearned,
                        normalizedQuery
                )
        );

        List<String> dates = wordDao.getAllAssignedDates();
        List<DateSummary> dateSummaries = new ArrayList<>();
        for (String date : dates) {
            int count = wordDao.getDailyEntryCountForDate(date);
            dateSummaries.add(new DateSummary(date, count));
        }

        return new HistoryData(filtered, dateSummaries);
    }

    void ensureInitializedSync() {
        database.runInTransaction(() -> {
            seedVocabularyBankIfNeeded();
            migrateLegacyPrefsIfNeeded();

            String todayDate = getTodayDateString();
            if (wordDao.getDailyEntryCountForDate(todayDate) == 0) {
                generateDailySetForDate(todayDate);
            }
        });
    }

    private void seedVocabularyBankIfNeeded() {
        List<Word> bankWords = VocabularyBank.getAllWords();
        List<WordEntity> entities = new ArrayList<>();
        for (Word word : bankWords) {
            entities.add(WordEntity.fromWord(word, false));
        }
        wordDao.insertWords(entities);
    }

    private void migrateLegacyPrefsIfNeeded() {
        if (prefs.getBoolean(KEY_MIGRATED_TO_ROOM, false)) {
            return;
        }

        Set<String> learnedIds = getStringSetCopy(KEY_LEARNED_IDS);
        Set<String> bookmarkedIds = getStringSetCopy(KEY_BOOKMARKED_IDS);
        Set<String> difficultIds = getStringSetCopy(KEY_DIFFICULT_IDS);
        Set<String> usedIds = getStringSetCopy(KEY_USED_WORD_IDS);

        for (String id : learnedIds) {
            wordDao.updateLearned(id, true);
        }
        for (String id : bookmarkedIds) {
            wordDao.updateBookmarked(id, true);
        }
        for (String id : difficultIds) {
            wordDao.updateDifficult(id, true);
        }
        if (!usedIds.isEmpty()) {
            wordDao.markWordsUsedInCycle(new ArrayList<>(usedIds));
        }

        String legacyDate = prefs.getString(KEY_LAST_GENERATED_DATE, "");
        String legacyIdsCsv = prefs.getString(KEY_TODAY_WORD_IDS, "");
        if (!TextUtils.isEmpty(legacyDate)
                && !TextUtils.isEmpty(legacyIdsCsv)
                && wordDao.getDailyEntryCountForDate(legacyDate) == 0) {
            List<String> legacyIds = Arrays.asList(legacyIdsCsv.split(","));
            saveDailyEntries(legacyDate, legacyIds);
        }

        prefs.edit().putBoolean(KEY_MIGRATED_TO_ROOM, true).apply();
    }

    private void generateDailySetForDate(String date) {
        List<WordEntity> allEntities = wordDao.getAllWords();
        List<Word> allWords = new ArrayList<>();
        Set<String> previouslyUsedIds = new HashSet<>();

        for (WordEntity entity : allEntities) {
            allWords.add(entity.toWord());
            if (entity.isUsedInCycle()) {
                previouslyUsedIds.add(entity.getId());
            }
        }

        DailyWordSelector.SelectionResult result = DailyWordSelector.selectNextDailySet(
                allWords,
                previouslyUsedIds,
                DailyWordSelector.DAILY_WORD_COUNT
        );

        wordDao.clearUsedInCycle();
        if (!result.getUpdatedUsedIds().isEmpty()) {
            wordDao.markWordsUsedInCycle(new ArrayList<>(result.getUpdatedUsedIds()));
        }

        saveDailyEntries(date, result.getSelectedIds());
    }

    private void saveDailyEntries(String date, List<String> wordIds) {
        List<DailyWordEntry> entries = new ArrayList<>();
        for (int i = 0; i < wordIds.size(); i++) {
            String id = wordIds.get(i).trim();
            if (!id.isEmpty()) {
                entries.add(new DailyWordEntry(date, id, i));
            }
        }
        if (!entries.isEmpty()) {
            wordDao.insertDailyEntries(entries);
        }
    }

    private List<Word> toWordModels(List<WordEntity> entities) {
        List<Word> models = new ArrayList<>();
        if (entities == null) {
            return models;
        }
        for (WordEntity entity : entities) {
            models.add(entity.toWord());
        }
        return models;
    }

    private void updateDailyStreak() {
        String today = getTodayDateString();
        String lastActive = prefs.getString(KEY_LAST_ACTIVE_DATE, "");
        if (today.equals(lastActive)) {
            return;
        }

        int currentStreak = prefs.getInt(KEY_STREAK_DAYS, 0);
        String yesterday = getOffsetDateString(-1);
        int nextStreak = yesterday.equals(lastActive) ? currentStreak + 1 : 1;

        prefs.edit()
                .putInt(KEY_STREAK_DAYS, nextStreak)
                .putString(KEY_LAST_ACTIVE_DATE, today)
                .apply();
    }

    private String getOffsetDateString(int dayOffset) {
        long millisInDay = 24L * 60L * 60L * 1000L;
        Date targetDate = new Date(System.currentTimeMillis() + (dayOffset * millisInDay));
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        return formatter.format(targetDate);
    }

    private Set<String> getStringSetCopy(String key) {
        Set<String> stored = prefs.getStringSet(key, null);
        return stored == null ? new HashSet<>() : new HashSet<>(stored);
    }

    private <T> void postResult(Callback<T> callback, T result) {
        if (callback == null) {
            return;
        }
        mainHandler.post(() -> callback.onResult(result));
    }
}
