package com.example.smartpill;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

public class PendingIntentHelper {

    public static void cancelMissedDose(Context context, String med) {
        Intent intent = new Intent(context, MissedDoseReceiver.class);
        PendingIntent pi = PendingIntent.getBroadcast(
                context,
                med.hashCode() + 1000,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (am != null) am.cancel(pi);
    }
}