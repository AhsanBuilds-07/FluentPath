package com.ahsan.fluentpath.ui.model;

/**
 * Simple data model representing a sample vocabulary entry for Phase 1 UI previews.
 * Real database entities and daily word selection will replace this in Phases 2 and 3.
 */
public class SampleWord {

    private final String word;
    private final String pronunciation;
    private final String partOfSpeech;
    private final String meaning;
    private final String example;
    private final String synonyms;
    private final String antonyms;
    private final boolean learned;
    private final boolean bookmarked;
    private final boolean difficult;

    public SampleWord(
            String word,
            String pronunciation,
            String partOfSpeech,
            String meaning,
            String example,
            String synonyms,
            String antonyms,
            boolean learned,
            boolean bookmarked,
            boolean difficult
    ) {
        this.word = word;
        this.pronunciation = pronunciation;
        this.partOfSpeech = partOfSpeech;
        this.meaning = meaning;
        this.example = example;
        this.synonyms = synonyms;
        this.antonyms = antonyms;
        this.learned = learned;
        this.bookmarked = bookmarked;
        this.difficult = difficult;
    }

    public String getWord() {
        return word;
    }

    public String getPronunciation() {
        return pronunciation;
    }

    public String getPartOfSpeech() {
        return partOfSpeech;
    }

    public String getMeaning() {
        return meaning;
    }

    public String getExample() {
        return example;
    }

    public String getSynonyms() {
        return synonyms;
    }

    public String getAntonyms() {
        return antonyms;
    }

    public boolean isLearned() {
        return learned;
    }

    public boolean isBookmarked() {
        return bookmarked;
    }

    public boolean isDifficult() {
        return difficult;
    }
}
