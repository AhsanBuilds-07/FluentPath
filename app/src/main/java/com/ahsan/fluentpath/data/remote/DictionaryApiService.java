package com.ahsan.fluentpath.data.remote;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;

/**
 * Retrofit service interface for Free Dictionary API (https://api.dictionaryapi.dev/).
 */
public interface DictionaryApiService {

    @GET("api/v2/entries/en/{word}")
    Call<List<DictionaryApiResponse.EntryDto>> lookupWord(@Path("word") String word);
}
