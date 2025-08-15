package com.example.vacation_organizer.UI;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

import com.example.vacation_organizer.R;
import com.example.vacation_organizer.dao.UserDao;
import com.example.vacation_organizer.database.VacationDatabase;
import com.example.vacation_organizer.entities.User;

public class LoginActivity extends AppCompatActivity {

    private EditText inputUsername, inputPassword;
    private Button loginButton, registerButton;
    private UserDao userDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        inputUsername = findViewById(R.id.inputUsername);
        inputPassword = findViewById(R.id.inputPassword);
        loginButton = findViewById(R.id.buttonLogin);
        registerButton = findViewById(R.id.buttonRegister);

        userDao = VacationDatabase.getInstance(getApplicationContext()).userDao();

        loginButton.setOnClickListener(v -> {
            String username = inputUsername.getText().toString().trim();
            String password = inputPassword.getText().toString().trim();

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter both username and password", Toast.LENGTH_SHORT).show();
                return;
            }

            User user = userDao.getUserByCredentials(username, password);
            if (user == null) {
                Toast.makeText(this, "Invalid Username and/or Password", Toast.LENGTH_SHORT).show();
            } else {
                saveUserSessionSecurely(user);
                navigateToHome();
            }
        });

        registerButton.setOnClickListener(v -> {
            String username = inputUsername.getText().toString().trim();
            String password = inputPassword.getText().toString().trim();

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter both username and password", Toast.LENGTH_SHORT).show();
                return;
            }

            int count = userDao.getUserCountByUsername(username);
            if (count > 0) {
                Toast.makeText(this, "Username already exists", Toast.LENGTH_SHORT).show();
            } else {
                User newUser = new User(username, password);
                userDao.insertUser(newUser);

                // Retrieve the newly inserted user to get their ID
                User registeredUser = userDao.getUserByCredentials(username, password);
                if (registeredUser != null) {
                    saveUserSessionSecurely(registeredUser);
                    Toast.makeText(this, "User registered successfully", Toast.LENGTH_SHORT).show();
                    navigateToHome();
                } else {
                    Toast.makeText(this, "Registration failed", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void saveUserSessionSecurely(User user) {
        try {
            MasterKey masterKey = new MasterKey.Builder(this)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build();

            SharedPreferences prefs = EncryptedSharedPreferences.create(
                    this,
                    "SecureVacationPrefs",
                    masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            );

            prefs.edit()
                    .putString("logged_in_user", user.username)
                    .putInt("logged_in_user_id", user.userId)
                    .apply();

            // Debug log
            android.util.Log.d("LoginActivity", "Saved user session: " + user.username + " (ID: " + user.userId + ")");
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Failed to store login info securely", Toast.LENGTH_SHORT).show();
        }
    }

    private void navigateToHome() {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}