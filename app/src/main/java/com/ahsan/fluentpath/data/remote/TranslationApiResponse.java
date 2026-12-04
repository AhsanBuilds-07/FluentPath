package com.ahsan.fluentpath.data.remote;

import com.google.gson.annotations.SerializedName;

/**
 * Gson response model for MyMemory Translation API.
 */
public class TranslationApiResponse {

    @SerializedName("responseData")
    public ResponseData responseData;

    @SerializedName("responseStatus")
    public int responseStatus;

    @SerializedName("responseDetails")
    public String responseDetails;

    public static class ResponseData {
        @SerializedName("translatedText")
        public String translatedText;
    }
}
