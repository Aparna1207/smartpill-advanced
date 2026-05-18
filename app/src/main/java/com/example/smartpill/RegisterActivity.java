package com.example.smartpill;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONObject;

public class RegisterActivity extends AppCompatActivity {

    EditText edtName, edtAge, edtEmail, edtPassword, edtCaretaker;
    Button btnRegister;
    ImageView iconEye;

    boolean isPasswordVisible = false;

    private static final String BASE_URL = "http://192.168.16.15:3000";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        edtName = findViewById(R.id.edtName);
        edtAge = findViewById(R.id.edtAge);
        edtEmail = findViewById(R.id.edtEmail);
        edtPassword = findViewById(R.id.edtPassword);
        edtCaretaker = findViewById(R.id.edtCaretaker);
        btnRegister = findViewById(R.id.btnRegister);
        iconEye = findViewById(R.id.iconEye);

        // 👁 Show / Hide Password
        iconEye.setOnClickListener(v -> {
            if (isPasswordVisible) {
                edtPassword.setTransformationMethod(
                        PasswordTransformationMethod.getInstance());
                iconEye.setImageResource(R.drawable.ic_eye);
                isPasswordVisible = false;
            } else {
                edtPassword.setTransformationMethod(
                        HideReturnsTransformationMethod.getInstance());
                iconEye.setImageResource(R.drawable.ic_eye_off);
                isPasswordVisible = true;
            }
            edtPassword.setSelection(edtPassword.getText().length());
        });

        btnRegister.setOnClickListener(v -> registerUser());
    }

    private void registerUser() {

        String name = edtName.getText().toString().trim();
        String age = edtAge.getText().toString().trim();
        String email = edtEmail.getText().toString().trim();
        String password = edtPassword.getText().toString().trim();
        String caretaker = edtCaretaker.getText().toString().trim();

        if (name.isEmpty() || age.isEmpty() || email.isEmpty()
                || password.isEmpty() || caretaker.isEmpty()) {
            Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Invalid Email", Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < 4) {
            Toast.makeText(this, "Password must be 4+ characters", Toast.LENGTH_SHORT).show();
            return;
        }

        try {

            JSONObject jsonBody = new JSONObject();
            jsonBody.put("name", name);
            jsonBody.put("age", age);
            jsonBody.put("email", email);
            jsonBody.put("password", password);
            jsonBody.put("caretaker_number", caretaker);

            JsonObjectRequest request = new JsonObjectRequest(
                    Request.Method.POST,
                    BASE_URL + "/register",
                    jsonBody,

                    response -> {

                        // After register → automatically login user locally
                        SharedPreferences prefs =
                                getSharedPreferences("MyAppPrefs", MODE_PRIVATE);

                        prefs.edit()
                                .putInt("user_id", 1)  // Temporary session
                                .putString("user_name", name)
                                .apply();

                        Toast.makeText(this,
                                "Registered Successfully ✅",
                                Toast.LENGTH_LONG).show();

                        startActivity(new Intent(this, DashboardActivity.class));
                        finish();
                    },

                    error -> Toast.makeText(this,
                            "Register Failed ❌",
                            Toast.LENGTH_LONG).show()
            );

            RequestQueue queue = Volley.newRequestQueue(this);
            queue.add(request);

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Unexpected Error", Toast.LENGTH_SHORT).show();
        }
    }
}