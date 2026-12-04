package com.ahsan.fluentpath.data.local;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.ahsan.fluentpath.model.Word;

/**
 * Room Entity representing a vocabulary word stored in the local SQLite database.
 */
@Entity(tableName = "words")
public class WordEntity {

    @PrimaryKey
    @NonNull
    private String id;

    @NonNull
    private String word;

    private String pronunciation;

    @ColumnInfo(name = "part_of_speech")
    private String partOfSpeech;

    private String meaning;
    private String example;
    private String synonyms;
    private String antonyms;

    @ColumnInfo(name = "common_phrases")
    private String commonPhrases;

    private boolean learned;
    private boolean bookmarked;
    private boolean difficult;

    @ColumnInfo(name = "used_in_cycle")
    private boolean usedInCycle;

    public WordEntity(
            @NonNull String id,
            @NonNull String word,
            String pronunciation,
            String partOfSpeech,
            String meaning,
            String example,
            String synonyms,
            String antonyms,
            String commonPhrases,
            boolean learned,
            boolean bookmarked,
            boolean difficult,
            boolean usedInCycle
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
        this.learned = learned;
        this.bookmarked = bookmarked;
        this.difficult = difficult;
        this.usedInCycle = usedInCycle;
    }

    public static WordEntity fromWord(Word word, boolean usedInCycle) {
        return new WordEntity(
                word.getId(),
                word.getWord(),
                word.getPronunciation(),
                word.getPartOfSpeech(),
                word.getMeaning(),
                word.getExample(),
                word.getSynonyms(),
                word.getAntonyms(),
                word.getCommonPhrases(),
                word.isLearned(),
                word.isBookmarked(),
                word.isDifficult(),
                usedInCycle
        );
    }

    public Word toWord() {
        Word model = new Word(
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
        model.setLearned(learned);
        model.setBookmarked(bookmarked);
        model.setDifficult(difficult);
        return model;
    }

    @NonNull
    public String getId() {
        return id;
    }

    public void setId(@NonNull String id) {
        this.id = id;
    }

    @NonNull
    public String getWord() {
        return word;
    }

    public void setWord(@NonNull String word) {
        this.word = word;
    }

    public String getPronunciation() {
        return pronunciation;
    }

    public void setPronunciation(String pronunciation) {
        this.pronunciation = pronunciation;
    }

    public String getPartOfSpeech() {
        return partOfSpeech;
    }

    public void setPartOfSpeech(String partOfSpeech) {
        this.partOfSpeech = partOfSpeech;
    }

    public String getMeaning() {
        return meaning;
    }

    public void setMeaning(String meaning) {
        this.meaning = meaning;
    }

    public String getExample() {
        return example;
    }

    public void setExample(String example) {
        this.example = example;
    }

    public String getSynonyms() {
        return synonyms;
    }

    public void setSynonyms(String synonyms) {
        this.synonyms = synonyms;
    }

    public String getAntonyms() {
        return antonyms;
    }

    public void setAntonyms(String antonyms) {
        this.antonyms = antonyms;
    }

    public String getCommonPhrases() {
        return commonPhrases;
    }

    public void setCommonPhrases(String commonPhrases) {
        this.commonPhrases = commonPhrases;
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

    public boolean isUsedInCycle() {
        return usedInCycle;
    }

    public void setUsedInCycle(boolean usedInCycle) {
        this.usedInCycle = usedInCycle;
    }
}
