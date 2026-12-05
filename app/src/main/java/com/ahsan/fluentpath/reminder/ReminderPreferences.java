package com.ahsan.fluentpath.reminder;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Calendar;
import java.util.Locale;

/**
 * Stores daily vocabulary reminder preferences (enabled flag and preferred hour/minute)
 * and provides pure Java time-delay and formatting helpers.
 */
public class ReminderPreferences {

    private static final String PREFS_NAME = "fluentpath_reminder_prefs";
    private static final String KEY_REMINDER_ENABLED = "reminder_enabled";
    private static final String KEY_REMINDER_HOUR = "reminder_hour";
    private static final String KEY_REMINDER_MINUTE = "reminder_minute";

    public static final int DEFAULT_HOUR = 9;
    public static final int DEFAULT_MINUTE = 0;

    private final SharedPreferences prefs;

    public ReminderPreferences(Context context) {
        this.prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public boolean isReminderEnabled() {
        return prefs.getBoolean(KEY_REMINDER_ENABLED, false);
    }

    public void setReminderEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_REMINDER_ENABLED, enabled).apply();
    }

    public int getReminderHour() {
        int hour = prefs.getInt(KEY_REMINDER_HOUR, DEFAULT_HOUR);
        return clampHour(hour);
    }

    public int getReminderMinute() {
        int minute = prefs.getInt(KEY_REMINDER_MINUTE, DEFAULT_MINUTE);
        return clampMinute(minute);
    }

    public void setReminderTime(int hourOfDay, int minute) {
        prefs.edit()
                .putInt(KEY_REMINDER_HOUR, clampHour(hourOfDay))
                .putInt(KEY_REMINDER_MINUTE, clampMinute(minute))
                .apply();
    }

    public String getFormattedTime() {
        return formatTimeDisplay(getReminderHour(), getReminderMinute());
    }

    public static String formatTimeDisplay(int hour24, int minute) {
        int safeHour = clampHour(hour24);
        int safeMinute = clampMinute(minute);
        String period = safeHour >= 12 ? "PM" : "AM";
        int hour12 = safeHour % 12;
        if (hour12 == 0) {
            hour12 = 12;
        }
        return String.format(Locale.US, "%d:%02d %s", hour12, safeMinute, period);
    }

    /**
     * Calculates delay in milliseconds from {@code nowMillis} to the next occurrence of
     * {@code targetHour:targetMinute} in the device's local timezone.
     */
    public static long calculateInitialDelayMillis(
            long nowMillis,
            int targetHour,
            int targetMinute
    ) {
        Calendar now = Calendar.getInstance();
        now.setTimeInMillis(nowMillis);

        Calendar next = Calendar.getInstance();
        next.setTimeInMillis(nowMillis);
        next.set(Calendar.HOUR_OF_DAY, clampHour(targetHour));
        next.set(Calendar.MINUTE, clampMinute(targetMinute));
        next.set(Calendar.SECOND, 0);
        next.set(Calendar.MILLISECOND, 0);

        if (next.getTimeInMillis() <= now.getTimeInMillis()) {
            next.add(Calendar.DAY_OF_YEAR, 1);
        }

        return Math.max(0L, next.getTimeInMillis() - now.getTimeInMillis());
    }

    private static int clampHour(int hour) {
        return Math.max(0, Math.min(23, hour));
    }

    private static int clampMinute(int minute) {
        return Math.max(0, Math.min(59, minute));
    }
}
