package com.ahsan.fluentpath;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.ahsan.fluentpath.data.DailyWordSelector;
import com.ahsan.fluentpath.data.VocabularyBank;
import com.ahsan.fluentpath.model.Word;

import org.junit.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class DailyWordSelectorTest {

    @Test
    public void vocabularyBank_hasAtLeastThirtyUniqueWords() {
        List<Word> allWords = VocabularyBank.getAllWords();
        assertTrue(allWords.size() >= 30);

        Set<String> uniqueIds = new HashSet<>();
        for (Word word : allWords) {
            assertTrue(uniqueIds.add(word.getId()));
        }
    }

    @Test
    public void selectNextDailySet_picksTenNonRepeatingWordsAcrossThreeDays() {
        List<Word> allWords = VocabularyBank.getAllWords();

        DailyWordSelector.SelectionResult day1 = DailyWordSelector.selectNextDailySet(
                allWords, new HashSet<>(), DailyWordSelector.DAILY_WORD_COUNT);
        assertEquals(10, day1.getSelectedIds().size());

        DailyWordSelector.SelectionResult day2 = DailyWordSelector.selectNextDailySet(
                allWords, day1.getUpdatedUsedIds(), DailyWordSelector.DAILY_WORD_COUNT);
        assertEquals(10, day2.getSelectedIds().size());

        DailyWordSelector.SelectionResult day3 = DailyWordSelector.selectNextDailySet(
                allWords, day2.getUpdatedUsedIds(), DailyWordSelector.DAILY_WORD_COUNT);
        assertEquals(10, day3.getSelectedIds().size());

        Set<String> combined = new HashSet<>();
        combined.addAll(day1.getSelectedIds());
        combined.addAll(day2.getSelectedIds());
        combined.addAll(day3.getSelectedIds());

        // 3 days x 10 words = 30 unique words with zero repeats
        assertEquals(30, combined.size());
    }

    @Test
    public void selectNextDailySet_resetsGracefullyWhenBankExhausted() {
        List<Word> allWords = VocabularyBank.getAllWords();
        Set<String> allUsed = new HashSet<>();
        for (Word word : allWords) {
            allUsed.add(word.getId());
        }

        DailyWordSelector.SelectionResult nextDay = DailyWordSelector.selectNextDailySet(
                allWords, allUsed, DailyWordSelector.DAILY_WORD_COUNT);

        assertEquals(10, nextDay.getSelectedIds().size());
        assertFalse(nextDay.getUpdatedUsedIds().isEmpty());
    }
}
