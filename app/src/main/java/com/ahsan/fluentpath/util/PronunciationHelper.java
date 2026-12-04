package com.ahsan.fluentpath.util;

import android.content.Context;
import android.speech.tts.TextToSpeech;

import java.util.Locale;

/**
 * Simple helper wrapping Android's built-in TextToSpeech engine for word pronunciation.
 */
public class PronunciationHelper {

    private TextToSpeech textToSpeech;
    private boolean isReady = false;

    public PronunciationHelper(Context context) {
        textToSpeech = new TextToSpeech(context.getApplicationContext(), status -> {
            if (status == TextToSpeech.SUCCESS && textToSpeech != null) {
                int result = textToSpeech.setLanguage(Locale.US);
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    result = textToSpeech.setLanguage(Locale.ENGLISH);
                }
                isReady = result != TextToSpeech.LANG_MISSING_DATA
                        && result != TextToSpeech.LANG_NOT_SUPPORTED;
            }
        });
    }

    public boolean speak(String text) {
        if (!isReady || textToSpeech == null || text == null || text.trim().isEmpty()) {
            return false;
        }
        textToSpeech.setSpeechRate(0.92f);
        textToSpeech.speak(text, TextToSpeech.QUEUE_FLUSH, null, "fluentpath_tts");
        return true;
    }

    public void shutdown() {
        if (textToSpeech != null) {
            textToSpeech.stop();
            textToSpeech.shutdown();
            textToSpeech = null;
            isReady = false;
        }
    }
}
