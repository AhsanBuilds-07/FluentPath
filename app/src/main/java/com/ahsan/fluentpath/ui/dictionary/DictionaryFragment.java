package com.ahsan.fluentpath.ui.dictionary;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.ahsan.fluentpath.R;
import com.ahsan.fluentpath.data.DailyVocabularyRepository;
import com.ahsan.fluentpath.model.Word;
import com.ahsan.fluentpath.util.PronunciationHelper;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;

/**
 * Smart Dictionary screen backed by Room vocabulary storage and live TTS pronunciation.
 * Online dictionary API lookup and Indian-language translations will be integrated in Phase 4.
 */
public class DictionaryFragment extends Fragment {

    private DailyVocabularyRepository repository;
    private TextInputEditText etSearchWord;
    private TextView tvDictWord;
    private TextView tvDictPronunciation;
    private TextView tvDictPartOfSpeech;
    private TextView tvDictMeaning;
    private TextView tvDictExample;
    private TextView tvDictSynonyms;
    private TextView tvDictAntonyms;
    private MaterialButton btnToggleTranslate;
    private LinearLayout layoutTranslationPanel;

    private Word currentWord;
    private PronunciationHelper pronunciationHelper;
    private boolean isTranslationVisible = false;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        return inflater.inflate(R.layout.fragment_dictionary, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        repository = new DailyVocabularyRepository(requireContext());
        pronunciationHelper = new PronunciationHelper(requireContext());

        etSearchWord = view.findViewById(R.id.etSearchWord);
        tvDictWord = view.findViewById(R.id.tvDictWord);
        tvDictPronunciation = view.findViewById(R.id.tvDictPronunciation);
        tvDictPartOfSpeech = view.findViewById(R.id.tvDictPartOfSpeech);
        tvDictMeaning = view.findViewById(R.id.tvDictMeaning);
        tvDictExample = view.findViewById(R.id.tvDictExample);
        tvDictSynonyms = view.findViewById(R.id.tvDictSynonyms);
        tvDictAntonyms = view.findViewById(R.id.tvDictAntonyms);
        btnToggleTranslate = view.findViewById(R.id.btnToggleTranslate);
        layoutTranslationPanel = view.findViewById(R.id.layoutTranslationPanel);

        MaterialButton btnSearchWord = view.findViewById(R.id.btnSearchWord);
        ImageButton btnDictAudio = view.findViewById(R.id.btnDictAudio);

        Chip chipResilient = view.findViewById(R.id.chipSampleResilient);
        Chip chipMeticulous = view.findViewById(R.id.chipSampleMeticulous);
        Chip chipCandid = view.findViewById(R.id.chipSampleCandid);

        repository.loadAllDictionaryWords(words -> {
            if (!isAdded() || getView() == null || words == null || words.isEmpty()) {
                return;
            }
            if (currentWord == null) {
                bindWord(words.get(0));
            }
        });

        chipResilient.setOnClickListener(v -> previewSampleWord("Resilient", view));
        chipMeticulous.setOnClickListener(v -> previewSampleWord("Meticulous", view));
        chipCandid.setOnClickListener(v -> previewSampleWord("Candid", view));

        btnSearchWord.setOnClickListener(v -> handleSampleSearch(view));
        etSearchWord.setOnEditorActionListener((textView, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                handleSampleSearch(view);
                return true;
            }
            return false;
        });

        btnDictAudio.setOnClickListener(v -> {
            if (currentWord == null || !pronunciationHelper.speak(currentWord.getWord())) {
                Snackbar.make(view, getString(R.string.tts_unavailable_msg), Snackbar.LENGTH_SHORT).show();
            }
        });

        btnToggleTranslate.setOnClickListener(v -> {
            isTranslationVisible = !isTranslationVisible;
            updateTranslationPanel();
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (pronunciationHelper != null) {
            pronunciationHelper.shutdown();
        }
    }

    private void previewSampleWord(String wordName, View rootView) {
        etSearchWord.setText(wordName);
        etSearchWord.setSelection(wordName.length());
        findAndBindSample(wordName, rootView);
    }

    private void handleSampleSearch(View rootView) {
        String query = etSearchWord.getText() == null ? "" : etSearchWord.getText().toString().trim();
        if (TextUtils.isEmpty(query)) {
            Snackbar.make(rootView, getString(R.string.dict_empty_query_msg), Snackbar.LENGTH_SHORT).show();
            return;
        }
        findAndBindSample(query, rootView);
    }

    private void findAndBindSample(String query, View rootView) {
        repository.findDictionaryWord(query, found -> {
            if (!isAdded() || getView() == null) {
                return;
            }
            if (found != null) {
                bindWord(found);
            } else {
                Snackbar.make(rootView, getString(R.string.dict_sample_notice), Snackbar.LENGTH_SHORT).show();
            }
        });
    }

    private void bindWord(Word word) {
        currentWord = word;
        tvDictWord.setText(word.getWord());
        tvDictPronunciation.setText(word.getPronunciation());
        tvDictPartOfSpeech.setText(word.getPartOfSpeech());
        tvDictMeaning.setText(word.getMeaning());
        tvDictExample.setText(getString(R.string.word_example_quoted, word.getExample()));
        tvDictSynonyms.setText(word.getSynonyms());
        tvDictAntonyms.setText(word.getAntonyms());

        // Translations always stay hidden until requested
        isTranslationVisible = false;
        updateTranslationPanel();
    }

    private void updateTranslationPanel() {
        layoutTranslationPanel.setVisibility(isTranslationVisible ? View.VISIBLE : View.GONE);
        btnToggleTranslate.setText(
                isTranslationVisible ? R.string.dict_translate_hide : R.string.dict_translate_show
        );
    }
}
