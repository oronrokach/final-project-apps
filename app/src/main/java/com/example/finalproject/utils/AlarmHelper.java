package com.example.finalproject.utils;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import com.example.finalproject.receivers.NotificationReceiver;

import java.util.Calendar;

public class AlarmHelper {

    // הפעל אלרם יומי בשעה מסוימת
    public static void scheduleDaily(Context context, int hour, int minute) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

        // אם לא יש Permission, חזור
        if (alarmManager == null) return;

        // צור Intent שיקרא ל-NotificationReceiver
        Intent intent = new Intent(context, NotificationReceiver.class);
        intent.setAction("com.example.finalproject.DAILY_NOTIFICATION");

        // צור PendingIntent
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                0, // ID ייחודי
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        // סדר את הזמן (לדוגמה: 8:00 בבוקר)
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(System.currentTimeMillis());
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
        calendar.set(Calendar.SECOND, 0);

        // אם הזמן כבר עבר היום, קבע ליום מחר
        if (calendar.getTimeInMillis() <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_MONTH, 1);
        }

        // הגדר אלרם שחוזר כל יום
        alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                calendar.getTimeInMillis(),
                pendingIntent
        );
    }

    // בטל את ה-Alarm
    public static void cancelDaily(Context context) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) return;

        Intent intent = new Intent(context, NotificationReceiver.class);
        intent.setAction("com.example.finalproject.DAILY_NOTIFICATION");

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        alarmManager.cancel(pendingIntent);
    }
}