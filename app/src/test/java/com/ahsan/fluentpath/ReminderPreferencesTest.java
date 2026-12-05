package com.ahsan.fluentpath;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.ahsan.fluentpath.reminder.ReminderPreferences;

import org.junit.Test;

import java.util.Calendar;

/**
 * JVM unit tests for ReminderPreferences delay calculations and 12-hour time formatting.
 */
public class ReminderPreferencesTest {

    @Test
    public void formatTimeDisplayHandlesMidnightNoonAndPmCorrectly() {
        assertEquals("12:00 AM", ReminderPreferences.formatTimeDisplay(0, 0));
        assertEquals("9:05 AM", ReminderPreferences.formatTimeDisplay(9, 5));
        assertEquals("12:30 PM", ReminderPreferences.formatTimeDisplay(12, 30));
        assertEquals("8:45 PM", ReminderPreferences.formatTimeDisplay(20, 45));
    }

    @Test
    public void calculateInitialDelaySchedulesSameDayWhenTargetIsInFuture() {
        Calendar now = Calendar.getInstance();
        now.set(Calendar.YEAR, 2026);
        now.set(Calendar.MONTH, Calendar.DECEMBER);
        now.set(Calendar.DAY_OF_MONTH, 5);
        now.set(Calendar.HOUR_OF_DAY, 8);
        now.set(Calendar.MINUTE, 0);
        now.set(Calendar.SECOND, 0);
        now.set(Calendar.MILLISECOND, 0);

        long delayMs = ReminderPreferences.calculateInitialDelayMillis(now.getTimeInMillis(), 9, 30);
        long expectedMs = 90L * 60L * 1000L;
        assertEquals(expectedMs, delayMs);
    }

    @Test
    public void calculateInitialDelayRollsToNextDayWhenTargetAlreadyPassed() {
        Calendar now = Calendar.getInstance();
        now.set(Calendar.YEAR, 2026);
        now.set(Calendar.MONTH, Calendar.DECEMBER);
        now.set(Calendar.DAY_OF_MONTH, 5);
        now.set(Calendar.HOUR_OF_DAY, 18);
        now.set(Calendar.MINUTE, 15);
        now.set(Calendar.SECOND, 0);
        now.set(Calendar.MILLISECOND, 0);

        long delayMs = ReminderPreferences.calculateInitialDelayMillis(now.getTimeInMillis(), 9, 0);
        long expectedMs = ((14L * 60L) + 45L) * 60L * 1000L;
        assertEquals(expectedMs, delayMs);
        assertTrue(delayMs > 0L);
    }
}
