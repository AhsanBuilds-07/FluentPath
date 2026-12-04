package com.ahsan.fluentpath.data.remote;

import java.util.List;

/**
 * Gson response models matching Free Dictionary API JSON objects.
 */
public final class DictionaryApiResponse {

    private DictionaryApiResponse() {
        // Container for DTO classes
    }

    public static class EntryDto {
        public String word;
        public String phonetic;
        public List<PhoneticDto> phonetics;
        public List<MeaningDto> meanings;
    }

    public static class PhoneticDto {
        public String text;
        public String audio;
    }

    public static class MeaningDto {
        public String partOfSpeech;
        public List<DefinitionDto> definitions;
        public List<String> synonyms;
        public List<String> antonyms;
    }

    public static class DefinitionDto {
        public String definition;
        public String example;
        public List<String> synonyms;
        public List<String> antonyms;
    }
}
