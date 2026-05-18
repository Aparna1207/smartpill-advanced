package com.example.smartpill;

import android.annotation.SuppressLint;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

import java.util.Calendar;

public class SnoozeReceiver extends BroadcastReceiver {

    @SuppressLint("ScheduleExactAlarm")
    @Override
    public void onReceive(Context context, Intent intent) {

        String medicineName = intent.getStringExtra("medicine");

        Toast.makeText(context,
                "Snoozed for 5 minutes",
                Toast.LENGTH_SHORT).show();

        // 🔥 Add 5 minutes
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.MINUTE, 5);

        Intent newIntent =
                new Intent(context, MedicineReminderReceiver.class);
        newIntent.putExtra("medicine", medicineName);

        assert medicineName != null;
        PendingIntent pi =
                PendingIntent.getBroadcast(
                        context,
                        medicineName.hashCode(),
                        newIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
                );

        AlarmManager am =
                (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

        if (am != null) {
            am.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    cal.getTimeInMillis(),
                    pi
            );
        }
    }
}