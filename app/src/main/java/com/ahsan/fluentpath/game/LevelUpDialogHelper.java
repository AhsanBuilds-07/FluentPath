package com.ahsan.fluentpath.game;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.widget.ImageView;
import android.widget.TextView;

import com.ahsan.fluentpath.R;
import com.ahsan.fluentpath.util.UiAnimations;
import com.google.android.material.button.MaterialButton;

/**
 * Displays an animated celebration popup whenever the player earns enough XP to reach a new level.
 */
public final class LevelUpDialogHelper {

    private LevelUpDialogHelper() {
        // Utility class
    }

    public static void showIfLeveledUp(Context context, GameProgressManager.XpAwardResult result) {
        if (context == null || result == null || !result.isLeveledUp()) {
            return;
        }
        Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        View content = LayoutInflater.from(context).inflate(R.layout.dialog_level_up, null, false);
        dialog.setContentView(content);

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        ImageView ivTrophy = content.findViewById(R.id.ivLevelUpTrophy);
        TextView tvLevelNumber = content.findViewById(R.id.tvLevelUpNumber);
        TextView tvRank = content.findViewById(R.id.tvLevelUpRank);
        TextView tvMessage = content.findViewById(R.id.tvLevelUpMessage);
        MaterialButton btnContinue = content.findViewById(R.id.btnLevelUpContinue);

        tvLevelNumber.setText(context.getString(R.string.level_up_number, result.getNewLevel()));
        tvRank.setText(context.getString(R.string.level_up_rank, result.getRankTitle()));
        tvMessage.setText(context.getString(R.string.level_up_message, result.getTotalXp()));

        btnContinue.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
        UiAnimations.pulsePop(content);
        UiAnimations.pulsePop(ivTrophy);
    }
}
