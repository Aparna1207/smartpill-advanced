package com.example.smartpill;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

public class LoginActivity extends AppCompatActivity {

    EditText edtEmail, edtPassword;
    Button btnLogin, btnGoRegister;
    ImageView iconEye;

    private static final String BASE_URL = "http://192.168.16.15:3000";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        edtEmail = findViewById(R.id.edtEmail);
        edtPassword = findViewById(R.id.edtPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnGoRegister = findViewById(R.id.btnGoRegister);
        iconEye = findViewById(R.id.iconEye);

        btnLogin.setOnClickListener(v -> loginUser());

        btnGoRegister.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));

        // 👁 Show / Hide Password
        iconEye.setOnClickListener(v -> {

            if (edtPassword.getInputType() ==
                    (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD)) {

                edtPassword.setInputType(InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                iconEye.setImageResource(R.drawable.ic_eye_off);

            } else {

                edtPassword.setInputType(
                        InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                iconEye.setImageResource(R.drawable.ic_eye);
            }

            edtPassword.setSelection(edtPassword.getText().length());
        });
    }

    private void loginUser() {

        String email = edtEmail.getText().toString().trim();
        String password = edtPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        try {

            JSONObject body = new JSONObject();
            body.put("email", email);
            body.put("password", password);

            JsonObjectRequest request = new JsonObjectRequest(
                    Request.Method.POST,
                    BASE_URL + "/login",
                    body,

                    response -> {

                        try {
                            int userId = response.getJSONObject("user").getInt("id");
                            String userName = response.getJSONObject("user").getString("name");

                            SharedPreferences prefs =
                                    getSharedPreferences("MyAppPrefs", MODE_PRIVATE);

                            prefs.edit()
                                    .putInt("user_id", userId)
                                    .putString("user_name", userName)
                                    .apply();

                            Toast.makeText(this,
                                    "Login Successful ✅",
                                    Toast.LENGTH_SHORT).show();

                            startActivity(new Intent(this, DashboardActivity.class));
                            finish();

                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(this,
                                    "Parsing Error",
                                    Toast.LENGTH_SHORT).show();
                        }
                    },

                    error -> Toast.makeText(this,
                            "Login Failed ❌",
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