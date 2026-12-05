package com.ahsan.fluentpath.practice;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Persists quiz completion counts, total questions answered, correct answers, and best accuracy.
 */
public class PracticeProgressStore {

    private static final String PREFS_NAME = "fluentpath_practice_prefs";
    private static final String KEY_QUIZZES_COMPLETED = "quizzes_completed";
    private static final String KEY_TOTAL_ANSWERED = "total_answered";
    private static final String KEY_TOTAL_CORRECT = "total_correct";
    private static final String KEY_BEST_ACCURACY = "best_accuracy";
    private static final String KEY_FLASHCARDS_REVIEWED = "flashcards_reviewed";

    private final SharedPreferences prefs;

    public PracticeProgressStore(Context context) {
        this.prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public void recordQuizResult(int correct, int total) {
        if (total <= 0) {
            return;
        }
        int safeCorrect = Math.max(0, Math.min(correct, total));
        int quizzesCompleted = prefs.getInt(KEY_QUIZZES_COMPLETED, 0) + 1;
        int totalAnswered = prefs.getInt(KEY_TOTAL_ANSWERED, 0) + total;
        int totalCorrect = prefs.getInt(KEY_TOTAL_CORRECT, 0) + safeCorrect;
        int sessionAccuracy = Math.round((safeCorrect * 100f) / total);
        int bestAccuracy = Math.max(prefs.getInt(KEY_BEST_ACCURACY, 0), sessionAccuracy);

        prefs.edit()
                .putInt(KEY_QUIZZES_COMPLETED, quizzesCompleted)
                .putInt(KEY_TOTAL_ANSWERED, totalAnswered)
                .putInt(KEY_TOTAL_CORRECT, totalCorrect)
                .putInt(KEY_BEST_ACCURACY, bestAccuracy)
                .apply();
    }

    public void recordFlashcardReview(int cardsReviewed) {
        if (cardsReviewed <= 0) {
            return;
        }
        int current = prefs.getInt(KEY_FLASHCARDS_REVIEWED, 0);
        prefs.edit()
                .putInt(KEY_FLASHCARDS_REVIEWED, current + cardsReviewed)
                .apply();
    }

    public int getQuizzesCompleted() {
        return prefs.getInt(KEY_QUIZZES_COMPLETED, 0);
    }

    public int getTotalAnswered() {
        return prefs.getInt(KEY_TOTAL_ANSWERED, 0);
    }

    public int getTotalCorrect() {
        return prefs.getInt(KEY_TOTAL_CORRECT, 0);
    }

    public int getOverallAccuracyPercent() {
        int total = getTotalAnswered();
        if (total <= 0) {
            return 0;
        }
        return Math.round((getTotalCorrect() * 100f) / total);
    }

    public int getBestAccuracyPercent() {
        return prefs.getInt(KEY_BEST_ACCURACY, 0);
    }

    public int getFlashcardsReviewed() {
        return prefs.getInt(KEY_FLASHCARDS_REVIEWED, 0);
    }
}
