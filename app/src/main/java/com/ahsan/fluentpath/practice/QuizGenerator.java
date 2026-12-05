package com.ahsan.fluentpath.practice;

import com.ahsan.fluentpath.model.Word;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Pure Java generator for all FluentPath interactive quiz modes.
 */
public final class QuizGenerator {

    private static final int CHOICE_OPTION_COUNT = 4;

    private QuizGenerator() {
        // Utility class
    }

    public static List<QuizQuestion> generateSessionQuestions(
            List<Word> sourceWords,
            List<Word> distractorBank,
            PracticeMode mode,
            int maxQuestions,
            Random random
    ) {
        if (sourceWords == null || sourceWords.isEmpty()) {
            return Collections.emptyList();
        }

        List<Word> pool = new ArrayList<>(sourceWords);
        Collections.shuffle(pool, random);

        int limit = Math.min(maxQuestions, pool.size());
        List<Word> fullBank = buildCombinedBank(pool, distractorBank);

        List<QuizQuestion> questions = new ArrayList<>();
        PracticeMode[] mixCycle = new PracticeMode[]{
                PracticeMode.MCQ,
                PracticeMode.GUESS_MEANING,
                PracticeMode.FILL_BLANK,
                PracticeMode.SENTENCE_BUILD
        };

        for (int i = 0; i < limit; i++) {
            Word target = pool.get(i);
            PracticeMode effectiveMode = mode == PracticeMode.QUICK_MIX
                    ? mixCycle[i % mixCycle.length]
                    : mode;

            if (effectiveMode == PracticeMode.SENTENCE_BUILD) {
                QuizQuestion sentenceQuestion = createSentenceQuestion(target, random);
                if (sentenceQuestion != null) {
                    questions.add(sentenceQuestion);
                    continue;
                }
                effectiveMode = PracticeMode.FILL_BLANK;
            }

            if (effectiveMode == PracticeMode.MCQ) {
                questions.add(createMcqQuestion(target, fullBank, random));
            } else if (effectiveMode == PracticeMode.GUESS_MEANING) {
                questions.add(createGuessMeaningQuestion(target, fullBank, random));
            } else if (effectiveMode == PracticeMode.FILL_BLANK) {
                questions.add(createFillBlankQuestion(target, fullBank, random));
            }
        }

        return questions;
    }

    public static List<MatchRound> generateMatchRounds(
            List<Word> sourceWords,
            int pairsPerRound,
            Random random
    ) {
        if (sourceWords == null || sourceWords.size() < 2) {
            return Collections.emptyList();
        }

        List<Word> shuffled = new ArrayList<>(sourceWords);
        Collections.shuffle(shuffled, random);

        List<MatchRound> rounds = new ArrayList<>();
        int step = Math.max(2, pairsPerRound);

        for (int start = 0; start < shuffled.size(); start += step) {
            int end = Math.min(start + step, shuffled.size());
            List<Word> slice = new ArrayList<>(shuffled.subList(start, end));
            if (slice.size() < 2) {
                break;
            }

            List<Word> left = new ArrayList<>(slice);
            List<Word> right = new ArrayList<>(slice);
            Collections.shuffle(right, random);

            // Avoid identical ordering when possible so matching feels engaging
            if (right.equals(left) && right.size() >= 2) {
                Collections.rotate(right, 1);
            }

            rounds.add(new MatchRound(left, right));
            if (rounds.size() >= 3) {
                break;
            }
        }

        return rounds;
    }

    public static String maskWordInExample(Word word) {
        if (word == null) {
            return "______";
        }
        String example = word.getExample();
        String target = word.getWord();
        if (example == null || example.trim().isEmpty()) {
            return "Choose the word that means: " + word.getMeaning();
        }
        if (target == null || target.trim().isEmpty()) {
            return example;
        }

        Pattern pattern = Pattern.compile("\\b" + Pattern.quote(target.trim()) + "\\b", Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(example);
        if (matcher.find()) {
            return matcher.replaceFirst("______");
        }

        // Fallback if word appears in inflected form or wasn't exact
        return example + "\n\n(Meaning: " + word.getMeaning() + ")";
    }

    public static List<String> tokenizeSentence(String sentence) {
        if (sentence == null || sentence.trim().isEmpty()) {
            return Collections.emptyList();
        }
        String[] parts = sentence.trim().split("\\s+");
        List<String> tokens = new ArrayList<>();
        for (String part : parts) {
            if (!part.isEmpty()) {
                tokens.add(part);
            }
        }
        return tokens;
    }

    private static QuizQuestion createMcqQuestion(Word target, List<Word> bank, Random random) {
        List<String> options = new ArrayList<>();
        options.add(target.getMeaning());

        List<Word> distractors = pickDistractors(target, bank, CHOICE_OPTION_COUNT - 1, random);
        for (Word distractor : distractors) {
            options.add(distractor.getMeaning());
        }

        Collections.shuffle(options, random);
        int correctIndex = options.indexOf(target.getMeaning());

        return new QuizQuestion(
                PracticeMode.MCQ,
                target,
                target.getWord(),
                target.getPronunciation() + " • " + target.getPartOfSpeech(),
                options,
                correctIndex,
                null,
                null
        );
    }

    private static QuizQuestion createGuessMeaningQuestion(Word target, List<Word> bank, Random random) {
        List<String> options = new ArrayList<>();
        options.add(target.getWord());

        List<Word> distractors = pickDistractors(target, bank, CHOICE_OPTION_COUNT - 1, random);
        for (Word distractor : distractors) {
            options.add(distractor.getWord());
        }

        Collections.shuffle(options, random);
        int correctIndex = options.indexOf(target.getWord());

        return new QuizQuestion(
                PracticeMode.GUESS_MEANING,
                target,
                target.getMeaning(),
                target.getPartOfSpeech() + " • Synonyms: " + target.getSynonyms(),
                options,
                correctIndex,
                null,
                null
        );
    }

    private static QuizQuestion createFillBlankQuestion(Word target, List<Word> bank, Random random) {
        List<String> options = new ArrayList<>();
        options.add(target.getWord());

        List<Word> distractors = pickDistractors(target, bank, CHOICE_OPTION_COUNT - 1, random);
        for (Word distractor : distractors) {
            options.add(distractor.getWord());
        }

        Collections.shuffle(options, random);
        int correctIndex = options.indexOf(target.getWord());

        return new QuizQuestion(
                PracticeMode.FILL_BLANK,
                target,
                maskWordInExample(target),
                target.getPartOfSpeech() + " • " + target.getMeaning(),
                options,
                correctIndex,
                null,
                null
        );
    }

    private static QuizQuestion createSentenceQuestion(Word target, Random random) {
        List<String> expectedTokens = tokenizeSentence(target.getExample());
        if (expectedTokens.size() < 3) {
            return null;
        }

        List<String> shuffledTokens = new ArrayList<>(expectedTokens);
        Collections.shuffle(shuffledTokens, random);
        if (shuffledTokens.equals(expectedTokens)) {
            Collections.rotate(shuffledTokens, 1);
        }

        return new QuizQuestion(
                PracticeMode.SENTENCE_BUILD,
                target,
                target.getWord() + " — " + target.getMeaning(),
                target.getPronunciation() + " • " + target.getPartOfSpeech(),
                null,
                -1,
                expectedTokens,
                shuffledTokens
        );
    }

    private static List<Word> pickDistractors(
            Word target,
            List<Word> bank,
            int count,
            Random random
    ) {
        List<Word> candidates = new ArrayList<>();
        for (Word item : bank) {
            if (!item.getId().equals(target.getId())
                    && !item.getWord().equalsIgnoreCase(target.getWord())) {
                candidates.add(item);
            }
        }
        Collections.shuffle(candidates, random);

        List<Word> selected = new ArrayList<>();
        Set<String> seenWords = new LinkedHashSet<>();
        for (Word item : candidates) {
            if (selected.size() >= count) {
                break;
            }
            String key = item.getWord().toLowerCase(Locale.ROOT);
            if (!seenWords.contains(key)) {
                seenWords.add(key);
                selected.add(item);
            }
        }
        return selected;
    }

    private static List<Word> buildCombinedBank(List<Word> primary, List<Word> extra) {
        List<Word> combined = new ArrayList<>(primary);
        if (extra == null) {
            return combined;
        }
        Set<String> ids = new LinkedHashSet<>();
        for (Word word : combined) {
            ids.add(word.getId());
        }
        for (Word word : extra) {
            if (!ids.contains(word.getId())) {
                ids.add(word.getId());
                combined.add(word);
            }
        }
        return combined;
    }
}
