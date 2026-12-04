package com.ahsan.fluentpath;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import androidx.room.Room;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.ahsan.fluentpath.data.DailyWordSelector;
import com.ahsan.fluentpath.data.VocabularyBank;
import com.ahsan.fluentpath.data.local.DailyWordEntry;
import com.ahsan.fluentpath.data.local.FluentPathDatabase;
import com.ahsan.fluentpath.data.local.WordDao;
import com.ahsan.fluentpath.data.local.WordEntity;
import com.ahsan.fluentpath.model.Word;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Instrumented Room database tests verifying daily word persistence,
 * date history filtering, search queries, and status flags.
 */
@RunWith(AndroidJUnit4.class)
public class VocabularyDatabaseTest {

    private FluentPathDatabase database;
    private WordDao wordDao;

    @Before
    public void setUp() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        database = Room.inMemoryDatabaseBuilder(context, FluentPathDatabase.class)
                .allowMainThreadQueries()
                .build();
        wordDao = database.wordDao();

        List<WordEntity> entities = new ArrayList<>();
        for (Word word : VocabularyBank.getAllWords()) {
            entities.add(WordEntity.fromWord(word, false));
        }
        wordDao.insertWords(entities);
    }

    @After
    public void tearDown() {
        database.close();
    }

    @Test
    public void dailyEntriesPersistByDateWithoutDuplicates() {
        List<Word> allWords = VocabularyBank.getAllWords();
        DailyWordSelector.SelectionResult day1 = DailyWordSelector.selectNextDailySet(
                allWords, new HashSet<>(), 10
        );
        DailyWordSelector.SelectionResult day2 = DailyWordSelector.selectNextDailySet(
                allWords, day1.getUpdatedUsedIds(), 10
        );

        saveDailySet("2026-12-03", day1.getSelectedIds());
        saveDailySet("2026-12-04", day2.getSelectedIds());

        List<WordEntity> dec3Words = wordDao.getWordsForDate("2026-12-03");
        List<WordEntity> dec4Words = wordDao.getWordsForDate("2026-12-04");
        assertEquals(10, dec3Words.size());
        assertEquals(10, dec4Words.size());

        Set<String> ids = new HashSet<>();
        for (WordEntity entity : dec3Words) {
            ids.add(entity.getId());
        }
        for (WordEntity entity : dec4Words) {
            assertFalse(ids.contains(entity.getId()));
        }

        List<String> dates = wordDao.getAllAssignedDates();
        assertEquals(2, dates.size());
        assertEquals("2026-12-04", dates.get(0));
        assertEquals("2026-12-03", dates.get(1));
    }

    @Test
    public void searchDateAndStatusFiltersWorkTogether() {
        List<Word> allWords = VocabularyBank.getAllWords();
        DailyWordSelector.SelectionResult day1 = DailyWordSelector.selectNextDailySet(
                allWords, new HashSet<>(), 10
        );
        saveDailySet("2026-12-04", day1.getSelectedIds());

        String firstWordId = day1.getSelectedIds().get(0);
        String secondWordId = day1.getSelectedIds().get(1);

        wordDao.updateBookmarked(firstWordId, true);
        wordDao.updateLearned(firstWordId, true);
        wordDao.updateDifficult(secondWordId, true);

        List<WordEntity> bookmarked = wordDao.queryHistoryWords("2026-12-04", true, false, false, "");
        assertEquals(1, bookmarked.size());
        assertEquals(firstWordId, bookmarked.get(0).getId());

        List<WordEntity> difficult = wordDao.queryHistoryWords(null, false, true, false, "");
        assertEquals(1, difficult.size());
        assertEquals(secondWordId, difficult.get(0).getId());

        List<WordEntity> learned = wordDao.queryHistoryWords("2026-12-04", false, false, true, "");
        assertEquals(1, learned.size());
        assertTrue(learned.get(0).isLearned());

        String expectedName = wordDao.getWordById(firstWordId).getWord();
        List<WordEntity> searchResult = wordDao.queryHistoryWords(
                "2026-12-04", false, false, false, expectedName.substring(0, 3)
        );
        assertFalse(searchResult.isEmpty());
    }

    private void saveDailySet(String date, List<String> wordIds) {
        List<DailyWordEntry> entries = new ArrayList<>();
        for (int i = 0; i < wordIds.size(); i++) {
            entries.add(new DailyWordEntry(date, wordIds.get(i), i));
        }
        wordDao.insertDailyEntries(entries);
    }
}
