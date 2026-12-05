package com.ahsan.fluentpath.data;

import android.content.Context;

import androidx.annotation.NonNull;

import com.ahsan.fluentpath.data.remote.ApiClient;
import com.ahsan.fluentpath.data.remote.DictionaryApiResponse;
import com.ahsan.fluentpath.data.remote.DictionaryApiService;
import com.ahsan.fluentpath.data.remote.DictionaryEntryMapper;
import com.ahsan.fluentpath.data.remote.IndianLanguage;
import com.ahsan.fluentpath.data.remote.TranslationApiResponse;
import com.ahsan.fluentpath.data.remote.TranslationApiService;
import com.ahsan.fluentpath.model.Word;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Coordinates live A–Z English dictionary lookups, offline Room fallback,
 * My Words vault saving, and on-demand inline translations (word + meaning + real-life example).
 */
public class DictionaryRepository {

    public interface LookupCallback {
        void onSuccess(Word word, boolean isOfflineFallback);
        void onNotFound(String query);
        void onError(String message);
    }

    public static class TranslationResult {
        private final IndianLanguage language;
        private final String translatedWord;
        private final String translatedMeaning;
        private final String translatedExample;

        public TranslationResult(
                IndianLanguage language,
                String translatedWord,
                String translatedMeaning,
                String translatedExample
        ) {
            this.language = language;
            this.translatedWord = translatedWord;
            this.translatedMeaning = translatedMeaning;
            this.translatedExample = translatedExample;
        }

        public IndianLanguage getLanguage() {
            return language;
        }

        public String getTranslatedWord() {
            return translatedWord;
        }

        public String getTranslatedMeaning() {
            return translatedMeaning;
        }

        public String getTranslatedExample() {
            return translatedExample;
        }
    }

    public interface TranslationCallback {
        void onSuccess(TranslationResult result);
        void onError(String message);
    }

    private final DictionaryApiService dictionaryService;
    private final TranslationApiService translationService;
    private final DailyVocabularyRepository localRepository;
    private final Map<String, TranslationResult> translationCache = new HashMap<>();

    public DictionaryRepository(Context context) {
        this.dictionaryService = ApiClient.getDictionaryService();
        this.translationService = ApiClient.getTranslationService();
        this.localRepository = new DailyVocabularyRepository(context);
    }

    public void loadInitialWord(DailyVocabularyRepository.Callback<Word> callback) {
        localRepository.loadAllDictionaryWords(words -> {
            if (words != null && !words.isEmpty()) {
                // Prefer "Kite" or first entry for an inviting everyday example
                for (Word w : words) {
                    if ("Kite".equalsIgnoreCase(w.getWord())) {
                        callback.onResult(w);
                        return;
                    }
                }
                callback.onResult(words.get(0));
            } else {
                callback.onResult(null);
            }
        });
    }

    public void toggleBookmarkForWord(Word word, DailyVocabularyRepository.Callback<Word> callback) {
        localRepository.saveSearchedWordAndToggleBookmark(word, callback);
    }

    public void lookupWord(String rawQuery, LookupCallback callback) {
        String cleanQuery = rawQuery == null ? "" : rawQuery.trim().toLowerCase(Locale.ROOT);
        if (cleanQuery.isEmpty()) {
            callback.onNotFound("");
            return;
        }

        dictionaryService.lookupWord(cleanQuery).enqueue(new Callback<List<DictionaryApiResponse.EntryDto>>() {
            @Override
            public void onResponse(
                    @NonNull Call<List<DictionaryApiResponse.EntryDto>> call,
                    @NonNull Response<List<DictionaryApiResponse.EntryDto>> response
            ) {
                if (response.isSuccessful() && response.body() != null) {
                    Word mapped = DictionaryEntryMapper.toWord(response.body());
                    if (mapped != null) {
                        mergeLocalBookmarkStatus(mapped, merged -> callback.onSuccess(merged, false));
                        return;
                    }
                }

                if (response.code() == 404) {
                    fallbackOrNotFound(cleanQuery, callback);
                } else {
                    fallbackOrError(cleanQuery, "Dictionary service returned status " + response.code(), callback);
                }
            }

            @Override
            public void onFailure(
                    @NonNull Call<List<DictionaryApiResponse.EntryDto>> call,
                    @NonNull Throwable t
            ) {
                fallbackOrError(cleanQuery, "Unable to reach dictionary service. Check your internet connection.", callback);
            }
        });
    }

    private void mergeLocalBookmarkStatus(Word apiWord, DailyVocabularyRepository.Callback<Word> callback) {
        localRepository.findDictionaryWord(apiWord.getWord(), local -> {
            Word resultWord = apiWord;
            if (local != null) {
                if (!isBlank(local.getCommonPhrases())) {
                    resultWord = new Word(
                            apiWord.getId(),
                            apiWord.getWord(),
                            apiWord.getPronunciation(),
                            apiWord.getPartOfSpeech(),
                            apiWord.getMeaning(),
                            apiWord.getExample(),
                            apiWord.getSynonyms(),
                            apiWord.getAntonyms(),
                            local.getCommonPhrases()
                    );
                }
                resultWord.setBookmarked(local.isBookmarked());
                resultWord.setLearned(local.isLearned());
                resultWord.setDifficult(local.isDifficult());
            }
            callback.onResult(resultWord);
        });
    }

    public void translateOnDemand(
            String word,
            String meaning,
            String example,
            IndianLanguage language,
            TranslationCallback callback
    ) {
        if (word == null || word.trim().isEmpty() || language == null) {
            callback.onError("No word available to translate.");
            return;
        }

        String normalizedWord = word.trim().toLowerCase(Locale.ROOT);
        String cacheKey = normalizedWord + "|" + language.getCode();
        TranslationResult cached = translationCache.get(cacheKey);
        if (cached != null) {
            callback.onSuccess(cached);
            return;
        }

        String langPair = "en|" + language.getCode();
        translationService.translateText(normalizedWord, langPair).enqueue(new Callback<>() {
            @Override
            public void onResponse(
                    @NonNull Call<TranslationApiResponse> call,
                    @NonNull Response<TranslationApiResponse> response
            ) {
                if (!response.isSuccessful() || response.body() == null
                        || response.body().responseData == null
                        || isBlank(response.body().responseData.translatedText)) {
                    callback.onError("Translation unavailable right now. Please try again.");
                    return;
                }

                String translatedWord = response.body().responseData.translatedText.trim();
                translateMeaningThenExample(
                        meaning == null ? "" : meaning.trim(),
                        example == null ? "" : example.trim(),
                        language,
                        langPair,
                        cacheKey,
                        translatedWord,
                        callback
                );
            }

            @Override
            public void onFailure(@NonNull Call<TranslationApiResponse> call, @NonNull Throwable t) {
                callback.onError("Could not translate. Check your internet connection.");
            }
        });
    }

    private void translateMeaningThenExample(
            String meaning,
            String example,
            IndianLanguage language,
            String langPair,
            String cacheKey,
            String translatedWord,
            TranslationCallback callback
    ) {
        if (isBlank(meaning)) {
            translateExampleStep("", example, language, langPair, cacheKey, translatedWord, callback);
            return;
        }

        translationService.translateText(meaning, langPair).enqueue(new Callback<>() {
            @Override
            public void onResponse(
                    @NonNull Call<TranslationApiResponse> call,
                    @NonNull Response<TranslationApiResponse> response
            ) {
                String translatedMeaning = "";
                if (response.isSuccessful()
                        && response.body() != null
                        && response.body().responseData != null
                        && !isBlank(response.body().responseData.translatedText)) {
                    translatedMeaning = response.body().responseData.translatedText.trim();
                }
                translateExampleStep(
                        translatedMeaning, example, language, langPair, cacheKey, translatedWord, callback
                );
            }

            @Override
            public void onFailure(@NonNull Call<TranslationApiResponse> call, @NonNull Throwable t) {
                translateExampleStep("", example, language, langPair, cacheKey, translatedWord, callback);
            }
        });
    }

    private void translateExampleStep(
            String translatedMeaning,
            String example,
            IndianLanguage language,
            String langPair,
            String cacheKey,
            String translatedWord,
            TranslationCallback callback
    ) {
        if (isBlank(example)) {
            TranslationResult result = new TranslationResult(language, translatedWord, translatedMeaning, "");
            translationCache.put(cacheKey, result);
            callback.onSuccess(result);
            return;
        }

        translationService.translateText(example, langPair).enqueue(new Callback<>() {
            @Override
            public void onResponse(
                    @NonNull Call<TranslationApiResponse> call,
                    @NonNull Response<TranslationApiResponse> response
            ) {
                String translatedExample = "";
                if (response.isSuccessful()
                        && response.body() != null
                        && response.body().responseData != null
                        && !isBlank(response.body().responseData.translatedText)) {
                    translatedExample = response.body().responseData.translatedText.trim();
                }
                TranslationResult result = new TranslationResult(
                        language, translatedWord, translatedMeaning, translatedExample
                );
                translationCache.put(cacheKey, result);
                callback.onSuccess(result);
            }

            @Override
            public void onFailure(@NonNull Call<TranslationApiResponse> call, @NonNull Throwable t) {
                TranslationResult result = new TranslationResult(
                        language, translatedWord, translatedMeaning, ""
                );
                translationCache.put(cacheKey, result);
                callback.onSuccess(result);
            }
        });
    }

    private void fallbackOrNotFound(String query, LookupCallback callback) {
        localRepository.findDictionaryWord(query, localWord -> {
            if (localWord != null) {
                callback.onSuccess(localWord, true);
            } else {
                callback.onNotFound(query);
            }
        });
    }

    private void fallbackOrError(String query, String errorMessage, LookupCallback callback) {
        localRepository.findDictionaryWord(query, localWord -> {
            if (localWord != null) {
                callback.onSuccess(localWord, true);
            } else {
                callback.onError(errorMessage);
            }
        });
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
