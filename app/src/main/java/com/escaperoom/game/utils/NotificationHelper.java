package com.escaperoom.game.utils;

// NotificationHelper.java
// Sends notifications using NotificationCompat + PendingIntent.
// Used for: level unlock alerts, game win celebration.

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

public class NotificationHelper {

    private static final String CHANNEL_ID = "escape_room_channel";

    public NotificationHelper(Context ctx) {
        createChannel(ctx);
    }

    // Create notification channel (required Android 8+)
    private void createChannel(Context ctx) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel ch = new NotificationChannel(
                CHANNEL_ID, "Escape Room Alerts",
                NotificationManager.IMPORTANCE_HIGH);
            ch.setDescription("Level unlock and win notifications");
            NotificationManager nm = ctx.getSystemService(NotificationManager.class);
            if (nm != null) nm.createNotificationChannel(ch);
        }
    }

    // Send level unlock notification with PendingIntent
    public void sendLevelUnlocked(Context ctx, int level, Class<?> targetActivity) {
        Intent intent = new Intent(ctx, targetActivity);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M)
            flags |= PendingIntent.FLAG_IMMUTABLE;

        PendingIntent pi = PendingIntent.getActivity(ctx, level, intent, flags);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(ctx, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_lock)
            .setContentTitle("Level " + level + " Unlocked!")
            .setContentText("Well done! Enter the next room.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pi);

        sendNotif(ctx, level, builder);
    }

    // Send win notification
    public void sendWinNotification(Context ctx, String playerName, int score) {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(ctx, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.btn_star)
            .setContentTitle("YOU ESCAPED! Congratulations!")
            .setContentText(playerName + " scored " + score + " pts. Mission complete!")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true);

        sendNotif(ctx, 999, builder);
    }

    private void sendNotif(Context ctx, int id, NotificationCompat.Builder builder) {
        NotificationManagerCompat nm = NotificationManagerCompat.from(ctx);
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ActivityCompat.checkSelfPermission(ctx,
                android.Manifest.permission.POST_NOTIFICATIONS)
                    == PackageManager.PERMISSION_GRANTED) {
            nm.notify(id, builder.build());
        }
    }
}
