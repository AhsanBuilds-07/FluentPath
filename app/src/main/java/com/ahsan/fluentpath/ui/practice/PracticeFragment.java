package com.ahsan.fluentpath.ui.practice;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.ahsan.fluentpath.R;
import com.ahsan.fluentpath.data.DailyVocabularyRepository;
import com.ahsan.fluentpath.game.GameProgressManager;
import com.ahsan.fluentpath.practice.PracticeMode;
import com.ahsan.fluentpath.practice.PracticeProgressStore;
import com.ahsan.fluentpath.practice.PracticeSource;
import com.ahsan.fluentpath.util.UiAnimations;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.progressindicator.LinearProgressIndicator;

/**
 * Gamified Practice Arena displaying Level/XP progress, live accuracy/streak stats,
 * word pool selection, and 6 animated XP-rewarding game modes.
 */
public class PracticeFragment extends Fragment {

    private DailyVocabularyRepository repository;
    private PracticeProgressStore progressStore;
    private GameProgressManager gameProgressManager;

    private View cardPracticeHero;
    private TextView tvPracticeBadge;
    private TextView tvPracticeLevelBadge;
    private TextView tvPracticeHeroStats;
    private LinearProgressIndicator progressPracticeXp;
    private TextView tvPracticeXpText;
    private TextView tvPracticeAccuracy;
    private TextView tvPracticeBestScore;
    private TextView tvPracticeStreak;
    private TextView tvPracticeLearnedTotal;
    private Chip chipSourceRevision;

    private PracticeSource selectedSource = PracticeSource.TODAY;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        return inflater.inflate(R.layout.fragment_practice, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        repository = new DailyVocabularyRepository(requireContext());
        progressStore = new PracticeProgressStore(requireContext());
        gameProgressManager = new GameProgressManager(requireContext());

        cardPracticeHero = view.findViewById(R.id.cardPracticeHero);
        tvPracticeBadge = view.findViewById(R.id.tvPracticeBadge);
        tvPracticeLevelBadge = view.findViewById(R.id.tvPracticeLevelBadge);
        tvPracticeHeroStats = view.findViewById(R.id.tvPracticeHeroStats);
        progressPracticeXp = view.findViewById(R.id.progressPracticeXp);
        tvPracticeXpText = view.findViewById(R.id.tvPracticeXpText);
        tvPracticeAccuracy = view.findViewById(R.id.tvPracticeAccuracy);
        tvPracticeBestScore = view.findViewById(R.id.tvPracticeBestScore);
        tvPracticeStreak = view.findViewById(R.id.tvPracticeStreak);
        tvPracticeLearnedTotal = view.findViewById(R.id.tvPracticeLearnedTotal);
        chipSourceRevision = view.findViewById(R.id.chipSourceRevision);

        ChipGroup chipGroupPracticeSource = view.findViewById(R.id.chipGroupPracticeSource);
        chipGroupPracticeSource.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                return;
            }
            int checkedId = checkedIds.get(0);
            if (checkedId == R.id.chipSourceRevision) {
                selectedSource = PracticeSource.REVISION;
            } else if (checkedId == R.id.chipSourceAll) {
                selectedSource = PracticeSource.ALL_UNLOCKED;
            } else {
                selectedSource = PracticeSource.TODAY;
            }
        });

        MaterialButton btnStartQuickQuiz = view.findViewById(R.id.btnStartQuickQuiz);
        MaterialCardView cardMcq = view.findViewById(R.id.cardMcq);
        MaterialCardView cardGuessMeaning = view.findViewById(R.id.cardGuessMeaning);
        MaterialCardView cardFlashcards = view.findViewById(R.id.cardFlashcards);
        MaterialCardView cardFillBlank = view.findViewById(R.id.cardFillBlank);
        MaterialCardView cardWordMatch = view.findViewById(R.id.cardWordMatch);
        MaterialCardView cardSentenceBuild = view.findViewById(R.id.cardSentenceBuild);

        btnStartQuickQuiz.setOnClickListener(v -> launchSession(PracticeMode.QUICK_MIX));
        cardMcq.setOnClickListener(v -> launchSession(PracticeMode.MCQ));
        cardGuessMeaning.setOnClickListener(v -> launchSession(PracticeMode.GUESS_MEANING));
        cardFlashcards.setOnClickListener(v -> launchSession(PracticeMode.FLASHCARDS));
        cardFillBlank.setOnClickListener(v -> launchSession(PracticeMode.FILL_BLANK));
        cardWordMatch.setOnClickListener(v -> launchSession(PracticeMode.WORD_MATCH));
        cardSentenceBuild.setOnClickListener(v -> launchSession(PracticeMode.SENTENCE_BUILD));

        UiAnimations.animateCardEntrance(cardPracticeHero, 0);
        UiAnimations.animateCardEntrance(cardMcq, 1);
        UiAnimations.animateCardEntrance(cardGuessMeaning, 2);
        UiAnimations.animateCardEntrance(cardFlashcards, 3);
        UiAnimations.animateCardEntrance(cardFillBlank, 4);
        UiAnimations.animateCardEntrance(cardWordMatch, 5);
        UiAnimations.animateCardEntrance(cardSentenceBuild, 6);
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshPracticeDashboard();
    }

    private void refreshPracticeDashboard() {
        GameProgressManager.GameSnapshot snap = gameProgressManager.getSnapshot();
        tvPracticeLevelBadge.setText(getString(
                R.string.game_level_pill,
                snap.getLevel(),
                snap.getRankTitle()
        ));
        progressPracticeXp.setMax(snap.getXpForNextLevel());
        UiAnimations.animateProgressBar(progressPracticeXp, snap.getXpIntoLevel());
        tvPracticeXpText.setText(getString(
                R.string.game_xp_progress,
                snap.getXpIntoLevel(),
                snap.getXpForNextLevel(),
                snap.getLevel() + 1
        ));

        int quizzesCompleted = progressStore.getQuizzesCompleted();
        int overallAccuracy = progressStore.getOverallAccuracyPercent();
        int bestAccuracy = progressStore.getBestAccuracyPercent();

        if (quizzesCompleted > 0) {
            tvPracticeBadge.setText(getString(R.string.practice_badge_live, quizzesCompleted));
            tvPracticeHeroStats.setText(getString(
                    R.string.practice_hero_stats_live,
                    overallAccuracy,
                    bestAccuracy,
                    snap.getTotalXp()
            ));
            tvPracticeAccuracy.setText(getString(R.string.practice_stat_percent, overallAccuracy));
            tvPracticeBestScore.setText(getString(R.string.practice_stat_best, bestAccuracy));
        } else {
            tvPracticeBadge.setText(R.string.practice_badge_new);
            tvPracticeHeroStats.setText(R.string.practice_hero_stats_empty);
            tvPracticeAccuracy.setText(R.string.practice_stat_percent_empty);
            tvPracticeBestScore.setText(R.string.practice_stat_best_none);
        }

        repository.loadPracticeOverview(data -> {
            if (!isAdded()) {
                return;
            }
            tvPracticeStreak.setText(getString(R.string.home_streak_days, data.getStreakDays()));
            tvPracticeLearnedTotal.setText(
                    getString(R.string.practice_stat_learned_sub, data.getTotalLearnedCount())
            );
            if (data.getRevisionWordCount() > 0) {
                chipSourceRevision.setText(
                        getString(R.string.practice_source_revision, data.getRevisionWordCount())
                );
            } else {
                chipSourceRevision.setText(R.string.practice_source_revision_empty);
            }
        });
    }

    private void launchSession(PracticeMode mode) {
        Intent intent = new Intent(requireContext(), PracticeSessionActivity.class);
        intent.putExtra(PracticeSessionActivity.EXTRA_MODE, mode.name());
        intent.putExtra(PracticeSessionActivity.EXTRA_SOURCE, selectedSource.name());
        startActivity(intent);
    }
}
