package com.ahsan.fluentpath.ui.tutorial;

import android.app.Dialog;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.ahsan.fluentpath.R;
import com.ahsan.fluentpath.game.GameProgressManager;
import com.ahsan.fluentpath.util.UiAnimations;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;
import com.google.android.material.progressindicator.LinearProgressIndicator;

/**
 * First-launch interactive animated walkthrough ("FluentPath Guide Bot")
 * that visually demonstrates daily words, A–Z dictionary + inline translation,
 * gamified XP levels, and daily reminders.
 */
public class AppTutorialDialogFragment extends DialogFragment {

    private static final long AUTO_ADVANCE_MS = 5200L;

    private static class TutorialSlide {
        final String stageTag;
        final int iconRes;
        final String demoTitle;
        final String demoSubtitle;
        final String demoBody;
        final int demoProgress;
        final String botTitle;
        final String botMessage;

        TutorialSlide(
                String stageTag,
                int iconRes,
                String demoTitle,
                String demoSubtitle,
                String demoBody,
                int demoProgress,
                String botTitle,
                String botMessage
        ) {
            this.stageTag = stageTag;
            this.iconRes = iconRes;
            this.demoTitle = demoTitle;
            this.demoSubtitle = demoSubtitle;
            this.demoBody = demoBody;
            this.demoProgress = demoProgress;
            this.botTitle = botTitle;
            this.botMessage = botMessage;
        }
    }

    private final Handler handler = new Handler(Looper.getMainLooper());
    private TutorialSlide[] slides;
    private int currentStep = 0;
    private boolean autoPlaying = true;

    private TextView tvTutorialStepBadge;
    private TextView tvTutorialStageTag;
    private MaterialButton btnTutorialAutoPlay;
    private MaterialCardView cardTutorialDemo;
    private ImageView ivTutorialBotAvatar;
    private ImageView ivTutorialDemoIcon;
    private TextView tvTutorialDemoTitle;
    private TextView tvTutorialDemoSubtitle;
    private TextView tvTutorialDemoBody;
    private LinearProgressIndicator progressTutorialDemo;
    private LinearProgressIndicator progressTutorialSteps;
    private LinearLayout layoutTutorialChatBubble;
    private TextView tvTutorialTitle;
    private TextView tvTutorialBotMessage;
    private MaterialButton btnTutorialPrev;
    private MaterialButton btnTutorialNext;

    private final Runnable autoAdvanceRunnable = new Runnable() {
        @Override
        public void run() {
            if (!isAdded() || !autoPlaying) {
                return;
            }
            if (currentStep < slides.length - 1) {
                currentStep++;
                renderStep(true);
                handler.postDelayed(this, AUTO_ADVANCE_MS);
            } else {
                autoPlaying = false;
                updateAutoPlayButton();
            }
        }
    };

    public static AppTutorialDialogFragment newInstance() {
        return new AppTutorialDialogFragment();
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        Dialog dialog = super.onCreateDialog(savedInstanceState);
        if (dialog.getWindow() != null) {
            dialog.getWindow().requestFeature(Window.FEATURE_NO_TITLE);
        }
        return dialog;
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        return inflater.inflate(R.layout.dialog_app_tutorial, container, false);
    }

    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog != null && dialog.getWindow() != null) {
            int width = (int) (getResources().getDisplayMetrics().widthPixels * 0.94f);
            dialog.getWindow().setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        buildSlides();

        tvTutorialStepBadge = view.findViewById(R.id.tvTutorialStepBadge);
        tvTutorialStageTag = view.findViewById(R.id.tvTutorialStageTag);
        btnTutorialAutoPlay = view.findViewById(R.id.btnTutorialAutoPlay);
        cardTutorialDemo = view.findViewById(R.id.cardTutorialDemo);
        ivTutorialBotAvatar = view.findViewById(R.id.ivTutorialBotAvatar);
        ivTutorialDemoIcon = view.findViewById(R.id.ivTutorialDemoIcon);
        tvTutorialDemoTitle = view.findViewById(R.id.tvTutorialDemoTitle);
        tvTutorialDemoSubtitle = view.findViewById(R.id.tvTutorialDemoSubtitle);
        tvTutorialDemoBody = view.findViewById(R.id.tvTutorialDemoBody);
        progressTutorialDemo = view.findViewById(R.id.progressTutorialDemo);
        progressTutorialSteps = view.findViewById(R.id.progressTutorialSteps);
        layoutTutorialChatBubble = view.findViewById(R.id.layoutTutorialChatBubble);
        tvTutorialTitle = view.findViewById(R.id.tvTutorialTitle);
        tvTutorialBotMessage = view.findViewById(R.id.tvTutorialBotMessage);
        btnTutorialPrev = view.findViewById(R.id.btnTutorialPrev);
        btnTutorialNext = view.findViewById(R.id.btnTutorialNext);

        MaterialButton btnSkip = view.findViewById(R.id.btnTutorialSkip);
        Chip chipAskDaily = view.findViewById(R.id.chipAskDaily);
        Chip chipAskAnyWord = view.findViewById(R.id.chipAskAnyWord);
        Chip chipAskLevel = view.findViewById(R.id.chipAskLevel);

        btnSkip.setOnClickListener(v -> finishTutorial());

        btnTutorialAutoPlay.setOnClickListener(v -> {
            autoPlaying = !autoPlaying;
            updateAutoPlayButton();
            handler.removeCallbacks(autoAdvanceRunnable);
            if (autoPlaying) {
                handler.postDelayed(autoAdvanceRunnable, AUTO_ADVANCE_MS);
            }
        });

        btnTutorialPrev.setOnClickListener(v -> {
            if (currentStep > 0) {
                pauseAutoTour();
                currentStep--;
                renderStep(true);
            }
        });

        btnTutorialNext.setOnClickListener(v -> {
            pauseAutoTour();
            if (currentStep < slides.length - 1) {
                currentStep++;
                renderStep(true);
            } else {
                finishTutorial();
            }
        });

        chipAskDaily.setOnClickListener(v -> replyFromBot(
                getString(R.string.tutorial_q_daily),
                getString(R.string.tutorial_a_daily)
        ));
        chipAskAnyWord.setOnClickListener(v -> replyFromBot(
                getString(R.string.tutorial_q_any_word),
                getString(R.string.tutorial_a_any_word)
        ));
        chipAskLevel.setOnClickListener(v -> replyFromBot(
                getString(R.string.tutorial_q_level),
                getString(R.string.tutorial_a_level)
        ));

        progressTutorialSteps.setMax(slides.length);
        renderStep(false);
        updateAutoPlayButton();
        handler.postDelayed(autoAdvanceRunnable, AUTO_ADVANCE_MS);
    }

    @Override
    public void onDestroyView() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroyView();
    }

    private void buildSlides() {
        slides = new TutorialSlide[]{
                new TutorialSlide(
                        getString(R.string.tutorial_s1_tag),
                        R.drawable.ic_trophy,
                        getString(R.string.tutorial_s1_demo_title),
                        getString(R.string.tutorial_s1_demo_sub),
                        getString(R.string.tutorial_s1_demo_body),
                        35,
                        getString(R.string.tutorial_s1_bot_title),
                        getString(R.string.tutorial_s1_bot_msg)
                ),
                new TutorialSlide(
                        getString(R.string.tutorial_s2_tag),
                        R.drawable.ic_home,
                        getString(R.string.tutorial_s2_demo_title),
                        getString(R.string.tutorial_s2_demo_sub),
                        getString(R.string.tutorial_s2_demo_body),
                        60,
                        getString(R.string.tutorial_s2_bot_title),
                        getString(R.string.tutorial_s2_bot_msg)
                ),
                new TutorialSlide(
                        getString(R.string.tutorial_s3_tag),
                        R.drawable.ic_dictionary,
                        getString(R.string.tutorial_s3_demo_title),
                        getString(R.string.tutorial_s3_demo_sub),
                        getString(R.string.tutorial_s3_demo_body),
                        80,
                        getString(R.string.tutorial_s3_bot_title),
                        getString(R.string.tutorial_s3_bot_msg)
                ),
                new TutorialSlide(
                        getString(R.string.tutorial_s4_tag),
                        R.drawable.ic_quiz,
                        getString(R.string.tutorial_s4_demo_title),
                        getString(R.string.tutorial_s4_demo_sub),
                        getString(R.string.tutorial_s4_demo_body),
                        90,
                        getString(R.string.tutorial_s4_bot_title),
                        getString(R.string.tutorial_s4_bot_msg)
                ),
                new TutorialSlide(
                        getString(R.string.tutorial_s5_tag),
                        R.drawable.ic_notifications,
                        getString(R.string.tutorial_s5_demo_title),
                        getString(R.string.tutorial_s5_demo_sub),
                        getString(R.string.tutorial_s5_demo_body),
                        100,
                        getString(R.string.tutorial_s5_bot_title),
                        getString(R.string.tutorial_s5_bot_msg)
                )
        };
    }

    private void renderStep(boolean animate) {
        TutorialSlide slide = slides[currentStep];
        tvTutorialStepBadge.setText(getString(R.string.tutorial_step_badge, currentStep + 1, slides.length));
        tvTutorialStageTag.setText(slide.stageTag);
        ivTutorialDemoIcon.setImageResource(slide.iconRes);
        tvTutorialDemoTitle.setText(slide.demoTitle);
        tvTutorialDemoSubtitle.setText(slide.demoSubtitle);
        tvTutorialDemoBody.setText(slide.demoBody);
        progressTutorialDemo.setProgressCompat(slide.demoProgress, animate);
        progressTutorialSteps.setProgressCompat(currentStep + 1, animate);

        tvTutorialTitle.setText(slide.botTitle);
        tvTutorialBotMessage.setText(slide.botMessage);

        btnTutorialPrev.setEnabled(currentStep > 0);
        btnTutorialNext.setText(currentStep == slides.length - 1
                ? R.string.tutorial_finish
                : R.string.tutorial_next);

        if (animate) {
            UiAnimations.flipCard(cardTutorialDemo, null);
            UiAnimations.pulsePop(ivTutorialBotAvatar);
            UiAnimations.animateCardEntrance(layoutTutorialChatBubble, 0);
        }
    }

    private void replyFromBot(String question, String answer) {
        pauseAutoTour();
        tvTutorialTitle.setText(question);
        tvTutorialBotMessage.setText(answer);
        UiAnimations.pulsePop(ivTutorialBotAvatar);
        UiAnimations.pulsePop(layoutTutorialChatBubble);
    }

    private void pauseAutoTour() {
        autoPlaying = false;
        handler.removeCallbacks(autoAdvanceRunnable);
        updateAutoPlayButton();
    }

    private void updateAutoPlayButton() {
        if (btnTutorialAutoPlay != null) {
            btnTutorialAutoPlay.setText(autoPlaying ? R.string.tutorial_pause : R.string.tutorial_play);
        }
    }

    private void finishTutorial() {
        if (getContext() != null) {
            new GameProgressManager(getContext()).markTutorialSeen();
        }
        dismiss();
    }
}
