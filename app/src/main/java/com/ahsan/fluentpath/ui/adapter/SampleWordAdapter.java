package com.ahsan.fluentpath.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.ahsan.fluentpath.R;
import com.ahsan.fluentpath.ui.model.SampleWord;

import java.util.ArrayList;
import java.util.List;

/**
 * Reusable RecyclerView adapter that binds SampleWord objects into item_word_card.xml.
 */
public class SampleWordAdapter extends RecyclerView.Adapter<SampleWordAdapter.WordViewHolder> {

    public interface OnWordActionListener {
        void onCardClicked(SampleWord word);
        void onAudioClicked(SampleWord word);
        void onBookmarkClicked(SampleWord word);
    }

    private final List<SampleWord> words = new ArrayList<>();
    private final OnWordActionListener listener;

    public SampleWordAdapter(List<SampleWord> initialWords, OnWordActionListener listener) {
        if (initialWords != null) {
            this.words.addAll(initialWords);
        }
        this.listener = listener;
    }

    public void updateWords(List<SampleWord> updatedWords) {
        words.clear();
        if (updatedWords != null) {
            words.addAll(updatedWords);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public WordViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_word_card, parent, false);
        return new WordViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull WordViewHolder holder, int position) {
        SampleWord item = words.get(position);
        holder.bind(item, listener);
    }

    @Override
    public int getItemCount() {
        return words.size();
    }

    static class WordViewHolder extends RecyclerView.ViewHolder {

        private final TextView tvWord;
        private final TextView tvPronunciation;
        private final TextView tvPartOfSpeech;
        private final TextView tvMeaning;
        private final TextView tvExample;
        private final TextView tvLearnedBadge;
        private final TextView tvDifficultBadge;
        private final ImageView ivLearnedIcon;
        private final ImageButton btnAudio;
        private final ImageButton btnBookmark;

        WordViewHolder(@NonNull View itemView) {
            super(itemView);
            tvWord = itemView.findViewById(R.id.tvWord);
            tvPronunciation = itemView.findViewById(R.id.tvPronunciation);
            tvPartOfSpeech = itemView.findViewById(R.id.tvPartOfSpeech);
            tvMeaning = itemView.findViewById(R.id.tvMeaning);
            tvExample = itemView.findViewById(R.id.tvExample);
            tvLearnedBadge = itemView.findViewById(R.id.tvLearnedBadge);
            tvDifficultBadge = itemView.findViewById(R.id.tvDifficultBadge);
            ivLearnedIcon = itemView.findViewById(R.id.ivLearnedIcon);
            btnAudio = itemView.findViewById(R.id.btnAudio);
            btnBookmark = itemView.findViewById(R.id.btnBookmark);
        }

        void bind(SampleWord word, OnWordActionListener listener) {
            tvWord.setText(word.getWord());
            tvPronunciation.setText(word.getPronunciation());
            tvPartOfSpeech.setText(word.getPartOfSpeech());
            tvMeaning.setText(word.getMeaning());
            tvExample.setText(word.getExample());

            tvLearnedBadge.setVisibility(word.isLearned() ? View.VISIBLE : View.GONE);
            tvDifficultBadge.setVisibility(word.isDifficult() ? View.VISIBLE : View.GONE);

            int learnedTint = ContextCompat.getColor(
                    itemView.getContext(),
                    word.isLearned() ? R.color.fluent_teal : R.color.fluent_outline
            );
            ivLearnedIcon.setColorFilter(learnedTint);

            btnBookmark.setImageResource(
                    word.isBookmarked()
                            ? R.drawable.ic_bookmark_filled
                            : R.drawable.ic_bookmark_outline
            );
            int bookmarkTint = ContextCompat.getColor(
                    itemView.getContext(),
                    word.isBookmarked() ? R.color.fluent_teal : R.color.fluent_navy
            );
            btnBookmark.setColorFilter(bookmarkTint);

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onCardClicked(word);
                }
            });
            btnAudio.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onAudioClicked(word);
                }
            });
            btnBookmark.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onBookmarkClicked(word);
                }
            });
        }
    }
}
