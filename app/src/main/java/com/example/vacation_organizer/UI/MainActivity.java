package com.example.vacation_organizer.UI;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKeys;

import com.example.vacation_organizer.R;
import com.example.vacation_organizer.viewmodel.VacationViewModel;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.Calendar;

public class MainActivity extends AppCompatActivity {

    private Button viewVacationsButton;
    private Button createVacationButton;
    private Button generateReportButton;
    private Button logoutButton;

    private VacationViewModel vacationViewModel;
    private int currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        viewVacationsButton = findViewById(R.id.view_vacations_button);
        createVacationButton = findViewById(R.id.create_vacation_button);
        generateReportButton = findViewById(R.id.generate_report_button);
        logoutButton = findViewById(R.id.buttonLogout);

        String username = loadLoggedInUsername();
        currentUserId = loadLoggedInUserId();

        if (username == null || currentUserId == -1) {
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            return;
        }

        vacationViewModel = new ViewModelProvider(this).get(VacationViewModel.class);
        vacationViewModel.setUsername(username);
        vacationViewModel.setUserId(currentUserId);

        viewVacationsButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, VacationList.class);
            intent.putExtra("userId", currentUserId);
            startActivity(intent);
        });

        createVacationButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, VacationDetails.class);
            intent.putExtra("vacationId", -1);
            intent.putExtra("userId", currentUserId);
            startActivity(intent);
        });

        generateReportButton.setOnClickListener(v -> showMonthYearPicker());

        logoutButton.setOnClickListener(v -> showLogoutConfirmation());
    }

    private String loadLoggedInUsername() {
        try {
            String masterKeyAlias = MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC);
            SharedPreferences securePrefs = EncryptedSharedPreferences.create(
                    "SecureVacationPrefs",
                    masterKeyAlias,
                    this,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            );
            return securePrefs.getString("logged_in_user", null);
        } catch (GeneralSecurityException | IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    private int loadLoggedInUserId() {
        try {
            String masterKeyAlias = MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC);
            SharedPreferences securePrefs = EncryptedSharedPreferences.create(
                    "SecureVacationPrefs",
                    masterKeyAlias,
                    this,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            );
            return securePrefs.getInt("logged_in_user_id", -1);
        } catch (GeneralSecurityException | IOException e) {
            e.printStackTrace();
            return -1;
        }
    }

    private void showMonthYearPicker() {
        final Calendar calendar = Calendar.getInstance();
        int currentYear = calendar.get(Calendar.YEAR);
        int currentMonth = calendar.get(Calendar.MONTH);

        View dialogView = getLayoutInflater().inflate(R.layout.month_year_picker, null);

        android.widget.NumberPicker monthPicker = dialogView.findViewById(R.id.month_picker);
        android.widget.NumberPicker yearPicker = dialogView.findViewById(R.id.year_picker);

        monthPicker.setMinValue(1);
        monthPicker.setMaxValue(12);
        monthPicker.setValue(currentMonth + 1);
        monthPicker.setDisplayedValues(new String[]{
                "Jan", "Feb", "Mar", "Apr", "May", "Jun",
                "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
        });

        yearPicker.setMinValue(currentYear - 10);
        yearPicker.setMaxValue(currentYear + 10);
        yearPicker.setValue(currentYear);

        new android.app.AlertDialog.Builder(this)
                .setTitle("Select Month and Year")
                .setView(dialogView)
                .setPositiveButton("OK", (dialog, which) -> {
                    String selectedMonth = String.format("%02d", monthPicker.getValue());
                    String selectedYear = String.valueOf(yearPicker.getValue());

                    Intent intent = new Intent(MainActivity.this, VacationReport.class);
                    intent.putExtra("month", selectedMonth);
                    intent.putExtra("year", selectedYear);
                    intent.putExtra("userId", currentUserId);
                    startActivity(intent);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showLogoutConfirmation() {
        new android.app.AlertDialog.Builder(this)
                .setTitle("Confirm Logout")
                .setMessage("Are you sure you want to log out?")
                .setPositiveButton("Logout", (dialog, which) -> performLogout())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void performLogout() {
        try {
            String masterKeyAlias = MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC);
            SharedPreferences securePrefs = EncryptedSharedPreferences.create(
                    "SecureVacationPrefs",
                    masterKeyAlias,
                    this,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            );

            securePrefs.edit().clear().apply();

            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();

        } catch (GeneralSecurityException | IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Logout failed", Toast.LENGTH_SHORT).show();
        }
    }
}