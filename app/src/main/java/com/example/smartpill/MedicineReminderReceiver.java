package com.example.smartpill;

import android.app.*;
import android.content.*;
import android.os.*;
import android.speech.tts.TextToSpeech;
import androidx.core.app.NotificationCompat;
import java.util.Locale;

public class MedicineReminderReceiver extends BroadcastReceiver {

    static TextToSpeech tts;
    static boolean stopAlert = false;

    @Override
    public void onReceive(Context context, Intent intent) {

        String medicine = intent.getStringExtra("medicine");

        stopAlert = false;

        // reset taken status
        context.getSharedPreferences("MED_STATUS", Context.MODE_PRIVATE)
                .edit()
                .putBoolean(medicine,false)
                .apply();

        // start alert loop
        startRepeatingAlert(context, medicine);

        // ========= BUTTON ACTIONS =========

        Intent takenIntent = new Intent(context, TakenReceiver.class);
        takenIntent.putExtra("medicine", medicine);

        assert medicine != null;
        PendingIntent takenPI = PendingIntent.getBroadcast(
                context,
                medicine.hashCode(),
                takenIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        Intent snoozeIntent = new Intent(context, SnoozeReceiver.class);
        snoozeIntent.putExtra("medicine", medicine);

        PendingIntent snoozePI = PendingIntent.getBroadcast(
                context,
                medicine.hashCode()+1,
                snoozeIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        // ========= NOTIFICATION =========

        String channelId = "med_channel";

        NotificationManager nm =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel ch = new NotificationChannel(
                    channelId,
                    "Medicine Reminder",
                    NotificationManager.IMPORTANCE_HIGH
            );
            ch.enableVibration(true);
            nm.createNotificationChannel(ch);
        }

        Notification notification = new NotificationCompat.Builder(context, channelId)
                .setContentTitle("Medicine Reminder")
                .setContentText("Time to take " + medicine)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .addAction(0,"TAKEN",takenPI)
                .addAction(0,"SNOOZE",snoozePI)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .build();

        nm.notify(medicine.hashCode(), notification);
    }


    // ================= ALERT LOOP =================

    private void startRepeatingAlert(Context context, String medicine){

        Handler handler = new Handler(Looper.getMainLooper());

        final int[] count = {0};

        Runnable alertRunnable = new Runnable() {
            @Override
            public void run() {

                if(stopAlert) return;

                if(count[0] >= 3){
                    stopReminder();
                    return;
                }

                count[0]++;

                // ---------- TTS ----------
                tts = new TextToSpeech(context, status -> {
                    if(status == TextToSpeech.SUCCESS){
                        tts.setLanguage(Locale.US);
                        tts.setSpeechRate(0.9f);
                        tts.speak("Reminder. Time to take " + medicine,
                                TextToSpeech.QUEUE_FLUSH,
                                null,
                                null);
                    }
                });

                // ---------- VIBRATION ----------
                Vibrator v = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);

                if(v!=null){
                    if(Build.VERSION.SDK_INT >= 26)
                        v.vibrate(VibrationEffect.createOneShot(
                                1500,
                                VibrationEffect.DEFAULT_AMPLITUDE));
                    else
                        v.vibrate(1500);
                }

                handler.postDelayed(this,7000);
            }
        };

        handler.post(alertRunnable);
    }


    // ================= STOP ALERT =================

    public static void stopReminder(){

        stopAlert = true;

        if(tts!=null){
            tts.stop();
            tts.shutdown();
            tts = null;
        }
    }
}


