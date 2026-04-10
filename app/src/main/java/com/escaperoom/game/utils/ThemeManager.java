package com.escaperoom.game.utils;



import android.app.Activity;
import android.graphics.Color;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;

public class ThemeManager {

    public static final String HORROR  = "Horror";
    public static final String MYSTERY = "Mystery";
    public static final String SCIFI   = "Sci-Fi";

    // Background colors per theme
    private static int getBgColor(String theme) {
        switch (theme) {
            case HORROR:  return Color.parseColor("#2d0a0a"); // dark red
            case SCIFI:   return Color.parseColor("#022c22"); // dark green
            default:      return Color.parseColor("#0f172a"); // dark navy (Mystery)
        }
    }

    // Status bar / action bar color per theme
    private static int getBarColor(String theme) {
        switch (theme) {
            case HORROR:  return Color.parseColor("#7f1d1d");
            case SCIFI:   return Color.parseColor("#064e3b");
            default:      return Color.parseColor("#1e3a5f");
        }
    }

    // Accent color (buttons, progress bar) per theme
    public static int getAccentColor(String theme) {
        switch (theme) {
            case HORROR:  return Color.parseColor("#ef4444");
            case SCIFI:   return Color.parseColor("#10b981");
            default:      return Color.parseColor("#3b82f6");
        }
    }

    // Apply theme to an Activity's root view
    public static void apply(Activity activity, String theme) {
        // Set root background
        View root = activity.getWindow().getDecorView()
                           .findViewById(android.R.id.content);
        if (root != null) root.setBackgroundColor(getBgColor(theme));

        // Set status bar color (API 21+)
        Window window = activity.getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(getBarColor(theme));
    }
}
