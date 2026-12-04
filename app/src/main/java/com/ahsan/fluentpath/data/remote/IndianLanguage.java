package com.ahsan.fluentpath.data.remote;

import java.util.Arrays;
import java.util.List;

/**
 * Represents the 12 supported Indian languages for on-demand dictionary translation.
 */
public final class IndianLanguage {

    private final String code;
    private final String englishName;
    private final String nativeName;

    public IndianLanguage(String code, String englishName, String nativeName) {
        this.code = code;
        this.englishName = englishName;
        this.nativeName = nativeName;
    }

    public String getCode() {
        return code;
    }

    public String getEnglishName() {
        return englishName;
    }

    public String getNativeName() {
        return nativeName;
    }

    public static List<IndianLanguage> getAll() {
        return Arrays.asList(
                new IndianLanguage("hi", "Hindi", "हिन्दी"),
                new IndianLanguage("gu", "Gujarati", "ગુજરાતી"),
                new IndianLanguage("kn", "Kannada", "ಕನ್ನಡ"),
                new IndianLanguage("mr", "Marathi", "मराठी"),
                new IndianLanguage("bn", "Bengali", "বাংলা"),
                new IndianLanguage("ta", "Tamil", "தமிழ்"),
                new IndianLanguage("te", "Telugu", "తెలుగు"),
                new IndianLanguage("ml", "Malayalam", "മലയാളം"),
                new IndianLanguage("pa", "Punjabi", "ਪੰਜਾਬੀ"),
                new IndianLanguage("ur", "Urdu", "اردو"),
                new IndianLanguage("or", "Odia", "ଓଡ଼ିଆ"),
                new IndianLanguage("as", "Assamese", "অসমীয়া")
        );
    }

    public static IndianLanguage findByCode(String code) {
        for (IndianLanguage language : getAll()) {
            if (language.getCode().equalsIgnoreCase(code)) {
                return language;
            }
        }
        return getAll().get(0);
    }
}
