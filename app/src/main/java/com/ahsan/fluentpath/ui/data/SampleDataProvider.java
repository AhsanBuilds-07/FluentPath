package com.ahsan.fluentpath.ui.data;

import com.ahsan.fluentpath.ui.model.SampleWord;

import java.util.ArrayList;
import java.util.List;

/**
 * Provides static sample words solely for Phase 1 UI rendering.
 */
public final class SampleDataProvider {

    private SampleDataProvider() {
        // Prevent instantiation of utility class
    }

    public static List<SampleWord> getHomePreviewWords() {
        List<SampleWord> words = new ArrayList<>();
        words.add(new SampleWord(
                "Resilient",
                "/rɪˈzɪliənt/",
                "Adjective",
                "Able to recover quickly from difficult situations or setbacks.",
                "“She remained resilient even after missing the first project deadline.”",
                "adaptable, strong, flexible",
                "fragile, rigid, vulnerable",
                true,
                true,
                false
        ));
        words.add(new SampleWord(
                "Pragmatic",
                "/præɡˈmætɪk/",
                "Adjective",
                "Dealing with problems in a practical and realistic way rather than only in theory.",
                "“Let us take a pragmatic approach so we can finish on time.”",
                "practical, realistic, sensible",
                "idealistic, impractical",
                true,
                false,
                true
        ));
        words.add(new SampleWord(
                "Eloquent",
                "/ˈeləkwənt/",
                "Adjective",
                "Able to express ideas clearly, fluently, and persuasively in speech or writing.",
                "“He gave an eloquent presentation that answered every client question.”",
                "articulate, expressive, fluent",
                "hesitant, unclear, inarticulate",
                false,
                true,
                false
        ));
        words.add(new SampleWord(
                "Substantial",
                "/səbˈstænʃəl/",
                "Adjective",
                "Large in amount, value, or importance.",
                "“Daily reading leads to a substantial improvement in your vocabulary.”",
                "significant, considerable, sizable",
                "minor, slight, negligible",
                false,
                false,
                true
        ));
        return words;
    }

    public static List<SampleWord> getDictionarySampleWords() {
        List<SampleWord> words = new ArrayList<>(getHomePreviewWords());
        words.add(new SampleWord(
                "Meticulous",
                "/məˈtɪkjələs/",
                "Adjective",
                "Showing great attention to small details and being very careful.",
                "“She kept meticulous notes before every exam.”",
                "careful, thorough, precise",
                "careless, sloppy, hasty",
                false,
                true,
                true
        ));
        words.add(new SampleWord(
                "Candid",
                "/ˈkændɪd/",
                "Adjective",
                "Honest and direct in what you say, without hiding your true thoughts.",
                "“I appreciate your candid feedback on my resume.”",
                "honest, frank, straightforward",
                "guarded, evasive, secretive",
                true,
                false,
                false
        ));
        return words;
    }
}
