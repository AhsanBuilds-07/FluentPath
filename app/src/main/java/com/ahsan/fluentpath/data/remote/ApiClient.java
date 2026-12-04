package com.ahsan.fluentpath.data.remote;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Provides singleton Retrofit service instances for English dictionary lookup and translation.
 */
public final class ApiClient {

    private static final String DICTIONARY_BASE_URL = "https://api.dictionaryapi.dev/";
    private static final String TRANSLATION_BASE_URL = "https://api.mymemory.translated.net/";

    private static volatile DictionaryApiService dictionaryService;
    private static volatile TranslationApiService translationService;

    private ApiClient() {
        // Singleton provider
    }

    private static OkHttpClient createHttpClient() {
        return new OkHttpClient.Builder()
                .connectTimeout(12, TimeUnit.SECONDS)
                .readTimeout(12, TimeUnit.SECONDS)
                .build();
    }

    public static DictionaryApiService getDictionaryService() {
        if (dictionaryService == null) {
            synchronized (ApiClient.class) {
                if (dictionaryService == null) {
                    Retrofit retrofit = new Retrofit.Builder()
                            .baseUrl(DICTIONARY_BASE_URL)
                            .client(createHttpClient())
                            .addConverterFactory(GsonConverterFactory.create())
                            .build();
                    dictionaryService = retrofit.create(DictionaryApiService.class);
                }
            }
        }
        return dictionaryService;
    }

    public static TranslationApiService getTranslationService() {
        if (translationService == null) {
            synchronized (ApiClient.class) {
                if (translationService == null) {
                    Retrofit retrofit = new Retrofit.Builder()
                            .baseUrl(TRANSLATION_BASE_URL)
                            .client(createHttpClient())
                            .addConverterFactory(GsonConverterFactory.create())
                            .build();
                    translationService = retrofit.create(TranslationApiService.class);
                }
            }
        }
        return translationService;
    }
}
