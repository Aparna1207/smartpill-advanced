package com.example.smartpill;

import android.annotation.SuppressLint;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.prolificinteractive.materialcalendarview.MaterialCalendarView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class CalendarActivity extends AppCompatActivity {

    private MaterialCalendarView calendarView;
    private TextView tvDaysInfo, tvUpcoming;

    private final List<Appointment> appointmentList = new ArrayList<>();
    private AppointmentAdapter adapter;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calendar);

        calendarView = findViewById(R.id.calendarView);
        tvDaysInfo = findViewById(R.id.tvDaysInfo);
        tvUpcoming = findViewById(R.id.tvUpcoming);
        RecyclerView recyclerView = findViewById(R.id.recyclerView);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AppointmentAdapter(appointmentList);
        recyclerView.setAdapter(adapter);

        calendarView.setOnDateChangedListener((widget, date, selected) -> {

            @SuppressLint("DefaultLocale")
            String selectedDate = date.getYear() + "-" +
                    String.format("%02d", date.getMonth()) + "-" +
                    String.format("%02d", date.getDay());

            long days = getDaysDifference(selectedDate);

            String message;

            if (days > 0) {
                message = days + " days to go";
            } else if (days == 0) {
                message = "Appointment is Today!";
            } else {
                message = "Date already passed";
            }

            tvDaysInfo.setText(message);
            tvUpcoming.setText(message);

            showNotification(message);

            addAppointment(selectedDate, message);
        });
    }

    // 🔹 Add Appointment to RecyclerView
    @SuppressLint("NotifyDataSetChanged")
    private void addAppointment(String date, String status) {

        appointmentList.add(
                new Appointment("Doctor Visit", date, status)
        );

        adapter.notifyDataSetChanged();
        calendarView.addDecorator(new EventDecorator(date));
    }

    // 🔹 Calculate Days Difference
    private long getDaysDifference(String dateString) {

        try {
            SimpleDateFormat sdf =
                    new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

            Date selectedDate = sdf.parse(dateString);

            Calendar today = Calendar.getInstance();
            today.set(Calendar.HOUR_OF_DAY, 0);
            today.set(Calendar.MINUTE, 0);
            today.set(Calendar.SECOND, 0);
            today.set(Calendar.MILLISECOND, 0);

            assert selectedDate != null;
            long diff = selectedDate.getTime() - today.getTimeInMillis();

            return diff / (1000 * 60 * 60 * 24);

        } catch (Exception e) {
            return 0;
        }
    }

    // 🔹 Notification
    private void showNotification(String message) {

        String channelId = "appointment_channel";

        NotificationManager manager =
                (NotificationManager) getSystemService(NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel =
                    new NotificationChannel(
                            channelId,
                            "Appointment Reminder",
                            NotificationManager.IMPORTANCE_HIGH);
            manager.createNotificationChannel(channel);
        }

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(this, channelId)
                        .setSmallIcon(R.drawable.ic_launcher_foreground)
                        .setContentTitle("Smart Pill Reminder")
                        .setContentText(message)
                        .setAutoCancel(true)
                        .setPriority(NotificationCompat.PRIORITY_HIGH);

        manager.notify(1, builder.build());
    }
}