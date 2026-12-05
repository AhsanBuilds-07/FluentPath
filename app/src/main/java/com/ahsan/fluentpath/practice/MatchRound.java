package com.ahsan.fluentpath.practice;

import com.ahsan.fluentpath.model.Word;

import java.util.List;

/**
 * Holds a single round of Word Matching with independently shuffled left words and right meanings.
 */
public class MatchRound {

    private final List<Word> leftWords;
    private final List<Word> rightMeanings;

    public MatchRound(List<Word> leftWords, List<Word> rightMeanings) {
        this.leftWords = leftWords;
        this.rightMeanings = rightMeanings;
    }

    public List<Word> getLeftWords() {
        return leftWords;
    }

    public List<Word> getRightMeanings() {
        return rightMeanings;
    }
}
