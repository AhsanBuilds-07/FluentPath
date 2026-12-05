package com.ahsan.fluentpath.ui.home;

import android.Manifest;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.ahsan.fluentpath.MainActivity;
import com.ahsan.fluentpath.R;
import com.ahsan.fluentpath.data.DailyVocabularyRepository;
import com.ahsan.fluentpath.model.Word;
import com.ahsan.fluentpath.reminder.DailyReminderNotificationHelper;
import com.ahsan.fluentpath.reminder.DailyReminderScheduler;
import com.ahsan.fluentpath.reminder.ReminderPreferences;
import com.ahsan.fluentpath.ui.adapter.WordAdapter;
import com.ahsan.fluentpath.ui.detail.WordDetailBottomSheet;
import com.ahsan.fluentpath.util.PronunciationHelper;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;

import java.util.List;

/**
 * Home screen displaying today's 10 daily vocabulary words from Room, learning progress,
 * streak summary, and configurable WorkManager daily study reminders.
 */
public class HomeFragment extends Fragment {

    private DailyVocabularyRepository repository;
    private ReminderPreferences reminderPreferences;
    private PronunciationHelper pronunciationHelper;
    private WordAdapter adapter;

    private TextView tvDailyDateBadge;
    private TextView tvHeroProgress;
    private LinearProgressIndicator progressDaily;
    private TextView tvStreakValue;
    private TextView tvSavedValue;
    private TextView tvReminderStatus;
    private MaterialSwitch switchDailyReminder;
    private MaterialButton btnTestReminder;

    private boolean isUpdatingSwitchProgrammatically = false;
    private boolean pendingEnableAfterPermission = false;

    private final ActivityResultLauncher<String> notificationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (!isAdded() || getView() == null) {
                    return;
                }
                if (granted) {
                    if (pendingEnableAfterPermission) {
                        pendingEnableAfterPermission = false;
                        enableReminderNow();
                    }
                } else {
                    pendingEnableAfterPermission = false;
                    reminderPreferences.setReminderEnabled(false);
                    updateReminderCardUi();
                    Snackbar.make(
                            getView(),
                            getString(R.string.reminder_permission_denied_msg),
                            Snackbar.LENGTH_LONG
                    ).show();
                }
            });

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
        reminderPreferences = new ReminderPreferences(requireContext());
        pronunciationHelper = new PronunciationHelper(requireContext());

        tvDailyDateBadge = view.findViewById(R.id.tvDailyDateBadge);
        tvHeroProgress = view.findViewById(R.id.tvHeroProgress);
        progressDaily = view.findViewById(R.id.progressDaily);
        tvStreakValue = view.findViewById(R.id.tvStreakValue);
        tvSavedValue = view.findViewById(R.id.tvSavedValue);
        tvReminderStatus = view.findViewById(R.id.tvReminderStatus);
        switchDailyReminder = view.findViewById(R.id.switchDailyReminder);
        btnTestReminder = view.findViewById(R.id.btnTestReminder);
        MaterialButton btnReminderTime = view.findViewById(R.id.btnReminderTime);

        MaterialButton btnHeroPractice = view.findViewById(R.id.btnHeroPractice);
        btnHeroPractice.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navigateToPracticeTab();
            }
        });

        setupReminderControls(view, btnReminderTime);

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
        updateReminderCardUi();
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshDailyWords();
        updateReminderCardUi();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (pronunciationHelper != null) {
            pronunciationHelper.shutdown();
        }
    }

    private void setupReminderControls(View rootView, MaterialButton btnReminderTime) {
        switchDailyReminder.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isUpdatingSwitchProgrammatically) {
                return;
            }
            if (isChecked) {
                requestEnableReminder();
            } else {
                reminderPreferences.setReminderEnabled(false);
                DailyReminderScheduler.cancelDailyReminder(requireContext());
                updateReminderCardUi();
                Snackbar.make(rootView, getString(R.string.reminder_disabled_msg), Snackbar.LENGTH_SHORT).show();
            }
        });

        btnReminderTime.setOnClickListener(v -> showReminderTimePicker());

        btnTestReminder.setOnClickListener(v -> {
            if (!DailyReminderNotificationHelper.hasNotificationPermission(requireContext())) {
                pendingEnableAfterPermission = true;
                requestNotificationPermission();
                return;
            }
            DailyReminderScheduler.enqueueTestReminderNow(requireContext());
            Snackbar.make(rootView, getString(R.string.reminder_test_sent_msg), Snackbar.LENGTH_SHORT).show();
        });
    }

    private void requestEnableReminder() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && !DailyReminderNotificationHelper.hasNotificationPermission(requireContext())) {
            pendingEnableAfterPermission = true;
            requestNotificationPermission();
            return;
        }
        enableReminderNow();
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
    }

    private void enableReminderNow() {
        reminderPreferences.setReminderEnabled(true);
        DailyReminderNotificationHelper.ensureNotificationChannel(requireContext());
        DailyReminderScheduler.scheduleDailyReminder(
                requireContext(),
                reminderPreferences.getReminderHour(),
                reminderPreferences.getReminderMinute()
        );
        updateReminderCardUi();
        if (getView() != null) {
            Snackbar.make(
                    getView(),
                    getString(R.string.reminder_enabled_msg, reminderPreferences.getFormattedTime()),
                    Snackbar.LENGTH_SHORT
            ).show();
        }
    }

    private void showReminderTimePicker() {
        MaterialTimePicker picker = new MaterialTimePicker.Builder()
                .setTimeFormat(TimeFormat.CLOCK_12H)
                .setHour(reminderPreferences.getReminderHour())
                .setMinute(reminderPreferences.getReminderMinute())
                .setTitleText(R.string.reminder_picker_title)
                .build();

        picker.addOnPositiveButtonClickListener(v -> {
            reminderPreferences.setReminderTime(picker.getHour(), picker.getMinute());
            if (reminderPreferences.isReminderEnabled()) {
                DailyReminderScheduler.scheduleDailyReminder(
                        requireContext(),
                        picker.getHour(),
                        picker.getMinute()
                );
                if (getView() != null) {
                    Snackbar.make(
                            getView(),
                            getString(R.string.reminder_enabled_msg, reminderPreferences.getFormattedTime()),
                            Snackbar.LENGTH_SHORT
                    ).show();
                }
            } else {
                requestEnableReminder();
            }
            updateReminderCardUi();
        });

        picker.show(getParentFragmentManager(), "daily_reminder_time_picker");
    }

    private void updateReminderCardUi() {
        boolean enabled = reminderPreferences.isReminderEnabled()
                && DailyReminderNotificationHelper.hasNotificationPermission(requireContext());
        String formattedTime = reminderPreferences.getFormattedTime();

        isUpdatingSwitchProgrammatically = true;
        switchDailyReminder.setChecked(enabled);
        isUpdatingSwitchProgrammatically = false;

        tvReminderStatus.setText(getString(
                enabled ? R.string.reminder_status_on : R.string.reminder_status_off,
                formattedTime
        ));
        btnTestReminder.setVisibility(enabled ? View.VISIBLE : View.GONE);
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
