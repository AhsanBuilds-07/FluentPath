package com.ahsan.fluentpath.reminder;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.ahsan.fluentpath.data.DailyVocabularyRepository;
import com.ahsan.fluentpath.model.Word;

import java.util.List;

/**
 * Background WorkManager worker that prepares today's 10 vocabulary words in Room
 * and optionally displays the daily study reminder notification.
 */
public class DailyVocabularyWorker extends Worker {

    public static final String KEY_SHOW_NOTIFICATION = "key_show_notification";

    public DailyVocabularyWorker(
            @NonNull Context context,
            @NonNull WorkerParameters workerParams
    ) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        Context appContext = getApplicationContext();
        DailyVocabularyRepository repository = new DailyVocabularyRepository(appContext);
        DailyVocabularyRepository.HomeDashboardData dashboard = repository.prepareDailyWordsSync();

        boolean shouldNotify = getInputData().getBoolean(KEY_SHOW_NOTIFICATION, false);
        ReminderPreferences prefs = new ReminderPreferences(appContext);
        if (shouldNotify && prefs.isReminderEnabled()) {
            List<Word> todayWords = dashboard.getTodayWords();
            int remaining = Math.max(0, todayWords.size() - dashboard.getLearnedCount());
            String featuredWord = findFeaturedUnlearnedWord(todayWords);
            DailyReminderNotificationHelper.showDailyReminderNotification(
                    appContext,
                    featuredWord,
                    remaining
            );
        }

        return Result.success();
    }

    private String findFeaturedUnlearnedWord(List<Word> words) {
        if (words == null || words.isEmpty()) {
            return "";
        }
        for (Word word : words) {
            if (!word.isLearned()) {
                return word.getWord();
            }
        }
        return words.get(0).getWord();
    }
}
