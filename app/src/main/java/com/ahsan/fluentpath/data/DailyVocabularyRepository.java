package com.ahsan.fluentpath.data;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;

import com.ahsan.fluentpath.model.Word;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Manages today's 10 daily words and user progress (learned, bookmarked, difficult, streak)
 * using SharedPreferences in Phase 2. Room Database persistence will replace this in Phase 3.
 */
public class DailyVocabularyRepository {

    private static final String PREFS_NAME = "fluentpath_vocab_prefs";
    private static final String KEY_LAST_GENERATED_DATE = "last_generated_date";
    private static final String KEY_TODAY_WORD_IDS = "today_word_ids";
    private static final String KEY_USED_WORD_IDS = "used_word_ids";
    private static final String KEY_LEARNED_IDS = "learned_word_ids";
    private static final String KEY_BOOKMARKED_IDS = "bookmarked_word_ids";
    private static final String KEY_DIFFICULT_IDS = "difficult_word_ids";
    private static final String KEY_STREAK_DAYS = "streak_days";
    private static final String KEY_LAST_ACTIVE_DATE = "last_active_date";

    private final SharedPreferences prefs;

    public DailyVocabularyRepository(Context context) {
        this.prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    /**
     * Returns today's 10 vocabulary words. If the date has changed (or this is the first launch),
     * automatically selects 10 new words without repeating previously used ones.
     */
    public List<Word> getTodayWords() {
        String todayDate = getTodayDateString();
        String savedDate = prefs.getString(KEY_LAST_GENERATED_DATE, "");
        String savedIdsCsv = prefs.getString(KEY_TODAY_WORD_IDS, "");

        List<String> todayIds;
        if (todayDate.equals(savedDate) && !TextUtils.isEmpty(savedIdsCsv)) {
            todayIds = new ArrayList<>(Arrays.asList(savedIdsCsv.split(",")));
        } else {
            todayIds = generateAndSaveDailySet(todayDate);
        }

        return hydrateWords(todayIds);
    }

    /**
     * Returns all words unlocked across daily sets so far (including today's),
     * plus any word the user has bookmarked or marked difficult/learned.
     */
    public List<Word> getHistoryWords() {
        // Ensure today's 10 words exist before reading used IDs
        getTodayWords();

        Set<String> visibleIds = new LinkedHashSet<>(getStringSetCopy(KEY_USED_WORD_IDS));
        visibleIds.addAll(getStringSetCopy(KEY_BOOKMARKED_IDS));
        visibleIds.addAll(getStringSetCopy(KEY_DIFFICULT_IDS));
        visibleIds.addAll(getStringSetCopy(KEY_LEARNED_IDS));

        return hydrateWords(new ArrayList<>(visibleIds));
    }

    public void setWordLearned(String wordId, boolean learned) {
        updateFlagSet(KEY_LEARNED_IDS, wordId, learned);
        if (learned) {
            updateDailyStreak();
        }
    }

    public void setWordBookmarked(String wordId, boolean bookmarked) {
        updateFlagSet(KEY_BOOKMARKED_IDS, wordId, bookmarked);
    }

    public void setWordDifficult(String wordId, boolean difficult) {
        updateFlagSet(KEY_DIFFICULT_IDS, wordId, difficult);
    }

    public int getTodayLearnedCount() {
        List<Word> todayWords = getTodayWords();
        int count = 0;
        for (Word word : todayWords) {
            if (word.isLearned()) {
                count++;
            }
        }
        return count;
    }

    public int getBookmarkedCount() {
        return getStringSetCopy(KEY_BOOKMARKED_IDS).size();
    }

    public int getStreakDays() {
        return prefs.getInt(KEY_STREAK_DAYS, 0);
    }

    public String getTodayDateString() {
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        return formatter.format(new Date());
    }

    private List<String> generateAndSaveDailySet(String todayDate) {
        List<Word> allWords = VocabularyBank.getAllWords();
        Set<String> previouslyUsed = getStringSetCopy(KEY_USED_WORD_IDS);

        DailyWordSelector.SelectionResult result = DailyWordSelector.selectNextDailySet(
                allWords,
                previouslyUsed,
                DailyWordSelector.DAILY_WORD_COUNT
        );

        String csv = TextUtils.join(",", result.getSelectedIds());
        prefs.edit()
                .putString(KEY_LAST_GENERATED_DATE, todayDate)
                .putString(KEY_TODAY_WORD_IDS, csv)
                .putStringSet(KEY_USED_WORD_IDS, result.getUpdatedUsedIds())
                .apply();

        return result.getSelectedIds();
    }

    private List<Word> hydrateWords(List<String> ids) {
        Set<String> learnedIds = getStringSetCopy(KEY_LEARNED_IDS);
        Set<String> bookmarkedIds = getStringSetCopy(KEY_BOOKMARKED_IDS);
        Set<String> difficultIds = getStringSetCopy(KEY_DIFFICULT_IDS);

        List<Word> words = new ArrayList<>();
        for (String id : ids) {
            Word word = VocabularyBank.findById(id);
            if (word != null) {
                word.setLearned(learnedIds.contains(id));
                word.setBookmarked(bookmarkedIds.contains(id));
                word.setDifficult(difficultIds.contains(id));
                words.add(word);
            }
        }
        return words;
    }

    private void updateFlagSet(String key, String wordId, boolean add) {
        Set<String> updated = getStringSetCopy(key);
        if (add) {
            updated.add(wordId);
        } else {
            updated.remove(wordId);
        }
        prefs.edit().putStringSet(key, updated).apply();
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

    /**
     * Always copy the Set returned by SharedPreferences before modifying it,
     * as Android does not guarantee mutability or persistence if mutated in place.
     */
    private Set<String> getStringSetCopy(String key) {
        Set<String> stored = prefs.getStringSet(key, null);
        return stored == null ? new HashSet<>() : new HashSet<>(stored);
    }
}
