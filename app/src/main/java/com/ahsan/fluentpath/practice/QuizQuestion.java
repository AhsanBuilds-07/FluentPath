package com.ahsan.fluentpath.practice;

import com.ahsan.fluentpath.model.Word;

import java.util.Collections;
import java.util.List;

/**
 * Immutable question model used by MCQ, Guess the Meaning, Fill in the Blanks, and Sentence Building.
 */
public class QuizQuestion {

    private final PracticeMode questionType;
    private final Word targetWord;
    private final String promptText;
    private final String supportingHint;
    private final List<String> options;
    private final int correctOptionIndex;
    private final List<String> expectedTokens;
    private final List<String> shuffledTokens;

    public QuizQuestion(
            PracticeMode questionType,
            Word targetWord,
            String promptText,
            String supportingHint,
            List<String> options,
            int correctOptionIndex,
            List<String> expectedTokens,
            List<String> shuffledTokens
    ) {
        this.questionType = questionType;
        this.targetWord = targetWord;
        this.promptText = promptText;
        this.supportingHint = supportingHint;
        this.options = options == null ? Collections.emptyList() : options;
        this.correctOptionIndex = correctOptionIndex;
        this.expectedTokens = expectedTokens == null ? Collections.emptyList() : expectedTokens;
        this.shuffledTokens = shuffledTokens == null ? Collections.emptyList() : shuffledTokens;
    }

    public PracticeMode getQuestionType() {
        return questionType;
    }

    public Word getTargetWord() {
        return targetWord;
    }

    public String getPromptText() {
        return promptText;
    }

    public String getSupportingHint() {
        return supportingHint;
    }

    public List<String> getOptions() {
        return options;
    }

    public int getCorrectOptionIndex() {
        return correctOptionIndex;
    }

    public List<String> getExpectedTokens() {
        return expectedTokens;
    }

    public List<String> getShuffledTokens() {
        return shuffledTokens;
    }
}
