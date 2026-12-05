package com.ahsan.fluentpath.ui.detail;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.ahsan.fluentpath.R;
import com.ahsan.fluentpath.data.DailyVocabularyRepository;
import com.ahsan.fluentpath.model.Word;
import com.ahsan.fluentpath.util.PronunciationHelper;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;

/**
 * Bottom sheet showing full word details (meaning, example, synonyms, antonyms,
 * common phrases, audio pronunciation) and Room-backed learning toggles.
 */
public class WordDetailBottomSheet extends BottomSheetDialogFragment {

    public static final String RESULT_KEY = "word_detail_updated";
    private static final String ARG_WORD_ID = "arg_word_id";

    private DailyVocabularyRepository repository;
    private PronunciationHelper pronunciationHelper;
    private Word currentWord;

    private TextView tvWord;
    private TextView tvPronunciation;
    private TextView tvPartOfSpeech;
    private TextView tvMeaning;
    private TextView tvExample;
    private TextView tvSynonyms;
    private TextView tvAntonyms;
    private TextView tvPhrases;

    private MaterialButton btnDetailLearned;
    private MaterialButton btnDetailBookmark;
    private MaterialButton btnDetailDifficult;

    public static WordDetailBottomSheet newInstance(String wordId) {
        WordDetailBottomSheet sheet = new WordDetailBottomSheet();
        Bundle args = new Bundle();
        args.putString(ARG_WORD_ID, wordId);
        sheet.setArguments(args);
        return sheet;
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        return inflater.inflate(R.layout.bottom_sheet_word_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        repository = new DailyVocabularyRepository(requireContext());
        pronunciationHelper = new PronunciationHelper(requireContext());

        tvWord = view.findViewById(R.id.tvDetailWord);
        tvPronunciation = view.findViewById(R.id.tvDetailPronunciation);
        tvPartOfSpeech = view.findViewById(R.id.tvDetailPartOfSpeech);
        tvMeaning = view.findViewById(R.id.tvDetailMeaning);
        tvExample = view.findViewById(R.id.tvDetailExample);
        tvSynonyms = view.findViewById(R.id.tvDetailSynonyms);
        tvAntonyms = view.findViewById(R.id.tvDetailAntonyms);
        tvPhrases = view.findViewById(R.id.tvDetailPhrases);
        ImageButton btnAudio = view.findViewById(R.id.btnDetailAudio);

        btnDetailLearned = view.findViewById(R.id.btnDetailLearned);
        btnDetailBookmark = view.findViewById(R.id.btnDetailBookmark);
        btnDetailDifficult = view.findViewById(R.id.btnDetailDifficult);

        String wordId = getArguments() != null ? getArguments().getString(ARG_WORD_ID) : null;
        repository.loadWordById(wordId, word -> {
            if (!isAdded() || getView() == null) {
                return;
            }
            if (word == null) {
                dismiss();
                return;
            }
            currentWord = word;
            bindWordDetails();
        });

        btnAudio.setOnClickListener(v -> {
            if (currentWord == null || !pronunciationHelper.speak(currentWord.getWord())) {
                Snackbar.make(view, getString(R.string.tts_unavailable_msg), Snackbar.LENGTH_SHORT).show();
            }
        });

        btnDetailLearned.setOnClickListener(v -> {
            if (currentWord == null) {
                return;
            }
            boolean next = !currentWord.isLearned();
            currentWord.setLearned(next);
            updateActionButtons();
            if (next && getContext() != null) {
                com.ahsan.fluentpath.game.GameProgressManager.XpAwardResult xpResult =
                        new com.ahsan.fluentpath.game.GameProgressManager(requireContext()).recordWordLearned();
                com.ahsan.fluentpath.game.LevelUpDialogHelper.showIfLeveledUp(requireContext(), xpResult);
            }
            repository.setWordLearned(currentWord.getId(), next, unused -> notifyParentUpdated());
        });

        btnDetailBookmark.setOnClickListener(v -> {
            if (currentWord == null) {
                return;
            }
            boolean next = !currentWord.isBookmarked();
            currentWord.setBookmarked(next);
            updateActionButtons();
            repository.setWordBookmarked(currentWord.getId(), next, unused -> notifyParentUpdated());
        });

        btnDetailDifficult.setOnClickListener(v -> {
            if (currentWord == null) {
                return;
            }
            boolean next = !currentWord.isDifficult();
            currentWord.setDifficult(next);
            updateActionButtons();
            repository.setWordDifficult(currentWord.getId(), next, unused -> notifyParentUpdated());
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (pronunciationHelper != null) {
            pronunciationHelper.shutdown();
        }
    }

    private void bindWordDetails() {
        tvWord.setText(currentWord.getWord());
        tvPronunciation.setText(currentWord.getPronunciation());
        tvPartOfSpeech.setText(currentWord.getPartOfSpeech());
        tvMeaning.setText(currentWord.getMeaning());
        tvExample.setText(currentWord.getExample());
        tvSynonyms.setText(currentWord.getSynonyms());
        tvAntonyms.setText(currentWord.getAntonyms());
        tvPhrases.setText(currentWord.getCommonPhrases());
        updateActionButtons();
    }

    private void updateActionButtons() {
        if (!isAdded() || currentWord == null) {
            return;
        }
        if (currentWord.isLearned()) {
            btnDetailLearned.setText(R.string.action_learned_done);
            btnDetailLearned.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.fluent_teal));
        } else {
            btnDetailLearned.setText(R.string.action_mark_learned);
            btnDetailLearned.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.fluent_navy));
        }

        btnDetailBookmark.setText(currentWord.isBookmarked()
                ? R.string.action_bookmarked_done
                : R.string.action_bookmark);
        btnDetailBookmark.setIconResource(currentWord.isBookmarked()
                ? R.drawable.ic_bookmark_filled
                : R.drawable.ic_bookmark_outline);

        btnDetailDifficult.setText(currentWord.isDifficult()
                ? R.string.action_difficult_done
                : R.string.action_mark_difficult);
    }

    private void notifyParentUpdated() {
        if (isAdded()) {
            getParentFragmentManager().setFragmentResult(RESULT_KEY, new Bundle());
        }
    }
}
