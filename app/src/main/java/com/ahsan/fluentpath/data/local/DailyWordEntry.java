package com.ahsan.fluentpath.data.local;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;

/**
 * Room Entity linking a calendar date (yyyy-MM-dd) to each word in that day's 10-word set.
 * Keeping this in its own table preserves complete date-by-date vocabulary history.
 */
@Entity(
        tableName = "daily_words",
        primaryKeys = {"assigned_date", "word_id"},
        indices = {@Index("word_id")}
)
public class DailyWordEntry {

    @NonNull
    @ColumnInfo(name = "assigned_date")
    private String assignedDate;

    @NonNull
    @ColumnInfo(name = "word_id")
    private String wordId;

    private int position;

    public DailyWordEntry(@NonNull String assignedDate, @NonNull String wordId, int position) {
        this.assignedDate = assignedDate;
        this.wordId = wordId;
        this.position = position;
    }

    @NonNull
    public String getAssignedDate() {
        return assignedDate;
    }

    public void setAssignedDate(@NonNull String assignedDate) {
        this.assignedDate = assignedDate;
    }

    @NonNull
    public String getWordId() {
        return wordId;
    }

    public void setWordId(@NonNull String wordId) {
        this.wordId = wordId;
    }

    public int getPosition() {
        return position;
    }

    public void setPosition(int position) {
        this.position = position;
    }
}
