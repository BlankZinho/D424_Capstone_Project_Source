package com.example.vacation_organizer.alerts;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import androidx.core.app.NotificationCompat;

import com.example.vacation_organizer.R;

public class VacationAlertReceiver extends BroadcastReceiver {

    private static final String CHANNEL_ID = "vacation_alerts";

    @Override
    public void onReceive(Context context, Intent intent) {
        String title = intent.getStringExtra("vacationTitle");
        String type = intent.getStringExtra("alertType"); // "start", "end", or "excursion"

        String message;
        if ("excursion".equals(type)) {
            message = "Your excursion \"" + title + "\" is today!";
        } else if ("start".equals(type)) {
            message = "Your trip \"" + title + "\" starts today!";
        } else if ("end".equals(type)) {
            message = "Your trip \"" + title + "\" ends today.";
        } else {
            message = "Reminder: " + title;
        }

        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        // Create channel for Android 8+
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, "Vacation Alerts", NotificationManager.IMPORTANCE_DEFAULT);
            channel.setDescription("Notifications for vacation and excursion dates");
            manager.createNotificationChannel(channel);
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle("Vacation Reminder")
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT);

        manager.notify((int) System.currentTimeMillis(), builder.build());
    }
}