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
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

/**
 * My Words screen displaying Room-backed vocabulary history with search,
 * date/calendar filtering, bookmarks, difficult words, and learned status filtering.
 */
public class MyWordsFragment extends Fragment {

    private DailyVocabularyRepository repository;
    private PronunciationHelper pronunciationHelper;
    private WordAdapter adapter;
    private RecyclerView rvMyWords;
    private LinearLayout layoutEmptyWords;
    private TextView tvWordCount;
    private MaterialButton btnDateFilter;
    private MaterialButton btnClearDateFilter;

    private List<DailyVocabularyRepository.DateSummary> availableDates = new ArrayList<>();
    private String selectedDateFilter = null;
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
        btnDateFilter = view.findViewById(R.id.btnDateFilter);
        btnClearDateFilter = view.findViewById(R.id.btnClearDateFilter);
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
                repository.setWordBookmarked(word.getId(), !word.isBookmarked(), unused -> reloadHistory());
            }

            @Override
            public void onLearnedClicked(Word word) {
                repository.setWordLearned(word.getId(), !word.isLearned(), unused -> reloadHistory());
            }
        });
        rvMyWords.setAdapter(adapter);

        getParentFragmentManager().setFragmentResultListener(
                WordDetailBottomSheet.RESULT_KEY,
                getViewLifecycleOwner(),
                (requestKey, bundle) -> reloadHistory()
        );

        chipGroupFilter.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (!checkedIds.isEmpty()) {
                selectedChipId = checkedIds.get(0);
                reloadHistory();
            }
        });

        etFilterWords.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // Not needed
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentQuery = s == null ? "" : s.toString().trim();
                reloadHistory();
            }

            @Override
            public void afterTextChanged(Editable s) {
                // Not needed
            }
        });

        btnDateFilter.setOnClickListener(v -> showDateFilterDialog());
        btnClearDateFilter.setOnClickListener(v -> {
            selectedDateFilter = null;
            updateDateFilterUi();
            reloadHistory();
        });

        updateDateFilterUi();
        reloadHistory();
    }

    @Override
    public void onResume() {
        super.onResume();
        reloadHistory();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (pronunciationHelper != null) {
            pronunciationHelper.shutdown();
        }
    }

    private void reloadHistory() {
        int filterMode = getFilterMode();
        repository.loadHistory(selectedDateFilter, filterMode, currentQuery, data -> {
            if (!isAdded() || getView() == null) {
                return;
            }
            availableDates = data.getAvailableDates();
            List<Word> words = data.getWords();
            adapter.updateWords(words);
            tvWordCount.setText(getString(R.string.my_words_count_live, words.size()));

            boolean isEmpty = words.isEmpty();
            rvMyWords.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
            layoutEmptyWords.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        });
    }

    private int getFilterMode() {
        if (selectedChipId == R.id.chipBookmarked) {
            return DailyVocabularyRepository.FILTER_BOOKMARKED;
        } else if (selectedChipId == R.id.chipDifficult) {
            return DailyVocabularyRepository.FILTER_DIFFICULT;
        } else if (selectedChipId == R.id.chipLearned) {
            return DailyVocabularyRepository.FILTER_LEARNED;
        }
        return DailyVocabularyRepository.FILTER_ALL;
    }

    private void showDateFilterDialog() {
        List<String> labels = new ArrayList<>();
        labels.add(getString(R.string.my_words_date_all));
        for (DailyVocabularyRepository.DateSummary summary : availableDates) {
            labels.add(getString(R.string.my_words_date_entry, summary.getDate(), summary.getWordCount()));
        }
        labels.add(getString(R.string.my_words_open_calendar));

        String[] items = labels.toArray(new String[0]);
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.my_words_date_dialog_title)
                .setItems(items, (dialog, which) -> {
                    if (which == 0) {
                        selectedDateFilter = null;
                        updateDateFilterUi();
                        reloadHistory();
                    } else if (which == items.length - 1) {
                        openMaterialCalendarPicker();
                    } else {
                        selectedDateFilter = availableDates.get(which - 1).getDate();
                        updateDateFilterUi();
                        reloadHistory();
                    }
                })
                .show();
    }

    private void openMaterialCalendarPicker() {
        MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker()
                .setTitleText(getString(R.string.my_words_calendar_title))
                .build();

        picker.addOnPositiveButtonClickListener(selectionUtcMillis -> {
            SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            formatter.setTimeZone(TimeZone.getTimeZone("UTC"));
            selectedDateFilter = formatter.format(new Date(selectionUtcMillis));
            updateDateFilterUi();
            reloadHistory();
        });

        picker.show(getParentFragmentManager(), "my_words_date_picker");
    }

    private void updateDateFilterUi() {
        if (selectedDateFilter == null) {
            btnDateFilter.setText(R.string.my_words_date_all);
            btnClearDateFilter.setVisibility(View.GONE);
        } else {
            btnDateFilter.setText(getString(R.string.my_words_date_selected, selectedDateFilter));
            btnClearDateFilter.setVisibility(View.VISIBLE);
        }
    }
}
