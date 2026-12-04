package com.ahsan.fluentpath.data.remote;

import com.ahsan.fluentpath.model.Word;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Pure Java mapper that converts Free Dictionary API DTOs into FluentPath's Word model.
 */
public final class DictionaryEntryMapper {

    private static final int MAX_SYNONYMS_OR_ANTONYMS = 6;

    private DictionaryEntryMapper() {
        // Utility class
    }

    public static Word toWord(List<DictionaryApiResponse.EntryDto> entries) {
        if (entries == null || entries.isEmpty()) {
            return null;
        }

        DictionaryApiResponse.EntryDto primary = entries.get(0);
        if (primary == null || isBlank(primary.word)) {
            return null;
        }

        String displayWord = capitalizeFirst(primary.word.trim());
        String pronunciation = extractPronunciation(entries);
        String partOfSpeech = "";
        String meaning = "";
        String example = "";
        Set<String> synonyms = new LinkedHashSet<>();
        Set<String> antonyms = new LinkedHashSet<>();

        for (DictionaryApiResponse.EntryDto entry : entries) {
            if (entry == null || entry.meanings == null) {
                continue;
            }
            for (DictionaryApiResponse.MeaningDto meaningDto : entry.meanings) {
                if (meaningDto == null) {
                    continue;
                }
                if (isBlank(partOfSpeech) && !isBlank(meaningDto.partOfSpeech)) {
                    partOfSpeech = capitalizeFirst(meaningDto.partOfSpeech.trim());
                }
                addLimited(synonyms, meaningDto.synonyms);
                addLimited(antonyms, meaningDto.antonyms);

                if (meaningDto.definitions != null) {
                    for (DictionaryApiResponse.DefinitionDto def : meaningDto.definitions) {
                        if (def == null) {
                            continue;
                        }
                        if (isBlank(meaning) && !isBlank(def.definition)) {
                            meaning = def.definition.trim();
                        }
                        if (isBlank(example) && !isBlank(def.example)) {
                            example = def.example.trim();
                        }
                        addLimited(synonyms, def.synonyms);
                        addLimited(antonyms, def.antonyms);
                    }
                }
            }
        }

        if (isBlank(meaning)) {
            return null;
        }
        if (isBlank(pronunciation)) {
            pronunciation = "—";
        }
        if (isBlank(partOfSpeech)) {
            partOfSpeech = "Word";
        }

        String synonymsText = synonyms.isEmpty() ? "None listed" : joinWithComma(synonyms);
        String antonymsText = antonyms.isEmpty() ? "None listed" : joinWithComma(antonyms);

        return new Word(
                "api_" + displayWord.toLowerCase(Locale.ROOT),
                displayWord,
                pronunciation,
                partOfSpeech,
                meaning,
                example,
                synonymsText,
                antonymsText,
                ""
        );
    }

    private static String extractPronunciation(List<DictionaryApiResponse.EntryDto> entries) {
        for (DictionaryApiResponse.EntryDto entry : entries) {
            if (entry == null) {
                continue;
            }
            if (!isBlank(entry.phonetic)) {
                return entry.phonetic.trim();
            }
            if (entry.phonetics != null) {
                for (DictionaryApiResponse.PhoneticDto phoneticDto : entry.phonetics) {
                    if (phoneticDto != null && !isBlank(phoneticDto.text)) {
                        return phoneticDto.text.trim();
                    }
                }
            }
        }
        return "";
    }

    private static void addLimited(Set<String> target, List<String> source) {
        if (source == null || target.size() >= MAX_SYNONYMS_OR_ANTONYMS) {
            return;
        }
        for (String item : source) {
            if (target.size() >= MAX_SYNONYMS_OR_ANTONYMS) {
                break;
            }
            if (!isBlank(item)) {
                target.add(item.trim());
            }
        }
    }

    private static String joinWithComma(Set<String> items) {
        List<String> list = new ArrayList<>(items);
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) {
                builder.append(", ");
            }
            builder.append(list.get(i));
        }
        return builder.toString();
    }

    private static String capitalizeFirst(String text) {
        if (isBlank(text)) {
            return "";
        }
        String trimmed = text.trim();
        if (trimmed.length() == 1) {
            return trimmed.toUpperCase(Locale.ROOT);
        }
        return trimmed.substring(0, 1).toUpperCase(Locale.ROOT) + trimmed.substring(1);
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
