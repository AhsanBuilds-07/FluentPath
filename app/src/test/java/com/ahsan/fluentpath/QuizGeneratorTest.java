package com.ahsan.fluentpath;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import com.ahsan.fluentpath.data.VocabularyBank;
import com.ahsan.fluentpath.model.Word;
import com.ahsan.fluentpath.practice.MatchRound;
import com.ahsan.fluentpath.practice.PracticeMode;
import com.ahsan.fluentpath.practice.QuizGenerator;
import com.ahsan.fluentpath.practice.QuizQuestion;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * JVM unit tests verifying QuizGenerator output for all interactive practice modes.
 */
public class QuizGeneratorTest {

    @Test
    public void mcqQuestionsHaveFourUniqueOptionsAndValidCorrectAnswer() {
        List<Word> allWords = VocabularyBank.getAllWords();
        List<Word> sample = allWords.subList(0, 10);

        List<QuizQuestion> questions = QuizGenerator.generateSessionQuestions(
                sample, allWords, PracticeMode.MCQ, 10, new Random(42L)
        );

        assertEquals(10, questions.size());
        for (QuizQuestion question : questions) {
            assertEquals(PracticeMode.MCQ, question.getQuestionType());
            assertEquals(4, question.getOptions().size());
            assertEquals(
                    question.getTargetWord().getMeaning(),
                    question.getOptions().get(question.getCorrectOptionIndex())
            );
            Set<String> uniqueOptions = new HashSet<>(question.getOptions());
            assertEquals(4, uniqueOptions.size());
        }
    }

    @Test
    public void guessMeaningQuestionsHaveWordAsCorrectOption() {
        List<Word> allWords = VocabularyBank.getAllWords();
        List<Word> sample = allWords.subList(0, 8);

        List<QuizQuestion> questions = QuizGenerator.generateSessionQuestions(
                sample, allWords, PracticeMode.GUESS_MEANING, 8, new Random(7L)
        );

        assertEquals(8, questions.size());
        for (QuizQuestion question : questions) {
            assertEquals(PracticeMode.GUESS_MEANING, question.getQuestionType());
            assertEquals(question.getTargetWord().getMeaning(), question.getPromptText());
            assertEquals(
                    question.getTargetWord().getWord(),
                    question.getOptions().get(question.getCorrectOptionIndex())
            );
        }
    }

    @Test
    public void fillBlankMasksTargetWordInAllVocabularyBankSentences() {
        List<Word> allWords = VocabularyBank.getAllWords();

        for (Word word : allWords) {
            String masked = QuizGenerator.maskWordInExample(word);
            assertTrue("Expected blank in masked sentence for " + word.getWord(), masked.contains("______"));
        }

        List<QuizQuestion> questions = QuizGenerator.generateSessionQuestions(
                allWords.subList(0, 10), allWords, PracticeMode.FILL_BLANK, 10, new Random(19L)
        );
        assertEquals(10, questions.size());
        for (QuizQuestion q : questions) {
            assertTrue(q.getPromptText().contains("______"));
            assertEquals(q.getTargetWord().getWord(), q.getOptions().get(q.getCorrectOptionIndex()));
        }
    }

    @Test
    public void sentenceBuildingPreservesAllTokensAndShufflesOrder() {
        List<Word> allWords = VocabularyBank.getAllWords();
        List<QuizQuestion> questions = QuizGenerator.generateSessionQuestions(
                allWords.subList(0, 6), allWords, PracticeMode.SENTENCE_BUILD, 6, new Random(99L)
        );

        assertEquals(6, questions.size());
        for (QuizQuestion question : questions) {
            assertEquals(PracticeMode.SENTENCE_BUILD, question.getQuestionType());
            List<String> expected = question.getExpectedTokens();
            List<String> shuffled = question.getShuffledTokens();
            assertEquals(expected.size(), shuffled.size());
            assertNotEquals(expected, shuffled);

            List<String> sortedExpected = new ArrayList<>(expected);
            List<String> sortedShuffled = new ArrayList<>(shuffled);
            sortedExpected.sort(String::compareTo);
            sortedShuffled.sort(String::compareTo);
            assertEquals(sortedExpected, sortedShuffled);
        }
    }

    @Test
    public void quickMixIncludesMultipleQuestionTypes() {
        List<Word> allWords = VocabularyBank.getAllWords();
        List<QuizQuestion> questions = QuizGenerator.generateSessionQuestions(
                allWords.subList(0, 10), allWords, PracticeMode.QUICK_MIX, 10, new Random(11L)
        );

        assertEquals(10, questions.size());
        Set<PracticeMode> seenModes = new HashSet<>();
        for (QuizQuestion q : questions) {
            seenModes.add(q.getQuestionType());
        }
        assertTrue(seenModes.contains(PracticeMode.MCQ));
        assertTrue(seenModes.contains(PracticeMode.GUESS_MEANING));
        assertTrue(seenModes.contains(PracticeMode.FILL_BLANK));
        assertTrue(seenModes.contains(PracticeMode.SENTENCE_BUILD));
    }

    @Test
    public void matchRoundsHaveMatchingWordSetsWithShuffledRightColumn() {
        List<Word> allWords = VocabularyBank.getAllWords();
        List<MatchRound> rounds = QuizGenerator.generateMatchRounds(
                allWords.subList(0, 10), 4, new Random(123L)
        );

        assertFalse(rounds.isEmpty());
        for (MatchRound round : rounds) {
            assertEquals(round.getLeftWords().size(), round.getRightMeanings().size());
            assertNotEquals(round.getLeftWords(), round.getRightMeanings());

            Set<String> leftIds = new HashSet<>();
            Set<String> rightIds = new HashSet<>();
            for (Word w : round.getLeftWords()) {
                leftIds.add(w.getId());
            }
            for (Word w : round.getRightMeanings()) {
                rightIds.add(w.getId());
            }
            assertEquals(leftIds, rightIds);
        }
    }
}
