package com.example.expensetracker;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Simple sign-in screen displayed after Logout so users can re-enter SpendWise.
 */
public class LoginActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        EditText etEmail = findViewById(R.id.etLoginEmail);
        EditText etPassword = findViewById(R.id.etLoginPassword);
        Button btnSignIn = findViewById(R.id.btnSignIn);

        etEmail.setText(SpendWisePrefs.getUserEmail(this));

        btnSignIn.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (TextUtils.isEmpty(email)) {
                etEmail.setError("Please enter your email");
                return;
            }
            if (TextUtils.isEmpty(password)) {
                etPassword.setError("Please enter a password");
                return;
            }

            SpendWisePrefs.setUserEmail(this, email);
            SpendWisePrefs.setLoggedIn(this, true);
            Toast.makeText(this, "Welcome to SpendWise!", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, MainActivity.class));
            finish();
        });
    }
}
