package com.ahsan.fluentpath.reminder;

import android.content.Context;

import androidx.work.Data;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import java.util.concurrent.TimeUnit;

/**
 * Schedules background daily word generation and timed study reminder notifications via WorkManager.
 */
public final class DailyReminderScheduler {

    public static final String WORK_DAILY_WORD_SYNC = "fluentpath_daily_word_sync";
    public static final String WORK_DAILY_REMINDER = "fluentpath_daily_reminder";

    private DailyReminderScheduler() {
        // Utility class
    }

    /**
     * Ensures Room always generates the next day's 10 vocabulary words in the background.
     */
    public static void ensureDailyWordSyncScheduled(Context context) {
        Data input = new Data.Builder()
                .putBoolean(DailyVocabularyWorker.KEY_SHOW_NOTIFICATION, false)
                .build();

        PeriodicWorkRequest syncWork = new PeriodicWorkRequest.Builder(
                DailyVocabularyWorker.class,
                24,
                TimeUnit.HOURS
        )
                .setInputData(input)
                .build();

        WorkManager.getInstance(context.getApplicationContext())
                .enqueueUniquePeriodicWork(
                        WORK_DAILY_WORD_SYNC,
                        ExistingPeriodicWorkPolicy.KEEP,
                        syncWork
                );
    }

    /**
     * Schedules (or reschedules) the daily notification reminder at the user's chosen time.
     */
    public static void scheduleDailyReminder(Context context, int hour24, int minute) {
        long initialDelayMs = ReminderPreferences.calculateInitialDelayMillis(
                System.currentTimeMillis(),
                hour24,
                minute
        );

        Data input = new Data.Builder()
                .putBoolean(DailyVocabularyWorker.KEY_SHOW_NOTIFICATION, true)
                .build();

        PeriodicWorkRequest reminderWork = new PeriodicWorkRequest.Builder(
                DailyVocabularyWorker.class,
                24,
                TimeUnit.HOURS
        )
                .setInitialDelay(initialDelayMs, TimeUnit.MILLISECONDS)
                .setInputData(input)
                .build();

        WorkManager.getInstance(context.getApplicationContext())
                .enqueueUniquePeriodicWork(
                        WORK_DAILY_REMINDER,
                        ExistingPeriodicWorkPolicy.UPDATE,
                        reminderWork
                );
    }

    public static void cancelDailyReminder(Context context) {
        WorkManager.getInstance(context.getApplicationContext())
                .cancelUniqueWork(WORK_DAILY_REMINDER);
    }

    /**
     * Enqueues a one-time worker run immediately so the user can test reminder notifications.
     */
    public static void enqueueTestReminderNow(Context context) {
        Data input = new Data.Builder()
                .putBoolean(DailyVocabularyWorker.KEY_SHOW_NOTIFICATION, true)
                .build();

        OneTimeWorkRequest testWork = new OneTimeWorkRequest.Builder(DailyVocabularyWorker.class)
                .setInputData(input)
                .build();

        WorkManager.getInstance(context.getApplicationContext()).enqueue(testWork);
    }
}
