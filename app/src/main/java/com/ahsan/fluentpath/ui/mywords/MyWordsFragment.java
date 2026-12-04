package com.ahsan.fluentpath.ui.mywords;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.ahsan.fluentpath.R;
import com.ahsan.fluentpath.data.DailyVocabularyRepository;
import com.ahsan.fluentpath.model.Word;
import com.ahsan.fluentpath.ui.adapter.WordAdapter;
import com.ahsan.fluentpath.ui.detail.WordDetailBottomSheet;
import com.ahsan.fluentpath.util.PronunciationHelper;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * My Words screen displaying unlocked, bookmarked, difficult, and learned words with live filtering.
 */
public class MyWordsFragment extends Fragment {

    private DailyVocabularyRepository repository;
    private PronunciationHelper pronunciationHelper;
    private List<Word> historyWords = new ArrayList<>();
    private WordAdapter adapter;
    private RecyclerView rvMyWords;
    private LinearLayout layoutEmptyWords;
    private TextView tvWordCount;

    private String currentQuery = "";
    private int selectedChipId = R.id.chipAll;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        return inflater.inflate(R.layout.fragment_my_words, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        repository = new DailyVocabularyRepository(requireContext());
        pronunciationHelper = new PronunciationHelper(requireContext());

        rvMyWords = view.findViewById(R.id.rvMyWords);
        layoutEmptyWords = view.findViewById(R.id.layoutEmptyWords);
        tvWordCount = view.findViewById(R.id.tvWordCount);
        TextInputEditText etFilterWords = view.findViewById(R.id.etFilterWords);
        ChipGroup chipGroupFilter = view.findViewById(R.id.chipGroupFilter);

        rvMyWords.setLayoutManager(new LinearLayoutManager(requireContext()));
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
                repository.setWordBookmarked(word.getId(), !word.isBookmarked());
                reloadAndFilter();
            }

            @Override
            public void onLearnedClicked(Word word) {
                repository.setWordLearned(word.getId(), !word.isLearned());
                reloadAndFilter();
            }
        });
        rvMyWords.setAdapter(adapter);

        getParentFragmentManager().setFragmentResultListener(
                WordDetailBottomSheet.RESULT_KEY,
                getViewLifecycleOwner(),
                (requestKey, bundle) -> reloadAndFilter()
        );

        chipGroupFilter.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (!checkedIds.isEmpty()) {
                selectedChipId = checkedIds.get(0);
                applyFilters();
            }
        });

        etFilterWords.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // Not needed
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentQuery = s == null ? "" : s.toString().trim().toLowerCase(Locale.ROOT);
                applyFilters();
            }

            @Override
            public void afterTextChanged(Editable s) {
                // Not needed
            }
        });

        reloadAndFilter();
    }

    @Override
    public void onResume() {
        super.onResume();
        reloadAndFilter();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (pronunciationHelper != null) {
            pronunciationHelper.shutdown();
        }
    }

    private void reloadAndFilter() {
        historyWords = repository.getHistoryWords();
        applyFilters();
    }

    private void applyFilters() {
        List<Word> filtered = new ArrayList<>();

        for (Word item : historyWords) {
            if (!matchesChip(item)) {
                continue;
            }
            if (!currentQuery.isEmpty()
                    && !item.getWord().toLowerCase(Locale.ROOT).contains(currentQuery)
                    && !item.getMeaning().toLowerCase(Locale.ROOT).contains(currentQuery)) {
                continue;
            }
            filtered.add(item);
        }

        adapter.updateWords(filtered);
        tvWordCount.setText(getString(R.string.my_words_count_live, filtered.size()));

        boolean isEmpty = filtered.isEmpty();
        rvMyWords.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        layoutEmptyWords.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
    }

    private boolean matchesChip(Word item) {
        if (selectedChipId == R.id.chipBookmarked) {
            return item.isBookmarked();
        } else if (selectedChipId == R.id.chipDifficult) {
            return item.isDifficult();
        } else if (selectedChipId == R.id.chipLearned) {
            return item.isLearned();
        }
        return true;
    }
}
