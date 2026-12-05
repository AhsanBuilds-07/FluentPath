package com.ahsan.fluentpath.ui.practice;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewStub;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.ahsan.fluentpath.R;
import com.ahsan.fluentpath.data.DailyVocabularyRepository;
import com.ahsan.fluentpath.game.GameProgressManager;
import com.ahsan.fluentpath.game.LevelUpDialogHelper;
import com.ahsan.fluentpath.model.Word;
import com.ahsan.fluentpath.practice.MatchRound;
import com.ahsan.fluentpath.practice.PracticeMode;
import com.ahsan.fluentpath.practice.PracticeProgressStore;
import com.ahsan.fluentpath.practice.PracticeSource;
import com.ahsan.fluentpath.practice.QuizGenerator;
import com.ahsan.fluentpath.practice.QuizQuestion;
import com.ahsan.fluentpath.util.PronunciationHelper;
import com.ahsan.fluentpath.util.UiAnimations;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Interactive practice session hosting MCQ, Guess the Meaning, Fill in the Blanks,
 * 3D-flip Flashcards, Word Matching, Sentence Building, Quick Mix, combo streaks, and XP rewards.
 */
public class PracticeSessionActivity extends AppCompatActivity {

    public static final String EXTRA_MODE = "extra_practice_mode";
    public static final String EXTRA_SOURCE = "extra_practice_source";

    private static final int MAX_SESSION_ITEMS = 10;

    private final Handler uiHandler = new Handler(Looper.getMainLooper());

    private DailyVocabularyRepository repository;
    private PracticeProgressStore progressStore;
    private GameProgressManager gameProgressManager;
    private PronunciationHelper pronunciationHelper;

    private PracticeMode mode = PracticeMode.QUICK_MIX;
    private PracticeSource source = PracticeSource.TODAY;

    private View rootSession;
    private TextView tvSessionModeTitle;
    private TextView tvSessionProgress;
    private TextView tvSessionScore;
    private TextView tvSessionCombo;
    private TextView tvSessionXpLive;
    private LinearProgressIndicator progressSession;

    private ViewStub stubChoiceQuiz;
    private ViewStub stubFlashcards;
    private ViewStub stubWordMatch;
    private ViewStub stubSentenceBuild;
    private ViewStub stubSessionSummary;

    // Choice quiz views
    private LinearLayout layoutChoiceQuiz;
    private TextView tvChoiceQuestionType;
    private TextView tvChoicePrompt;
    private TextView tvChoiceHint;
    private ImageButton btnChoiceSpeak;
    private final MaterialButton[] optionButtons = new MaterialButton[4];
    private MaterialCardView cardChoiceFeedback;
    private TextView tvChoiceFeedback;
    private MaterialButton btnChoiceNext;

    // Flashcard views
    private LinearLayout layoutFlashcards;
    private MaterialCardView cardFlashcard;
    private TextView tvFlashcardSideBadge;
    private ImageButton btnFlashcardSpeak;
    private LinearLayout layoutFlashcardFront;
    private LinearLayout layoutFlashcardBack;
    private TextView tvFlashcardWord;
    private TextView tvFlashcardPhonetic;
    private TextView tvFlashcardPos;
    private TextView tvFlashcardBackWord;
    private TextView tvFlashcardMeaning;
    private TextView tvFlashcardExample;
    private TextView tvFlashcardSynonyms;
    private TextView tvFlashcardPhrases;
    private MaterialButton btnFlashcardFlip;
    private MaterialButton btnFlashcardReview;
    private MaterialButton btnFlashcardGotIt;

    // Word match views
    private LinearLayout layoutWordMatch;
    private TextView tvMatchMistakes;
    private TextView tvMatchStatus;
    private final MaterialButton[] matchLeftButtons = new MaterialButton[4];
    private final MaterialButton[] matchRightButtons = new MaterialButton[4];

    // Sentence build views
    private LinearLayout layoutSentenceBuild;
    private TextView tvSentenceTargetPrompt;
    private TextView tvSentenceTargetHint;
    private TextView tvSentencePlaceholder;
    private ChipGroup chipGroupSentenceAnswer;
    private ChipGroup chipGroupSentenceBank;
    private MaterialButton btnSentenceClear;
    private MaterialButton btnSentenceHint;
    private MaterialButton btnSentenceCheck;
    private MaterialCardView cardSentenceFeedback;
    private TextView tvSentenceFeedback;
    private ImageButton btnSentenceSpeak;
    private MaterialButton btnSentenceNext;

    // Summary views
    private LinearLayout layoutSessionSummary;
    private TextView tvSummarySubtitle;
    private TextView tvSummaryScore;
    private TextView tvSummaryAccuracy;
    private TextView tvSummaryStreak;

    // Session state
    private List<Word> poolWords = new ArrayList<>();
    private List<Word> distractorBank = new ArrayList<>();
    private List<QuizQuestion> questions = new ArrayList<>();
    private List<Word> flashcardDeck = new ArrayList<>();
    private List<MatchRound> matchRounds = new ArrayList<>();

    private int currentIndex = 0;
    private int score = 0;
    private int currentCombo = 0;
    private int sessionEarnedXp = 0;
    private boolean questionAnswered = false;

    // Flashcard state
    private boolean isCardFlipped = false;
    private int flashcardsReviewed = 0;
    private boolean flashcardProgressRecorded = false;

    // Word match state
    private int selectedLeftIndex = -1;
    private int selectedRightIndex = -1;
    private boolean[] leftMatched;
    private boolean[] rightMatched;
    private boolean[] pairHadMistake;
    private int roundMatchedCount = 0;
    private int matchMistakes = 0;
    private int totalMatchPairs = 0;
    private boolean matchLocked = false;

    // Sentence build state
    private final List<Integer> placedBankIndices = new ArrayList<>();
    private final List<Chip> bankChips = new ArrayList<>();
    private boolean sentenceSubmitted = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_practice_session);

        rootSession = findViewById(R.id.rootSession);
        ViewCompat.setOnApplyWindowInsetsListener(rootSession, (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mode = PracticeMode.fromName(getIntent().getStringExtra(EXTRA_MODE));
        source = PracticeSource.fromName(getIntent().getStringExtra(EXTRA_SOURCE));

        repository = new DailyVocabularyRepository(this);
        progressStore = new PracticeProgressStore(this);
        gameProgressManager = new GameProgressManager(this);
        pronunciationHelper = new PronunciationHelper(this);

        tvSessionModeTitle = findViewById(R.id.tvSessionModeTitle);
        tvSessionProgress = findViewById(R.id.tvSessionProgress);
        tvSessionScore = findViewById(R.id.tvSessionScore);
        tvSessionCombo = findViewById(R.id.tvSessionCombo);
        tvSessionXpLive = findViewById(R.id.tvSessionXpLive);
        progressSession = findViewById(R.id.progressSession);

        stubChoiceQuiz = findViewById(R.id.stubChoiceQuiz);
        stubFlashcards = findViewById(R.id.stubFlashcards);
        stubWordMatch = findViewById(R.id.stubWordMatch);
        stubSentenceBuild = findViewById(R.id.stubSentenceBuild);
        stubSessionSummary = findViewById(R.id.stubSessionSummary);

        ImageButton btnCloseSession = findViewById(R.id.btnCloseSession);
        btnCloseSession.setOnClickListener(v -> {
            recordFlashcardProgressIfNeeded();
            finish();
        });

        tvSessionModeTitle.setText(getModeDisplayTitle(mode));
        loadWordPoolAndStart();
    }

    @Override
    protected void onDestroy() {
        uiHandler.removeCallbacksAndMessages(null);
        if (pronunciationHelper != null) {
            pronunciationHelper.shutdown();
        }
        super.onDestroy();
    }

    private void loadWordPoolAndStart() {
        repository.loadPracticePool(source, data -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            poolWords = data.getWords();
            distractorBank = data.getDistractorBank();
            if (poolWords.isEmpty()) {
                Snackbar.make(rootSession, R.string.practice_fallback_empty, Snackbar.LENGTH_SHORT).show();
                uiHandler.postDelayed(this::finish, 600);
                return;
            }
            if (data.isUsedFallbackToToday()) {
                Snackbar.make(rootSession, R.string.practice_fallback_revision, Snackbar.LENGTH_LONG).show();
            }
            startSession();
        });
    }

    private void startSession() {
        uiHandler.removeCallbacksAndMessages(null);
        currentIndex = 0;
        score = 0;
        currentCombo = 0;
        sessionEarnedXp = 0;
        questionAnswered = false;
        flashcardsReviewed = 0;
        flashcardProgressRecorded = false;
        matchMistakes = 0;
        totalMatchPairs = 0;
        matchLocked = false;
        updateComboAndXpUi();
        hideAllPanels();

        Random random = new Random();
        if (mode == PracticeMode.FLASHCARDS) {
            flashcardDeck = new ArrayList<>(poolWords);
            Collections.shuffle(flashcardDeck, random);
            if (flashcardDeck.size() > MAX_SESSION_ITEMS) {
                flashcardDeck = new ArrayList<>(flashcardDeck.subList(0, MAX_SESSION_ITEMS));
            }
            showCurrentFlashcard();
        } else if (mode == PracticeMode.WORD_MATCH) {
            matchRounds = QuizGenerator.generateMatchRounds(poolWords, 4, random);
            for (MatchRound round : matchRounds) {
                totalMatchPairs += round.getLeftWords().size();
            }
            if (matchRounds.isEmpty()) {
                // Fallback to MCQ if only 1 word is available
                mode = PracticeMode.MCQ;
                tvSessionModeTitle.setText(getModeDisplayTitle(mode));
                questions = QuizGenerator.generateSessionQuestions(
                        poolWords, distractorBank, mode, MAX_SESSION_ITEMS, random
                );
                showCurrentQuizQuestion();
            } else {
                showCurrentMatchRound();
            }
        } else {
            questions = QuizGenerator.generateSessionQuestions(
                    poolWords, distractorBank, mode, MAX_SESSION_ITEMS, random
            );
            showCurrentQuizQuestion();
        }
    }

    private void hideAllPanels() {
        if (layoutChoiceQuiz != null) {
            layoutChoiceQuiz.setVisibility(View.GONE);
        }
        if (layoutFlashcards != null) {
            layoutFlashcards.setVisibility(View.GONE);
        }
        if (layoutWordMatch != null) {
            layoutWordMatch.setVisibility(View.GONE);
        }
        if (layoutSentenceBuild != null) {
            layoutSentenceBuild.setVisibility(View.GONE);
        }
        if (layoutSessionSummary != null) {
            layoutSessionSummary.setVisibility(View.GONE);
        }
    }

    private void updateHeaderProgress(int stepOneBased, int totalSteps, boolean isRoundMode) {
        if (totalSteps <= 0) {
            return;
        }
        if (isRoundMode) {
            tvSessionProgress.setText(getString(R.string.practice_round_progress, stepOneBased, totalSteps));
        } else {
            tvSessionProgress.setText(getString(R.string.practice_session_progress, stepOneBased, totalSteps));
        }
        tvSessionScore.setText(getString(R.string.practice_session_score, score));
        int percent = Math.round((stepOneBased * 100f) / totalSteps);
        progressSession.setProgressCompat(percent, true);
    }

    // region Choice Quiz & Sentence Build Session

    private void showCurrentQuizQuestion() {
        if (currentIndex >= questions.size()) {
            finishQuizSession(score, questions.size(), false);
            return;
        }

        hideAllPanels();
        QuizQuestion question = questions.get(currentIndex);
        updateHeaderProgress(currentIndex + 1, questions.size(), false);
        questionAnswered = false;

        if (question.getQuestionType() == PracticeMode.SENTENCE_BUILD) {
            showSentenceBuildQuestion(question);
        } else {
            showChoiceQuestion(question);
        }
    }

    private void ensureChoiceQuizInflated() {
        if (layoutChoiceQuiz != null) {
            return;
        }
        View inflated = stubChoiceQuiz.inflate();
        layoutChoiceQuiz = (LinearLayout) inflated;
        tvChoiceQuestionType = inflated.findViewById(R.id.tvChoiceQuestionType);
        tvChoicePrompt = inflated.findViewById(R.id.tvChoicePrompt);
        tvChoiceHint = inflated.findViewById(R.id.tvChoiceHint);
        btnChoiceSpeak = inflated.findViewById(R.id.btnChoiceSpeak);
        optionButtons[0] = inflated.findViewById(R.id.btnOption0);
        optionButtons[1] = inflated.findViewById(R.id.btnOption1);
        optionButtons[2] = inflated.findViewById(R.id.btnOption2);
        optionButtons[3] = inflated.findViewById(R.id.btnOption3);
        cardChoiceFeedback = inflated.findViewById(R.id.cardChoiceFeedback);
        tvChoiceFeedback = inflated.findViewById(R.id.tvChoiceFeedback);
        btnChoiceNext = inflated.findViewById(R.id.btnChoiceNext);
    }

    private void showChoiceQuestion(QuizQuestion question) {
        ensureChoiceQuizInflated();
        layoutChoiceQuiz.setVisibility(View.VISIBLE);

        if (question.getQuestionType() == PracticeMode.GUESS_MEANING) {
            tvChoiceQuestionType.setText(R.string.practice_type_guess);
            btnChoiceSpeak.setVisibility(View.GONE);
        } else if (question.getQuestionType() == PracticeMode.FILL_BLANK) {
            tvChoiceQuestionType.setText(R.string.practice_type_fill);
            btnChoiceSpeak.setVisibility(View.GONE);
        } else {
            tvChoiceQuestionType.setText(R.string.practice_type_mcq);
            btnChoiceSpeak.setVisibility(View.VISIBLE);
        }

        tvChoicePrompt.setText(question.getPromptText());
        tvChoiceHint.setText(question.getSupportingHint());
        btnChoiceSpeak.setOnClickListener(v -> speakWord(question.getTargetWord().getWord()));

        cardChoiceFeedback.setVisibility(View.GONE);
        btnChoiceNext.setVisibility(View.GONE);

        List<String> options = question.getOptions();
        for (int i = 0; i < optionButtons.length; i++) {
            MaterialButton button = optionButtons[i];
            if (i < options.size()) {
                button.setVisibility(View.VISIBLE);
                button.setText(options.get(i));
                button.setEnabled(true);
                resetChoiceButtonStyle(button);
                final int selectedIndex = i;
                button.setOnClickListener(v -> handleChoiceSelected(question, selectedIndex));
            } else {
                button.setVisibility(View.GONE);
            }
        }
    }

    private void handleChoiceSelected(QuizQuestion question, int selectedIndex) {
        if (questionAnswered) {
            return;
        }
        questionAnswered = true;

        int correctIndex = question.getCorrectOptionIndex();
        boolean isCorrect = selectedIndex == correctIndex;
        int awardedHere = 0;
        if (isCorrect) {
            score++;
            currentCombo++;
            awardedHere = GameProgressManager.XP_CORRECT_ANSWER + (currentCombo >= 2 ? 5 : 0);
            sessionEarnedXp += awardedHere;
            tvSessionScore.setText(getString(R.string.practice_session_score, score));
        } else {
            currentCombo = 0;
        }
        updateComboAndXpUi();

        for (int i = 0; i < optionButtons.length; i++) {
            MaterialButton button = optionButtons[i];
            button.setEnabled(false);
            if (i == correctIndex) {
                styleButtonCorrect(button);
                if (isCorrect) {
                    UiAnimations.pulsePop(button);
                }
            } else if (i == selectedIndex) {
                styleButtonWrong(button);
                UiAnimations.shakeError(button);
            }
        }

        cardChoiceFeedback.setVisibility(View.VISIBLE);
        if (isCorrect) {
            cardChoiceFeedback.setCardBackgroundColor(
                    ContextCompat.getColor(this, R.color.fluent_teal_soft)
            );
            tvChoiceFeedback.setTextColor(ContextCompat.getColor(this, R.color.fluent_navy));
            if (currentCombo >= 2) {
                tvChoiceFeedback.setText(getString(R.string.practice_feedback_combo, currentCombo, awardedHere));
            } else {
                tvChoiceFeedback.setText(R.string.practice_feedback_correct);
            }
            UiAnimations.pulsePop(cardChoiceFeedback);
        } else {
            cardChoiceFeedback.setCardBackgroundColor(
                    ContextCompat.getColor(this, R.color.fluent_error_soft)
            );
            tvChoiceFeedback.setTextColor(ContextCompat.getColor(this, R.color.fluent_error_text));
            String correctAnswer = question.getOptions().get(correctIndex);
            tvChoiceFeedback.setText(getString(R.string.practice_feedback_wrong, correctAnswer));
            UiAnimations.shakeError(cardChoiceFeedback);
        }

        btnChoiceNext.setVisibility(View.VISIBLE);
        boolean isLast = currentIndex >= questions.size() - 1;
        btnChoiceNext.setText(isLast ? R.string.practice_finish_session : R.string.practice_next_question);
        btnChoiceNext.setOnClickListener(v -> {
            currentIndex++;
            showCurrentQuizQuestion();
        });
    }

    // endregion

    // region Flashcards Mode

    private void ensureFlashcardsInflated() {
        if (layoutFlashcards != null) {
            return;
        }
        View inflated = stubFlashcards.inflate();
        layoutFlashcards = (LinearLayout) inflated;
        cardFlashcard = inflated.findViewById(R.id.cardFlashcard);
        tvFlashcardSideBadge = inflated.findViewById(R.id.tvFlashcardSideBadge);
        btnFlashcardSpeak = inflated.findViewById(R.id.btnFlashcardSpeak);
        layoutFlashcardFront = inflated.findViewById(R.id.layoutFlashcardFront);
        layoutFlashcardBack = inflated.findViewById(R.id.layoutFlashcardBack);
        tvFlashcardWord = inflated.findViewById(R.id.tvFlashcardWord);
        tvFlashcardPhonetic = inflated.findViewById(R.id.tvFlashcardPhonetic);
        tvFlashcardPos = inflated.findViewById(R.id.tvFlashcardPos);
        tvFlashcardBackWord = inflated.findViewById(R.id.tvFlashcardBackWord);
        tvFlashcardMeaning = inflated.findViewById(R.id.tvFlashcardMeaning);
        tvFlashcardExample = inflated.findViewById(R.id.tvFlashcardExample);
        tvFlashcardSynonyms = inflated.findViewById(R.id.tvFlashcardSynonyms);
        tvFlashcardPhrases = inflated.findViewById(R.id.tvFlashcardPhrases);
        btnFlashcardFlip = inflated.findViewById(R.id.btnFlashcardFlip);
        btnFlashcardReview = inflated.findViewById(R.id.btnFlashcardReview);
        btnFlashcardGotIt = inflated.findViewById(R.id.btnFlashcardGotIt);
    }

    private void showCurrentFlashcard() {
        if (currentIndex >= flashcardDeck.size()) {
            recordFlashcardProgressIfNeeded();
            finishQuizSession(score, flashcardDeck.size(), true);
            return;
        }

        ensureFlashcardsInflated();
        hideAllPanels();
        layoutFlashcards.setVisibility(View.VISIBLE);

        Word word = flashcardDeck.get(currentIndex);
        isCardFlipped = false;
        updateHeaderProgress(currentIndex + 1, flashcardDeck.size(), false);
        applyFlashcardSide();

        tvFlashcardWord.setText(word.getWord());
        tvFlashcardPhonetic.setText(word.getPronunciation());
        tvFlashcardPos.setText(word.getPartOfSpeech());

        tvFlashcardBackWord.setText(word.getWord());
        tvFlashcardMeaning.setText(word.getMeaning());
        tvFlashcardExample.setText(getString(R.string.word_example_quoted, word.getExample()));
        tvFlashcardSynonyms.setText(getString(R.string.flashcard_synonyms_line, word.getSynonyms()));
        tvFlashcardPhrases.setText(getString(R.string.flashcard_phrases_line, word.getCommonPhrases()));

        btnFlashcardSpeak.setOnClickListener(v -> speakWord(word.getWord()));
        View.OnClickListener flipListener = v -> {
            isCardFlipped = !isCardFlipped;
            UiAnimations.flipCard(cardFlashcard, this::applyFlashcardSide);
        };
        cardFlashcard.setOnClickListener(flipListener);
        btnFlashcardFlip.setOnClickListener(flipListener);

        btnFlashcardReview.setOnClickListener(v -> {
            flashcardsReviewed++;
            currentCombo = 0;
            updateComboAndXpUi();
            repository.setWordDifficult(word.getId(), true, null);
            currentIndex++;
            showCurrentFlashcard();
        });

        btnFlashcardGotIt.setOnClickListener(v -> {
            flashcardsReviewed++;
            score++;
            currentCombo++;
            sessionEarnedXp += GameProgressManager.XP_FLASHCARD_REVIEW;
            updateComboAndXpUi();
            repository.setWordLearned(word.getId(), true, null);
            currentIndex++;
            showCurrentFlashcard();
        });
    }

    private void applyFlashcardSide() {
        if (isCardFlipped) {
            tvFlashcardSideBadge.setText(R.string.flashcard_back_badge);
            layoutFlashcardFront.setVisibility(View.GONE);
            layoutFlashcardBack.setVisibility(View.VISIBLE);
        } else {
            tvFlashcardSideBadge.setText(R.string.flashcard_front_badge);
            layoutFlashcardFront.setVisibility(View.VISIBLE);
            layoutFlashcardBack.setVisibility(View.GONE);
        }
    }

    private void recordFlashcardProgressIfNeeded() {
        if (mode == PracticeMode.FLASHCARDS && !flashcardProgressRecorded && flashcardsReviewed > 0) {
            flashcardProgressRecorded = true;
            progressStore.recordFlashcardReview(flashcardsReviewed);
            repository.recordPracticeActivity(null);
        }
    }

    // endregion

    // region Word Matching Mode

    private void ensureWordMatchInflated() {
        if (layoutWordMatch != null) {
            return;
        }
        View inflated = stubWordMatch.inflate();
        layoutWordMatch = (LinearLayout) inflated;
        tvMatchMistakes = inflated.findViewById(R.id.tvMatchMistakes);
        tvMatchStatus = inflated.findViewById(R.id.tvMatchStatus);
        matchLeftButtons[0] = inflated.findViewById(R.id.btnMatchLeft0);
        matchLeftButtons[1] = inflated.findViewById(R.id.btnMatchLeft1);
        matchLeftButtons[2] = inflated.findViewById(R.id.btnMatchLeft2);
        matchLeftButtons[3] = inflated.findViewById(R.id.btnMatchLeft3);
        matchRightButtons[0] = inflated.findViewById(R.id.btnMatchRight0);
        matchRightButtons[1] = inflated.findViewById(R.id.btnMatchRight1);
        matchRightButtons[2] = inflated.findViewById(R.id.btnMatchRight2);
        matchRightButtons[3] = inflated.findViewById(R.id.btnMatchRight3);
    }

    private void showCurrentMatchRound() {
        if (currentIndex >= matchRounds.size()) {
            finishQuizSession(score, totalMatchPairs, false);
            return;
        }

        ensureWordMatchInflated();
        hideAllPanels();
        layoutWordMatch.setVisibility(View.VISIBLE);
        tvMatchStatus.setVisibility(View.GONE);
        tvMatchMistakes.setText(getString(R.string.match_mistakes, matchMistakes));
        updateHeaderProgress(currentIndex + 1, matchRounds.size(), true);

        MatchRound round = matchRounds.get(currentIndex);
        List<Word> leftWords = round.getLeftWords();
        List<Word> rightMeanings = round.getRightMeanings();
        int count = leftWords.size();

        selectedLeftIndex = -1;
        selectedRightIndex = -1;
        roundMatchedCount = 0;
        matchLocked = false;
        leftMatched = new boolean[count];
        rightMatched = new boolean[count];
        pairHadMistake = new boolean[count];

        for (int i = 0; i < 4; i++) {
            MaterialButton leftBtn = matchLeftButtons[i];
            MaterialButton rightBtn = matchRightButtons[i];
            if (i < count) {
                leftBtn.setVisibility(View.VISIBLE);
                leftBtn.setEnabled(true);
                leftBtn.setText(leftWords.get(i).getWord());
                resetChoiceButtonStyle(leftBtn);

                rightBtn.setVisibility(View.VISIBLE);
                rightBtn.setEnabled(true);
                rightBtn.setText(rightMeanings.get(i).getMeaning());
                resetChoiceButtonStyle(rightBtn);

                final int idx = i;
                leftBtn.setOnClickListener(v -> onMatchLeftClicked(idx, round));
                rightBtn.setOnClickListener(v -> onMatchRightClicked(idx, round));
            } else {
                leftBtn.setVisibility(View.GONE);
                rightBtn.setVisibility(View.GONE);
            }
        }
    }

    private void onMatchLeftClicked(int idx, MatchRound round) {
        if (matchLocked || leftMatched[idx]) {
            return;
        }
        if (selectedLeftIndex != -1 && !leftMatched[selectedLeftIndex]) {
            resetChoiceButtonStyle(matchLeftButtons[selectedLeftIndex]);
        }
        selectedLeftIndex = idx;
        styleButtonSelected(matchLeftButtons[idx]);
        evaluateMatchIfBothSelected(round);
    }

    private void onMatchRightClicked(int idx, MatchRound round) {
        if (matchLocked || rightMatched[idx]) {
            return;
        }
        if (selectedRightIndex != -1 && !rightMatched[selectedRightIndex]) {
            resetChoiceButtonStyle(matchRightButtons[selectedRightIndex]);
        }
        selectedRightIndex = idx;
        styleButtonSelected(matchRightButtons[idx]);
        evaluateMatchIfBothSelected(round);
    }

    private void evaluateMatchIfBothSelected(MatchRound round) {
        if (selectedLeftIndex == -1 || selectedRightIndex == -1) {
            return;
        }

        final int leftIdx = selectedLeftIndex;
        final int rightIdx = selectedRightIndex;
        Word leftWord = round.getLeftWords().get(leftIdx);
        Word rightWord = round.getRightMeanings().get(rightIdx);

        if (leftWord.getId().equals(rightWord.getId())) {
            leftMatched[leftIdx] = true;
            rightMatched[rightIdx] = true;
            roundMatchedCount++;

            currentCombo++;
            sessionEarnedXp += GameProgressManager.XP_CORRECT_ANSWER;
            if (!pairHadMistake[leftIdx]) {
                score++;
                tvSessionScore.setText(getString(R.string.practice_session_score, score));
            }
            updateComboAndXpUi();

            MaterialButton leftBtn = matchLeftButtons[leftIdx];
            MaterialButton rightBtn = matchRightButtons[rightIdx];
            leftBtn.setEnabled(false);
            rightBtn.setEnabled(false);
            styleButtonCorrect(leftBtn);
            styleButtonCorrect(rightBtn);
            UiAnimations.pulsePop(leftBtn);
            UiAnimations.pulsePop(rightBtn);

            selectedLeftIndex = -1;
            selectedRightIndex = -1;

            if (roundMatchedCount >= round.getLeftWords().size()) {
                tvMatchStatus.setVisibility(View.VISIBLE);
                matchLocked = true;
                uiHandler.postDelayed(() -> {
                    currentIndex++;
                    showCurrentMatchRound();
                }, 700);
            }
        } else {
            pairHadMistake[leftIdx] = true;
            matchMistakes++;
            currentCombo = 0;
            updateComboAndXpUi();
            tvMatchMistakes.setText(getString(R.string.match_mistakes, matchMistakes));

            MaterialButton leftBtn = matchLeftButtons[leftIdx];
            MaterialButton rightBtn = matchRightButtons[rightIdx];
            styleButtonWrong(leftBtn);
            styleButtonWrong(rightBtn);
            UiAnimations.shakeError(leftBtn);
            UiAnimations.shakeError(rightBtn);
            matchLocked = true;
            selectedLeftIndex = -1;
            selectedRightIndex = -1;

            uiHandler.postDelayed(() -> {
                if (!leftMatched[leftIdx]) {
                    resetChoiceButtonStyle(leftBtn);
                }
                if (!rightMatched[rightIdx]) {
                    resetChoiceButtonStyle(rightBtn);
                }
                matchLocked = false;
            }, 450);
        }
    }

    // endregion

    // region Sentence Building Mode

    private void ensureSentenceBuildInflated() {
        if (layoutSentenceBuild != null) {
            return;
        }
        View inflated = stubSentenceBuild.inflate();
        layoutSentenceBuild = (LinearLayout) inflated;
        tvSentenceTargetPrompt = inflated.findViewById(R.id.tvSentenceTargetPrompt);
        tvSentenceTargetHint = inflated.findViewById(R.id.tvSentenceTargetHint);
        tvSentencePlaceholder = inflated.findViewById(R.id.tvSentencePlaceholder);
        chipGroupSentenceAnswer = inflated.findViewById(R.id.chipGroupSentenceAnswer);
        chipGroupSentenceBank = inflated.findViewById(R.id.chipGroupSentenceBank);
        btnSentenceClear = inflated.findViewById(R.id.btnSentenceClear);
        btnSentenceHint = inflated.findViewById(R.id.btnSentenceHint);
        btnSentenceCheck = inflated.findViewById(R.id.btnSentenceCheck);
        cardSentenceFeedback = inflated.findViewById(R.id.cardSentenceFeedback);
        tvSentenceFeedback = inflated.findViewById(R.id.tvSentenceFeedback);
        btnSentenceSpeak = inflated.findViewById(R.id.btnSentenceSpeak);
        btnSentenceNext = inflated.findViewById(R.id.btnSentenceNext);
    }

    private void showSentenceBuildQuestion(QuizQuestion question) {
        ensureSentenceBuildInflated();
        layoutSentenceBuild.setVisibility(View.VISIBLE);

        tvSentenceTargetPrompt.setText(question.getPromptText());
        tvSentenceTargetHint.setText(question.getSupportingHint());

        placedBankIndices.clear();
        bankChips.clear();
        chipGroupSentenceAnswer.removeAllViews();
        chipGroupSentenceBank.removeAllViews();
        sentenceSubmitted = false;

        cardSentenceFeedback.setVisibility(View.GONE);
        btnSentenceNext.setVisibility(View.GONE);
        btnSentenceCheck.setVisibility(View.VISIBLE);
        btnSentenceClear.setEnabled(true);
        btnSentenceHint.setEnabled(true);

        List<String> shuffledTokens = question.getShuffledTokens();
        for (int i = 0; i < shuffledTokens.size(); i++) {
            final int bankIndex = i;
            Chip bankChip = createTokenChip(shuffledTokens.get(i), false);
            bankChip.setOnClickListener(v -> {
                if (!sentenceSubmitted) {
                    placeBankToken(bankIndex, question);
                }
            });
            bankChips.add(bankChip);
            chipGroupSentenceBank.addView(bankChip);
        }

        updateSentenceAnswerUi();

        btnSentenceClear.setOnClickListener(v -> {
            if (!sentenceSubmitted) {
                clearPlacedTokens();
            }
        });

        btnSentenceHint.setOnClickListener(v -> {
            if (!sentenceSubmitted) {
                applySentenceHint(question);
            }
        });

        btnSentenceCheck.setOnClickListener(v -> checkBuiltSentence(question));
        btnSentenceSpeak.setOnClickListener(v -> speakWord(question.getTargetWord().getExample()));
    }

    private void placeBankToken(int bankIndex, QuizQuestion question) {
        if (bankIndex < 0 || bankIndex >= bankChips.size() || placedBankIndices.contains(bankIndex)) {
            return;
        }
        placedBankIndices.add(bankIndex);
        bankChips.get(bankIndex).setVisibility(View.GONE);

        String wordText = question.getShuffledTokens().get(bankIndex);
        Chip answerChip = createTokenChip(wordText, true);
        answerChip.setTag(bankIndex);
        answerChip.setOnClickListener(v -> {
            if (!sentenceSubmitted) {
                removePlacedBankToken(bankIndex, answerChip);
            }
        });
        chipGroupSentenceAnswer.addView(answerChip);
        updateSentenceAnswerUi();
    }

    private void removePlacedBankToken(int bankIndex, Chip answerChip) {
        placedBankIndices.remove(Integer.valueOf(bankIndex));
        chipGroupSentenceAnswer.removeView(answerChip);
        if (bankIndex >= 0 && bankIndex < bankChips.size()) {
            bankChips.get(bankIndex).setVisibility(View.VISIBLE);
        }
        updateSentenceAnswerUi();
    }

    private void clearPlacedTokens() {
        placedBankIndices.clear();
        chipGroupSentenceAnswer.removeAllViews();
        for (Chip chip : bankChips) {
            chip.setVisibility(View.VISIBLE);
        }
        updateSentenceAnswerUi();
    }

    private void applySentenceHint(QuizQuestion question) {
        List<String> expected = question.getExpectedTokens();
        List<String> shuffled = question.getShuffledTokens();

        // Trim any mismatched suffix so Hint always builds toward the right prefix
        int validPrefix = 0;
        while (validPrefix < placedBankIndices.size() && validPrefix < expected.size()) {
            String placedWord = shuffled.get(placedBankIndices.get(validPrefix));
            if (!placedWord.equals(expected.get(validPrefix))) {
                break;
            }
            validPrefix++;
        }

        while (placedBankIndices.size() > validPrefix) {
            int lastIdx = placedBankIndices.remove(placedBankIndices.size() - 1);
            int childCount = chipGroupSentenceAnswer.getChildCount();
            if (childCount > 0) {
                chipGroupSentenceAnswer.removeViewAt(childCount - 1);
            }
            if (lastIdx >= 0 && lastIdx < bankChips.size()) {
                bankChips.get(lastIdx).setVisibility(View.VISIBLE);
            }
        }

        if (validPrefix >= expected.size()) {
            updateSentenceAnswerUi();
            return;
        }

        String nextToken = expected.get(validPrefix);
        for (int i = 0; i < shuffled.size(); i++) {
            if (!placedBankIndices.contains(i) && shuffled.get(i).equals(nextToken)) {
                placeBankToken(i, question);
                break;
            }
        }
    }

    private void checkBuiltSentence(QuizQuestion question) {
        if (sentenceSubmitted || placedBankIndices.isEmpty()) {
            return;
        }
        sentenceSubmitted = true;

        List<String> builtTokens = new ArrayList<>();
        for (int bankIdx : placedBankIndices) {
            builtTokens.add(question.getShuffledTokens().get(bankIdx));
        }

        boolean isCorrect = builtTokens.equals(question.getExpectedTokens());
        if (isCorrect) {
            score++;
            currentCombo++;
            sessionEarnedXp += GameProgressManager.XP_LEARN_WORD;
            tvSessionScore.setText(getString(R.string.practice_session_score, score));
        } else {
            currentCombo = 0;
        }
        updateComboAndXpUi();

        btnSentenceCheck.setVisibility(View.GONE);
        btnSentenceClear.setEnabled(false);
        btnSentenceHint.setEnabled(false);
        for (Chip chip : bankChips) {
            chip.setEnabled(false);
        }

        cardSentenceFeedback.setVisibility(View.VISIBLE);
        if (isCorrect) {
            cardSentenceFeedback.setCardBackgroundColor(
                    ContextCompat.getColor(this, R.color.fluent_teal_soft)
            );
            tvSentenceFeedback.setTextColor(ContextCompat.getColor(this, R.color.fluent_navy));
            tvSentenceFeedback.setText(R.string.sentence_feedback_correct);
            UiAnimations.pulsePop(cardSentenceFeedback);
        } else {
            cardSentenceFeedback.setCardBackgroundColor(
                    ContextCompat.getColor(this, R.color.fluent_error_soft)
            );
            tvSentenceFeedback.setTextColor(ContextCompat.getColor(this, R.color.fluent_error_text));
            String fullSentence = TextUtils.join(" ", question.getExpectedTokens());
            tvSentenceFeedback.setText(getString(R.string.sentence_feedback_wrong, fullSentence));
            UiAnimations.shakeError(cardSentenceFeedback);
        }

        btnSentenceNext.setVisibility(View.VISIBLE);
        boolean isLast = currentIndex >= questions.size() - 1;
        btnSentenceNext.setText(isLast ? R.string.practice_finish_session : R.string.practice_next_question);
        btnSentenceNext.setOnClickListener(v -> {
            currentIndex++;
            showCurrentQuizQuestion();
        });
    }

    private void updateSentenceAnswerUi() {
        boolean empty = placedBankIndices.isEmpty();
        tvSentencePlaceholder.setVisibility(empty ? View.VISIBLE : View.GONE);
        btnSentenceCheck.setEnabled(!empty && !sentenceSubmitted);
    }

    private Chip createTokenChip(String label, boolean isAnswerChip) {
        Chip chip = new Chip(this);
        chip.setText(label);
        chip.setCheckable(false);
        chip.setEnsureMinTouchTargetSize(false);
        if (isAnswerChip) {
            chip.setChipBackgroundColorResource(R.color.fluent_teal_soft);
            chip.setTextColor(ContextCompat.getColor(this, R.color.fluent_navy));
            chip.setChipStrokeColorResource(R.color.fluent_teal);
            chip.setChipStrokeWidth(2f);
        } else {
            chip.setChipBackgroundColorResource(R.color.fluent_card);
            chip.setTextColor(ContextCompat.getColor(this, R.color.fluent_navy));
            chip.setChipStrokeColorResource(R.color.fluent_outline);
            chip.setChipStrokeWidth(2f);
        }
        return chip;
    }

    // endregion

    // region Session Summary & Helpers

    private void ensureSessionSummaryInflated() {
        if (layoutSessionSummary != null) {
            return;
        }
        View inflated = stubSessionSummary.inflate();
        layoutSessionSummary = (LinearLayout) inflated;
        tvSummarySubtitle = inflated.findViewById(R.id.tvSummarySubtitle);
        tvSummaryScore = inflated.findViewById(R.id.tvSummaryScore);
        tvSummaryAccuracy = inflated.findViewById(R.id.tvSummaryAccuracy);
        tvSummaryStreak = inflated.findViewById(R.id.tvSummaryStreak);
        MaterialButton btnSummaryPracticeAgain = inflated.findViewById(R.id.btnSummaryPracticeAgain);
        MaterialButton btnSummaryBack = inflated.findViewById(R.id.btnSummaryBack);

        btnSummaryPracticeAgain.setOnClickListener(v -> startSession());
        btnSummaryBack.setOnClickListener(v -> finish());
    }

    private void finishQuizSession(int finalScore, int totalItems, boolean isFlashcardMode) {
        ensureSessionSummaryInflated();
        hideAllPanels();
        layoutSessionSummary.setVisibility(View.VISIBLE);

        if (finalScore > 0 || flashcardsReviewed > 0) {
            sessionEarnedXp += GameProgressManager.XP_SESSION_BONUS;
        }
        updateComboAndXpUi();

        progressSession.setProgressCompat(100, true);
        tvSessionProgress.setText(getString(R.string.practice_session_progress, totalItems, totalItems));
        tvSessionScore.setText(getString(R.string.practice_session_score, finalScore));

        int accuracy = totalItems <= 0 ? 0 : Math.round((finalScore * 100f) / totalItems);
        tvSummaryScore.setText(getString(R.string.practice_session_progress, finalScore, totalItems));
        tvSummaryAccuracy.setText(getString(R.string.practice_stat_percent, accuracy));

        if (isFlashcardMode) {
            tvSummarySubtitle.setText(getString(
                    R.string.summary_subtitle_flashcards, flashcardsReviewed, sessionEarnedXp
            ));
        } else {
            tvSummarySubtitle.setText(getString(R.string.summary_subtitle_quiz, sessionEarnedXp));
            progressStore.recordQuizResult(finalScore, totalItems);
        }

        GameProgressManager.XpAwardResult xpResult =
                gameProgressManager.recordPracticeSessionCompleted(sessionEarnedXp);
        UiAnimations.animateCardEntrance(layoutSessionSummary, 0);
        LevelUpDialogHelper.showIfLeveledUp(this, xpResult);

        repository.recordPracticeActivity(streakDays -> {
            if (!isFinishing() && !isDestroyed() && tvSummaryStreak != null) {
                tvSummaryStreak.setText(getString(R.string.home_streak_days, streakDays));
            }
        });
    }

    private void updateComboAndXpUi() {
        if (tvSessionXpLive != null) {
            tvSessionXpLive.setText(getString(R.string.quest_reward_xp, sessionEarnedXp));
        }
        if (tvSessionCombo != null) {
            if (currentCombo >= 2) {
                tvSessionCombo.setVisibility(View.VISIBLE);
                tvSessionCombo.setText(getString(R.string.practice_session_combo, currentCombo));
                UiAnimations.pulsePop(tvSessionCombo);
            } else {
                tvSessionCombo.setVisibility(View.INVISIBLE);
            }
        }
    }

    private void speakWord(String text) {
        if (!pronunciationHelper.speak(text)) {
            Snackbar.make(rootSession, R.string.tts_unavailable_msg, Snackbar.LENGTH_SHORT).show();
        }
    }

    private void resetChoiceButtonStyle(MaterialButton button) {
        button.setBackgroundTintList(ColorStateList.valueOf(
                ContextCompat.getColor(this, R.color.fluent_card)
        ));
        button.setStrokeColor(ColorStateList.valueOf(
                ContextCompat.getColor(this, R.color.fluent_outline)
        ));
        button.setTextColor(ContextCompat.getColor(this, R.color.fluent_navy));
    }

    private void styleButtonSelected(MaterialButton button) {
        button.setBackgroundTintList(ColorStateList.valueOf(
                ContextCompat.getColor(this, R.color.fluent_teal_soft)
        ));
        button.setStrokeColor(ColorStateList.valueOf(
                ContextCompat.getColor(this, R.color.fluent_teal)
        ));
        button.setTextColor(ContextCompat.getColor(this, R.color.fluent_navy));
    }

    private void styleButtonCorrect(MaterialButton button) {
        button.setBackgroundTintList(ColorStateList.valueOf(
                ContextCompat.getColor(this, R.color.fluent_teal_soft)
        ));
        button.setStrokeColor(ColorStateList.valueOf(
                ContextCompat.getColor(this, R.color.fluent_teal)
        ));
        button.setTextColor(ContextCompat.getColor(this, R.color.fluent_teal));
    }

    private void styleButtonWrong(MaterialButton button) {
        button.setBackgroundTintList(ColorStateList.valueOf(
                ContextCompat.getColor(this, R.color.fluent_error_soft)
        ));
        button.setStrokeColor(ColorStateList.valueOf(
                ContextCompat.getColor(this, R.color.fluent_error_text)
        ));
        button.setTextColor(ContextCompat.getColor(this, R.color.fluent_error_text));
    }

    private String getModeDisplayTitle(PracticeMode practiceMode) {
        return switch (practiceMode) {
            case MCQ -> getString(R.string.mode_mcq_title);
            case GUESS_MEANING -> getString(R.string.mode_guess_title);
            case FLASHCARDS -> getString(R.string.mode_flashcards_title);
            case FILL_BLANK -> getString(R.string.mode_fill_title);
            case WORD_MATCH -> getString(R.string.mode_match_title);
            case SENTENCE_BUILD -> getString(R.string.mode_sentence_title);
            default -> getString(R.string.practice_hero_cta);
        };
    }

    // endregion
}
