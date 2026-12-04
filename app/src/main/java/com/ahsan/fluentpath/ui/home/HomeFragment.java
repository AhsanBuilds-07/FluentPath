package com.ahsan.fluentpath.ui.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.ahsan.fluentpath.MainActivity;
import com.ahsan.fluentpath.R;
import com.ahsan.fluentpath.data.DailyVocabularyRepository;
import com.ahsan.fluentpath.model.Word;
import com.ahsan.fluentpath.ui.adapter.WordAdapter;
import com.ahsan.fluentpath.ui.detail.WordDetailBottomSheet;
import com.ahsan.fluentpath.util.PronunciationHelper;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

/**
 * Home screen displaying today's 10 daily vocabulary words from Room, learning progress, and streak summary.
 */
public class HomeFragment extends Fragment {

    private DailyVocabularyRepository repository;
    private PronunciationHelper pronunciationHelper;
    private WordAdapter adapter;

    private TextView tvDailyDateBadge;
    private TextView tvHeroProgress;
    private LinearProgressIndicator progressDaily;
    private TextView tvStreakValue;
    private TextView tvSavedValue;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        repository = new DailyVocabularyRepository(requireContext());
        pronunciationHelper = new PronunciationHelper(requireContext());

        tvDailyDateBadge = view.findViewById(R.id.tvDailyDateBadge);
        tvHeroProgress = view.findViewById(R.id.tvHeroProgress);
        progressDaily = view.findViewById(R.id.progressDaily);
        tvStreakValue = view.findViewById(R.id.tvStreakValue);
        tvSavedValue = view.findViewById(R.id.tvSavedValue);

        MaterialButton btnHeroPractice = view.findViewById(R.id.btnHeroPractice);
        btnHeroPractice.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navigateToPracticeTab();
            }
        });

        RecyclerView rvDailyPreview = view.findViewById(R.id.rvDailyPreview);
        rvDailyPreview.setLayoutManager(new LinearLayoutManager(requireContext()));

        adapter = new WordAdapter(null, new WordAdapter.OnWordActionListener() {
            @Override
            public void onCardClicked(Word word) {
                WordDetailBottomSheet.newInstance(word.getId())
                        .show(getParentFragmentManager(), "word_detail");
            }

            @Override
            public void onAudioClicked(Word word) {
                if (!pronunciationHelper.speak(word.getWord())) {
                    Snackbar.make(view, getString(R.string.tts_unavailable_msg), Snackbar.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onBookmarkClicked(Word word) {
                boolean next = !word.isBookmarked();
                repository.setWordBookmarked(word.getId(), next, unused -> refreshDailyWords());
            }

            @Override
            public void onLearnedClicked(Word word) {
                boolean next = !word.isLearned();
                repository.setWordLearned(word.getId(), next, unused -> refreshDailyWords());
            }
        });
        rvDailyPreview.setAdapter(adapter);

        getParentFragmentManager().setFragmentResultListener(
                WordDetailBottomSheet.RESULT_KEY,
                getViewLifecycleOwner(),
                (requestKey, bundle) -> refreshDailyWords()
        );

        refreshDailyWords();
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshDailyWords();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (pronunciationHelper != null) {
            pronunciationHelper.shutdown();
        }
    }

    private void refreshDailyWords() {
        repository.loadHomeDashboard(data -> {
            if (!isAdded() || getView() == null) {
                return;
            }
            List<Word> todayWords = data.getTodayWords();
            adapter.updateWords(todayWords);

            int totalCount = todayWords.size();
            int learnedCount = data.getLearnedCount();
            int bookmarkedCount = data.getBookmarkedCount();
            int streakDays = data.getStreakDays();

            tvDailyDateBadge.setText(data.getTodayDate());
            progressDaily.setMax(totalCount > 0 ? totalCount : 10);
            progressDaily.setProgress(learnedCount);
            tvHeroProgress.setText(getString(R.string.home_hero_progress_count, learnedCount, totalCount));
            tvStreakValue.setText(getString(R.string.home_streak_days, streakDays));
            tvSavedValue.setText(getString(R.string.home_saved_count, bookmarkedCount));
        });
    }
}
