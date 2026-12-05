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
    public void vocabularyBank_hasAtLeast120UniqueWords() {
        List<Word> allWords = VocabularyBank.getAllWords();
        assertTrue(allWords.size() >= 120);

        Set<String> uniqueIds = new HashSet<>();
        for (Word word : allWords) {
            assertTrue(uniqueIds.add(word.getId()));
        }
    }

    @Test
    public void selectNextDailySet_picksTenNonRepeatingWordsAcrossTwelveDays() {
        List<Word> allWords = VocabularyBank.getAllWords();
        Set<String> used = new HashSet<>();
        Set<String> combined = new HashSet<>();

        for (int day = 0; day < 12; day++) {
            DailyWordSelector.SelectionResult res = DailyWordSelector.selectNextDailySet(
                    allWords, used, DailyWordSelector.DAILY_WORD_COUNT);
            assertEquals(10, res.getSelectedIds().size());
            used = res.getUpdatedUsedIds();
            combined.addAll(res.getSelectedIds());
        }

        // 12 days x 10 words = 120 unique words with zero repeats
        assertEquals(120, combined.size());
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
