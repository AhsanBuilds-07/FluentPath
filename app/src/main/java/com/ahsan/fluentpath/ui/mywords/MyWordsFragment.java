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
import com.ahsan.fluentpath.ui.adapter.SampleWordAdapter;
import com.ahsan.fluentpath.ui.data.SampleDataProvider;
import com.ahsan.fluentpath.ui.model.SampleWord;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * My Words screen displaying sample saved, bookmarked, and difficult words with filter chips.
 */
public class MyWordsFragment extends Fragment {

    private List<SampleWord> allSampleWords;
    private SampleWordAdapter adapter;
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

        allSampleWords = SampleDataProvider.getDictionarySampleWords();

        rvMyWords = view.findViewById(R.id.rvMyWords);
        layoutEmptyWords = view.findViewById(R.id.layoutEmptyWords);
        tvWordCount = view.findViewById(R.id.tvWordCount);
        TextInputEditText etFilterWords = view.findViewById(R.id.etFilterWords);
        ChipGroup chipGroupFilter = view.findViewById(R.id.chipGroupFilter);

        rvMyWords.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new SampleWordAdapter(allSampleWords, new SampleWordAdapter.OnWordActionListener() {
            @Override
            public void onCardClicked(SampleWord word) {
                Snackbar.make(view, word.getWord() + ": " + getString(R.string.preview_daily_logic_msg), Snackbar.LENGTH_SHORT).show();
            }

            @Override
            public void onAudioClicked(SampleWord word) {
                Snackbar.make(view, getString(R.string.preview_audio_msg), Snackbar.LENGTH_SHORT).show();
            }

            @Override
            public void onBookmarkClicked(SampleWord word) {
                Snackbar.make(view, getString(R.string.preview_daily_logic_msg), Snackbar.LENGTH_SHORT).show();
            }
        });
        rvMyWords.setAdapter(adapter);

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

        applyFilters();
    }

    private void applyFilters() {
        List<SampleWord> filtered = new ArrayList<>();

        for (SampleWord item : allSampleWords) {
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
        tvWordCount.setText(getString(R.string.my_words_count, filtered.size()));

        boolean isEmpty = filtered.isEmpty();
        rvMyWords.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        layoutEmptyWords.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
    }

    private boolean matchesChip(SampleWord item) {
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
