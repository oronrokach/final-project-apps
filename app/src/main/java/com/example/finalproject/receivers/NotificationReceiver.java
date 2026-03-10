package com.example.finalproject.receivers;

import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import androidx.core.app.NotificationCompat;

import com.example.finalproject.R;
import com.example.finalproject.controllers.HomePage;

public class NotificationReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        // אנחנו בתוך ה-BroadcastReceiver - אנחנו יכולים לשדר הודעה למשתמש

        // צור Notification
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, "DailyRecipeChannel")
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle("🍽️ מתכון היום!")
                .setContentText("יש לך מתכון חדש מחכה! לחץ כדי לראות")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        // הוסף onClick - כשלוחצים על ההודעה, תיפתח ה-HomePage
        Intent homeIntent = new Intent(context, HomePage.class);
        android.app.PendingIntent pendingIntent = android.app.PendingIntent.getActivity(
                context,
                0,
                homeIntent,
                android.app.PendingIntent.FLAG_UPDATE_CURRENT | android.app.PendingIntent.FLAG_IMMUTABLE
        );
        builder.setContentIntent(pendingIntent);

        // שלח את ההודעה
        NotificationManager notificationManager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        notificationManager.notify(1, builder.build());
    }
}