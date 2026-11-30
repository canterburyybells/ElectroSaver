package com.example.electrosaver;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class NavHelper {

    public static void setupBottomNav(AppCompatActivity activity, int activeTab) {
        if (activity.getSupportActionBar() != null) {
            activity.getSupportActionBar().hide();
        }

        TextView tvSubtitle = activity.findViewById(R.id.tvHeaderSubtitle);
        if (tvSubtitle != null) {
            if (activeTab == 1) tvSubtitle.setText("Electricity Bill Estimator");
            if (activeTab == 2) tvSubtitle.setText("Saved Calculation History");
            if (activeTab == 3) tvSubtitle.setText("Student & App Information");
            if (activeTab == 4) tvSubtitle.setText("Bill Record Details");
        }

        // Top-Left Back Arrow on Every Page
        ImageButton btnTopBack = activity.findViewById(R.id.btnTopBack);
        if (btnTopBack != null) {
            btnTopBack.setOnClickListener(v -> activity.getOnBackPressedDispatcher().onBackPressed());
        }

        Button navCalculator = activity.findViewById(R.id.navCalculator);
        Button navHistory = activity.findViewById(R.id.navHistory);
        Button navAbout = activity.findViewById(R.id.navAbout);

        int activeBlue = ContextCompat.getColor(activity, R.color.primary_blue);

        if (activeTab == 1) styleActive(navCalculator, activeBlue);
        if (activeTab == 2) styleActive(navHistory, activeBlue);
        if (activeTab == 3) styleActive(navAbout, activeBlue);

        navCalculator.setOnClickListener(v -> {
            if (activeTab != 1) {
                Intent intent = new Intent(activity, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                activity.startActivity(intent);
                if (!(activity instanceof MainActivity)) activity.finish();
            }
        });

        navHistory.setOnClickListener(v -> {
            if (activeTab != 2) {
                Intent intent = new Intent(activity, HistoryActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                activity.startActivity(intent);
                if (!(activity instanceof MainActivity)) activity.finish();
            }
        });

        navAbout.setOnClickListener(v -> {
            if (activeTab != 3) {
                Intent intent = new Intent(activity, AboutActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                activity.startActivity(intent);
                if (!(activity instanceof MainActivity)) activity.finish();
            }
        });
    }

    private static void styleActive(Button btn, int color) {
        btn.setBackgroundTintList(ColorStateList.valueOf(color));
        btn.setTextColor(Color.WHITE);
        ((com.google.android.material.button.MaterialButton) btn).setIconTint(ColorStateList.valueOf(Color.WHITE));
    }
}