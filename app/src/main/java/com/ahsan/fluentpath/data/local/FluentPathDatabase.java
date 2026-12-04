package com.ahsan.fluentpath.data.local;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Room Database singleton for FluentPath, storing words and daily vocabulary history.
 */
@Database(
        entities = {WordEntity.class, DailyWordEntry.class},
        version = 1,
        exportSchema = false
)
public abstract class FluentPathDatabase extends RoomDatabase {

    private static final String DATABASE_NAME = "fluentpath_db";
    private static volatile FluentPathDatabase instance;

    private static final ExecutorService databaseExecutor = Executors.newSingleThreadExecutor();

    public abstract WordDao wordDao();

    public static FluentPathDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (FluentPathDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    FluentPathDatabase.class,
                                    DATABASE_NAME
                            )
                            .build();
                }
            }
        }
        return instance;
    }

    public static ExecutorService getDatabaseExecutor() {
        return databaseExecutor;
    }
}
