package com.ahsan.fluentpath.practice;

/**
 * Supported interactive practice and quiz modes in FluentPath.
 */
public enum PracticeMode {
    QUICK_MIX,
    MCQ,
    GUESS_MEANING,
    FLASHCARDS,
    FILL_BLANK,
    WORD_MATCH,
    SENTENCE_BUILD;

    public static PracticeMode fromName(String name) {
        if (name == null) {
            return QUICK_MIX;
        }
        try {
            return PracticeMode.valueOf(name);
        } catch (IllegalArgumentException ignored) {
            return QUICK_MIX;
        }
    }
}
