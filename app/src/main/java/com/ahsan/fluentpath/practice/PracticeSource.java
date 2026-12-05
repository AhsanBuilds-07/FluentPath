package com.ahsan.fluentpath.practice;

/**
 * Determines which vocabulary set a practice session draws words from.
 */
public enum PracticeSource {
    TODAY,
    REVISION,
    ALL_UNLOCKED;

    public static PracticeSource fromName(String name) {
        if (name == null) {
            return TODAY;
        }
        try {
            return PracticeSource.valueOf(name);
        } catch (IllegalArgumentException ignored) {
            return TODAY;
        }
    }
}
