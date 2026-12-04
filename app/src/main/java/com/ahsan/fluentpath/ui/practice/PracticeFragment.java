package com.ahsan.fluentpath.ui.practice;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.ahsan.fluentpath.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.snackbar.Snackbar;

/**
 * Practice screen showcasing daily quiz summary and interactive exercise modes (Phase 1 UI).
 */
public class PracticeFragment extends Fragment {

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

        MaterialButton btnStartQuickQuiz = view.findViewById(R.id.btnStartQuickQuiz);
        MaterialCardView cardMcq = view.findViewById(R.id.cardMcq);
        MaterialCardView cardFlashcards = view.findViewById(R.id.cardFlashcards);
        MaterialCardView cardFillBlank = view.findViewById(R.id.cardFillBlank);
        MaterialCardView cardWordMatch = view.findViewById(R.id.cardWordMatch);

        View.OnClickListener previewClickListener = v ->
                Snackbar.make(view, getString(R.string.preview_practice_msg), Snackbar.LENGTH_SHORT).show();

        btnStartQuickQuiz.setOnClickListener(previewClickListener);
        cardMcq.setOnClickListener(previewClickListener);
        cardFlashcards.setOnClickListener(previewClickListener);
        cardFillBlank.setOnClickListener(previewClickListener);
        cardWordMatch.setOnClickListener(previewClickListener);
    }
}
