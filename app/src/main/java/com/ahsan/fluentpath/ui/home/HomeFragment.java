package com.ahsan.fluentpath.ui.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.ahsan.fluentpath.MainActivity;
import com.ahsan.fluentpath.R;
import com.ahsan.fluentpath.ui.adapter.SampleWordAdapter;
import com.ahsan.fluentpath.ui.data.SampleDataProvider;
import com.ahsan.fluentpath.ui.model.SampleWord;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;

/**
 * Home screen showing daily vocabulary progress, quick stats, and sample daily word cards.
 */
public class HomeFragment extends Fragment {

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

        MaterialButton btnHeroPractice = view.findViewById(R.id.btnHeroPractice);
        btnHeroPractice.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navigateToPracticeTab();
            }
        });

        RecyclerView rvDailyPreview = view.findViewById(R.id.rvDailyPreview);
        rvDailyPreview.setLayoutManager(new LinearLayoutManager(requireContext()));

        SampleWordAdapter adapter = new SampleWordAdapter(
                SampleDataProvider.getHomePreviewWords(),
                new SampleWordAdapter.OnWordActionListener() {
                    @Override
                    public void onCardClicked(SampleWord word) {
                        showMessage(view, word.getWord() + ": " + getString(R.string.preview_daily_logic_msg));
                    }

                    @Override
                    public void onAudioClicked(SampleWord word) {
                        showMessage(view, getString(R.string.preview_audio_msg));
                    }

                    @Override
                    public void onBookmarkClicked(SampleWord word) {
                        showMessage(view, getString(R.string.preview_daily_logic_msg));
                    }
                }
        );
        rvDailyPreview.setAdapter(adapter);
    }

    private void showMessage(View rootView, String message) {
        Snackbar.make(rootView, message, Snackbar.LENGTH_SHORT).show();
    }
}
