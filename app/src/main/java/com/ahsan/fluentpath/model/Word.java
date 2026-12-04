package com.ahsan.fluentpath.model;

/**
 * Represents an English vocabulary word along with learning details and user progress flags.
 */
public class Word {

    private final String id;
    private final String word;
    private final String pronunciation;
    private final String partOfSpeech;
    private final String meaning;
    private final String example;
    private final String synonyms;
    private final String antonyms;
    private final String commonPhrases;

    private boolean learned;
    private boolean bookmarked;
    private boolean difficult;

    public Word(
            String id,
            String word,
            String pronunciation,
            String partOfSpeech,
            String meaning,
            String example,
            String synonyms,
            String antonyms,
            String commonPhrases
    ) {
        this.id = id;
        this.word = word;
        this.pronunciation = pronunciation;
        this.partOfSpeech = partOfSpeech;
        this.meaning = meaning;
        this.example = example;
        this.synonyms = synonyms;
        this.antonyms = antonyms;
        this.commonPhrases = commonPhrases;
    }

    public String getId() {
        return id;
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

    public String getCommonPhrases() {
        return commonPhrases;
    }

    public boolean isLearned() {
        return learned;
    }

    public void setLearned(boolean learned) {
        this.learned = learned;
    }

    public boolean isBookmarked() {
        return bookmarked;
    }

    public void setBookmarked(boolean bookmarked) {
        this.bookmarked = bookmarked;
    }

    public boolean isDifficult() {
        return difficult;
    }

    public void setDifficult(boolean difficult) {
        this.difficult = difficult;
    }

    /**
     * Creates a fresh copy of this word so UI lists can update state safely.
     */
    public Word copy() {
        Word cloned = new Word(
                id,
                word,
                pronunciation,
                partOfSpeech,
                meaning,
                example,
                synonyms,
                antonyms,
                commonPhrases
        );
        cloned.setLearned(learned);
        cloned.setBookmarked(bookmarked);
        cloned.setDifficult(difficult);
        return cloned;
    }
}
