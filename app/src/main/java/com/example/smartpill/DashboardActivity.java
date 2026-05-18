package com.example.smartpill;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class DashboardActivity extends AppCompatActivity {

    View cardMedicine, cardAppointment, cardReport, cardChatbot, cardLogout;
    TextView txtWelcome;
    Button btnCalendar;   // ✅ declare here

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        txtWelcome = findViewById(R.id.txtWelcomeUser);
        btnCalendar = findViewById(R.id.btnCalendar);   // ✅ initialize here

        cardMedicine = findViewById(R.id.cardMedicine);
        cardAppointment = findViewById(R.id.cardAppointment);
        cardReport = findViewById(R.id.cardReport);
        cardChatbot = findViewById(R.id.cardChatbot);
        cardLogout = findViewById(R.id.cardLogout);

        SharedPreferences prefs =
                getSharedPreferences("MyAppPrefs", MODE_PRIVATE);

        String userName = prefs.getString("user_name", "User");
        txtWelcome.setText("Welcome, " + userName + " 👋");

        // Navigation
        cardMedicine.setOnClickListener(v ->
                startActivity(new Intent(this, MedicineActivity.class)));

        cardAppointment.setOnClickListener(v ->
                startActivity(new Intent(this, AppointmentActivity.class)));

        cardReport.setOnClickListener(v ->
                startActivity(new Intent(this, ReportActivity.class)));

        cardChatbot.setOnClickListener(v ->
                startActivity(new Intent(this, ChatbotActivity.class)));

        // ✅ Calendar Page Navigation
        btnCalendar.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, CalendarActivity.class);
            startActivity(intent);
        });

        // Logout
        cardLogout.setOnClickListener(v -> {
            prefs.edit().clear().apply();
            startActivity(new Intent(this, MainActivity.class));
            finish();
        });
    }
}