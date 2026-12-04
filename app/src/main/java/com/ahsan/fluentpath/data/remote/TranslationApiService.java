package com.ahsan.fluentpath.data.remote;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

/**
 * Retrofit service interface for MyMemory on-demand English-to-Indian-language translation.
 */
public interface TranslationApiService {

    @GET("get")
    Call<TranslationApiResponse> translateText(
            @Query("q") String text,
            @Query("langpair") String langPair
    );
}
