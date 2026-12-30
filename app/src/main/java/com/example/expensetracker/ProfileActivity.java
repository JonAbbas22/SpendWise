package com.example.expensetracker;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;

/**
 * Profile screen displaying and updating SpendWise user information.
 */
public class ProfileActivity extends AppCompatActivity {

    private TextView tvHeaderName;
    private TextView tvHeaderEmail;
    private EditText etName;
    private EditText etEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        tvHeaderName = findViewById(R.id.tvProfileHeaderName);
        tvHeaderEmail = findViewById(R.id.tvProfileHeaderEmail);
        etName = findViewById(R.id.etProfileName);
        etEmail = findViewById(R.id.etProfileEmail);
        Button btnSave = findViewById(R.id.btnSaveProfile);

        loadProfile();
        btnSave.setOnClickListener(v -> saveProfile());
    }

    private void loadProfile() {
        String name = SpendWisePrefs.getUserName(this);
        String email = SpendWisePrefs.getUserEmail(this);
        tvHeaderName.setText(name);
        tvHeaderEmail.setText(email);
        etName.setText(name);
        etEmail.setText(email);
    }

    private void saveProfile() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            etName.setError("Name cannot be empty");
            return;
        }
        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Email cannot be empty");
            return;
        }

        SpendWisePrefs.setUserName(this, name);
        SpendWisePrefs.setUserEmail(this, email);
        loadProfile();
        Toast.makeText(this, "Profile updated successfully", Toast.LENGTH_SHORT).show();
    }
}
