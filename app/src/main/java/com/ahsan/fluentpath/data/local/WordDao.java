package com.ahsan.fluentpath.data.local;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

/**
 * Data Access Object (DAO) defining all SQLite queries for vocabulary words and daily history.
 */
@Dao
public interface WordDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insertWords(List<WordEntity> words);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertDailyEntries(List<DailyWordEntry> entries);

    @Query("SELECT * FROM words ORDER BY id ASC")
    List<WordEntity> getAllWords();

    @Query("SELECT * FROM words WHERE id = :wordId LIMIT 1")
    WordEntity getWordById(String wordId);

    @Query("SELECT * FROM words WHERE LOWER(word) = LOWER(:wordName) LIMIT 1")
    WordEntity getWordByExactName(String wordName);

    @Query("SELECT w.* FROM words w "
            + "INNER JOIN daily_words d ON w.id = d.word_id "
            + "WHERE d.assigned_date = :date "
            + "ORDER BY d.position ASC")
    List<WordEntity> getWordsForDate(String date);

    @Query("SELECT COUNT(*) FROM daily_words WHERE assigned_date = :date")
    int getDailyEntryCountForDate(String date);

    @Query("SELECT DISTINCT assigned_date FROM daily_words ORDER BY assigned_date DESC")
    List<String> getAllAssignedDates();

    @Query("SELECT COUNT(*) FROM words WHERE bookmarked = 1")
    int getBookmarkedCount();

    @Query("SELECT COUNT(*) FROM words WHERE learned = 1")
    int getTotalLearnedCount();

    @Query("SELECT * FROM words WHERE bookmarked = 1 OR difficult = 1 ORDER BY difficult DESC, word ASC")
    List<WordEntity> getRevisionWords();

    @Query("SELECT COUNT(*) FROM words w "
            + "INNER JOIN daily_words d ON w.id = d.word_id "
            + "WHERE d.assigned_date = :date AND w.learned = 1")
    int getLearnedCountForDate(String date);

    @Query("UPDATE words SET learned = :learned WHERE id = :wordId")
    void updateLearned(String wordId, boolean learned);

    @Query("UPDATE words SET bookmarked = :bookmarked WHERE id = :wordId")
    void updateBookmarked(String wordId, boolean bookmarked);

    @Query("UPDATE words SET difficult = :difficult WHERE id = :wordId")
    void updateDifficult(String wordId, boolean difficult);

    @Query("UPDATE words SET used_in_cycle = 0")
    void clearUsedInCycle();

    @Query("UPDATE words SET used_in_cycle = 1 WHERE id IN (:wordIds)")
    void markWordsUsedInCycle(List<String> wordIds);

    @Query("SELECT DISTINCT w.* FROM words w "
            + "LEFT JOIN daily_words d ON w.id = d.word_id "
            + "WHERE (d.word_id IS NOT NULL OR w.learned = 1 OR w.bookmarked = 1 OR w.difficult = 1) "
            + "AND (:dateFilter IS NULL OR d.assigned_date = :dateFilter) "
            + "AND (:onlyBookmarked = 0 OR w.bookmarked = 1) "
            + "AND (:onlyDifficult = 0 OR w.difficult = 1) "
            + "AND (:onlyLearned = 0 OR w.learned = 1) "
            + "AND (:query = '' OR LOWER(w.word) LIKE '%' || LOWER(:query) || '%' "
            + "OR LOWER(w.meaning) LIKE '%' || LOWER(:query) || '%') "
            + "ORDER BY COALESCE(d.assigned_date, '') DESC, COALESCE(d.position, 999) ASC, w.word ASC")
    List<WordEntity> queryHistoryWords(
            String dateFilter,
            boolean onlyBookmarked,
            boolean onlyDifficult,
            boolean onlyLearned,
            String query
    );
}
