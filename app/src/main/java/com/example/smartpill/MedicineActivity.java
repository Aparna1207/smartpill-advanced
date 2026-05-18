package com.example.smartpill;

import android.annotation.SuppressLint;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class MedicineActivity extends AppCompatActivity {

    EditText edtMedicineName, edtQuantity, edtTime;
    Spinner spinnerDose;
    Button btnAddMedicine;
    LinearLayout medicineContainer;

    int selectedHour, selectedMinute;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_medicine);

        edtMedicineName = findViewById(R.id.edtMedicineName);
        edtQuantity = findViewById(R.id.edtQuantity);
        edtTime = findViewById(R.id.edtTime);
        spinnerDose = findViewById(R.id.spinnerDose);
        btnAddMedicine = findViewById(R.id.btnAddMedicine);
        medicineContainer = findViewById(R.id.medicineContainer);

        edtTime.setOnClickListener(v -> openTimePicker());
        btnAddMedicine.setOnClickListener(v -> addMedicine());
    }

    // ---------------- TIME PICKER ----------------
    private void openTimePicker() {

        Calendar calendar = Calendar.getInstance();

        TimePickerDialog dialog = new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {

                    selectedHour = hourOfDay;
                    selectedMinute = minute;

                    @SuppressLint("DefaultLocale") String time = String.format("%02d:%02d", hourOfDay, minute);
                    edtTime.setText(time);
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                true
        );

        dialog.show();
    }

    // ---------------- ADD MEDICINE ----------------
    private void addMedicine() {

        String name = edtMedicineName.getText().toString().trim();
        String quantity = edtQuantity.getText().toString().trim();
        String doseTime = spinnerDose.getSelectedItem().toString();
        String alarmTime = edtTime.getText().toString().trim();

        if (name.isEmpty() || quantity.isEmpty() || alarmTime.isEmpty()) {
            Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        SharedPreferences prefs = getSharedPreferences("MyAppPrefs", MODE_PRIVATE);
        int userId = prefs.getInt("user_id", -1);

        if (userId == -1) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        String url = Constants.getBaseUrl(false) + "/medicine";

        StringRequest request = new StringRequest(Request.Method.POST,
                url,
                response -> {

                    Toast.makeText(this,
                            "Medicine Added Successfully",
                            Toast.LENGTH_SHORT).show();

                    scheduleMedicineAlarm(name);
                    scheduleMissedDoseSMS(name);

                    addMedicineToLayout(name, doseTime, alarmTime);
                    clearFields();
                },
                error -> Toast.makeText(this,
                        "Server Error",
                        Toast.LENGTH_LONG).show()
        ) {
            @Override
            protected Map<String, String> getParams() {

                Map<String, String> params = new HashMap<>();
                params.put("user_id", String.valueOf(userId));
                params.put("name", name);
                params.put("dose_time", doseTime);
                params.put("quantity", quantity);
                params.put("alarm_time", alarmTime);

                return params;
            }
        };

        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(request);
    }

    // ---------------- SHOW MEDICINE IN PINK SECTION ----------------
    @SuppressLint("SetTextI18n")
    private void addMedicineToLayout(String name, String doseTime, String time) {

        LinearLayout card = getLinearLayout();

        TextView tvName = new TextView(this);
        tvName.setText("Medicine: " + name);
        tvName.setTextSize(16);

        TextView tvDose = new TextView(this);
        tvDose.setText("Dose: " + doseTime);

        TextView tvTime = new TextView(this);
        tvTime.setText("Time: " + time);

        card.addView(tvName);
        card.addView(tvDose);
        card.addView(tvTime);

        medicineContainer.addView(card);
    }

    @NonNull
    private LinearLayout getLinearLayout() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(25, 25, 25, 25);
        card.setBackgroundResource(R.drawable.bg_white_rounded);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);

        params.setMargins(0, 0, 0, 20);
        card.setLayoutParams(params);
        return card;
    }

    // ---------------- SCHEDULE ALARM ----------------
    @SuppressLint("ScheduleExactAlarm")
    private void scheduleMedicineAlarm(String med) {

        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, selectedHour);
        cal.set(Calendar.MINUTE, selectedMinute);
        cal.set(Calendar.SECOND, 0);

        long triggerTime = cal.getTimeInMillis();

        Intent intent = new Intent(this, MedicineReminderReceiver.class);
        intent.putExtra("medicine", med);

        PendingIntent pi = PendingIntent.getBroadcast(
                this,
                med.hashCode(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        AlarmManager am = (AlarmManager) getSystemService(ALARM_SERVICE);

        if (am != null) {
            am.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerTime,
                    pi);
        }
    }

    // ---------------- MISSED DOSE SMS ----------------
    @SuppressLint("ScheduleExactAlarm")
    private void scheduleMissedDoseSMS(String med) {

        Intent missedIntent = new Intent(this, MissedDoseReceiver.class);
        missedIntent.putExtra("medicine", med);

        PendingIntent pi = PendingIntent.getBroadcast(
                this,
                med.hashCode() + 1000,
                missedIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        AlarmManager am = (AlarmManager) getSystemService(ALARM_SERVICE);

        long triggerTime = System.currentTimeMillis() + (60 * 1000);

        if (am != null) {
            am.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerTime,
                    pi);
        }
    }

    // ---------------- CLEAR FIELDS ----------------
    private void clearFields() {
        edtMedicineName.setText("");
        edtQuantity.setText("");
        edtTime.setText("");
    }
}