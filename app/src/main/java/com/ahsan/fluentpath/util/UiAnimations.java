package com.ahsan.fluentpath.util;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.TextView;

import com.google.android.material.progressindicator.LinearProgressIndicator;

/**
 * Reusable lightweight ViewPropertyAnimator and ObjectAnimator helpers
 * that give FluentPath responsive, game-like visual polish.
 */
public final class UiAnimations {

    private UiAnimations() {
        // Utility class
    }

    public static void animateCardEntrance(View view, int staggerIndex) {
        if (view == null) {
            return;
        }
        view.animate().cancel();
        view.setAlpha(0f);
        view.setTranslationY(28f);
        long delay = Math.min(staggerIndex, 6) * 45L;
        view.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(delay)
                .setDuration(280L)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    public static void pulsePop(View view) {
        if (view == null) {
            return;
        }
        view.animate().cancel();
        view.setScaleX(0.92f);
        view.setScaleY(0.92f);
        view.animate()
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(260L)
                .setInterpolator(new OvershootInterpolator(1.6f))
                .start();
    }

    public static void shakeError(View view) {
        if (view == null) {
            return;
        }
        ObjectAnimator animator = ObjectAnimator.ofFloat(
                view,
                "translationX",
                0f, -16f, 16f, -12f, 12f, -6f, 6f, 0f
        );
        animator.setDuration(360L);
        animator.start();
    }

    public static void animateProgressBar(LinearProgressIndicator bar, int targetProgress) {
        if (bar == null) {
            return;
        }
        bar.setProgressCompat(targetProgress, true);
    }

    public static void flipCard(View card, Runnable onMidFlip) {
        if (card == null) {
            if (onMidFlip != null) {
                onMidFlip.run();
            }
            return;
        }
        float scale = card.getResources().getDisplayMetrics().density;
        card.setCameraDistance(8000f * scale);
        card.animate().cancel();
        card.animate()
                .rotationY(90f)
                .setDuration(140L)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        card.animate().setListener(null);
                        if (onMidFlip != null) {
                            onMidFlip.run();
                        }
                        card.setRotationY(-90f);
                        card.animate()
                                .rotationY(0f)
                                .setDuration(160L)
                                .setInterpolator(new DecelerateInterpolator())
                                .start();
                    }
                })
                .start();
    }

    public static void showFloatingXpToast(TextView badgeView, String label) {
        if (badgeView == null) {
            return;
        }
        badgeView.animate().cancel();
        badgeView.setText(label);
        badgeView.setVisibility(View.VISIBLE);
        badgeView.setAlpha(0f);
        badgeView.setTranslationY(24f);
        badgeView.setScaleX(0.85f);
        badgeView.setScaleY(0.85f);
        badgeView.animate()
                .alpha(1f)
                .translationY(0f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(240L)
                .setInterpolator(new OvershootInterpolator(1.3f))
                .withEndAction(() -> badgeView.animate()
                        .alpha(0f)
                        .translationY(-28f)
                        .setStartDelay(1100L)
                        .setDuration(320L)
                        .withEndAction(() -> badgeView.setVisibility(View.GONE))
                        .start())
                .start();
    }
}
