package com.example.vacation_organizer.UI;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKeys;

import com.example.vacation_organizer.R;
import com.example.vacation_organizer.alerts.VacationAlertReceiver;
import com.example.vacation_organizer.dao.ExcursionDao;
import com.example.vacation_organizer.dao.VacationDao;
import com.example.vacation_organizer.database.VacationDatabase;
import com.example.vacation_organizer.entities.Excursion;
import com.example.vacation_organizer.entities.Vacation;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class ExcursionDetails extends AppCompatActivity {

    private EditText inputTitle, inputDate;
    private View editBtn, saveBtn, deleteBtn, cancelBtn;
    private CheckBox notifyExcursionCheckbox;
    private ExcursionDao excursionDao;
    private VacationDao vacationDao;
    private Excursion excursion;
    private int excursionId, vacationId;
    private boolean isCreateMode = false;
    private SimpleDateFormat sdf = new SimpleDateFormat("MM-dd-yyyy", Locale.US);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_excursion_details);

        excursionDao = VacationDatabase.getInstance(getApplicationContext()).excursionDao();
        vacationDao = VacationDatabase.getInstance(getApplicationContext()).vacationDao();

        excursionId = getIntent().getIntExtra("excursionId", -1);
        vacationId = getIntent().getIntExtra("vacationId", -1);

        int userId = getIntent().getIntExtra("userId", -1);
        if (userId == -1) {
            try {
                SharedPreferences prefs = EncryptedSharedPreferences.create(
                        "secure_prefs",
                        MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC),
                        getApplicationContext(),
                        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
                );
                userId = prefs.getInt("userId", -1);
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(this, "Failed to retrieve user ID", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
        }

        if (userId == -1 || vacationId == -1) {
            Toast.makeText(this, "Missing user or vacation info", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        inputTitle = findViewById(R.id.inputExcursionTitle);
        inputDate = findViewById(R.id.inputExcursionDate);
        notifyExcursionCheckbox = findViewById(R.id.checkbox_notify_excursion);

        editBtn = findViewById(R.id.btnEdit);
        saveBtn = findViewById(R.id.btnSave);
        cancelBtn = findViewById(R.id.btnCancel);
        deleteBtn = findViewById(R.id.btnDelete);

        if (excursionId != -1) {
            excursion = excursionDao.getExcursionById(excursionId);
            if (excursion != null) {
                inputTitle.setText(excursion.title);
                inputDate.setText(excursion.excursionDate);
                inputTitle.setEnabled(false);
                inputDate.setEnabled(false);
                notifyExcursionCheckbox.setChecked(excursion.notifyOnExcursionDate);
            }
        } else {
            isCreateMode = true;
            excursion = new Excursion();
            inputTitle.setEnabled(true);
            inputDate.setEnabled(true);
            deleteBtn.setVisibility(View.GONE);
            notifyExcursionCheckbox.setChecked(false);
        }

        editBtn.setOnClickListener(v -> {
            inputTitle.setEnabled(true);
            inputDate.setEnabled(true);
        });

        int finalUserId = userId;
        int finalUserId1 = userId;
        saveBtn.setOnClickListener(v -> {
            String title = inputTitle.getText().toString().trim();
            String dateStr = inputDate.getText().toString().trim();
            excursion.notifyOnExcursionDate = notifyExcursionCheckbox.isChecked();

            if (title.isEmpty()) {
                Toast.makeText(this, "Please enter a title", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!isValidDateFormat(dateStr)) {
                Toast.makeText(this, "Enter a valid date in MM-DD-YYYY format", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!isCreateMode && excursion.userId != 0) {
                vacationId = excursion.userId;
            }

            Vacation vacation = vacationDao.getVacationByIdForUser(vacationId, finalUserId);

            if (vacation == null) {
                Toast.makeText(this, "Vacation is null — cannot validate date", Toast.LENGTH_SHORT).show();
                Log.e("ExcursionDebug", "Vacation is null for ID: " + vacationId);
                return;
            }

            if (!isDateWithinVacation(dateStr, vacation.startDate, vacation.endDate)) {
                Toast.makeText(this, "Date must be within vacation range", Toast.LENGTH_SHORT).show();
                return;
            }

            excursion.title = title;
            excursion.excursionDate = dateStr;

            if (isCreateMode) {
                excursion.userId = finalUserId1;
                excursion.vacationId = vacationId;

                excursionDao.insertExcursion(excursion);
                if (excursion.notifyOnExcursionDate) {
                    scheduleExcursionAlert(dateStr, title, excursion.excursionId);
                }
                Toast.makeText(this, "Excursion added", Toast.LENGTH_SHORT).show();
            } else {
                excursionDao.updateExcursion(excursion);
                if (excursion.notifyOnExcursionDate) {
                    scheduleExcursionAlert(dateStr, title, excursion.excursionId);
                } else {
                    cancelExcursionAlert(excursion.excursionId);
                }
                Toast.makeText(this, "Excursion updated", Toast.LENGTH_SHORT).show();
            }

            finish();
        });

        if (isCreateMode) {
            cancelBtn.setVisibility(View.VISIBLE);
            cancelBtn.setOnClickListener(v -> {
                Toast.makeText(this, "Excursion creation canceled", Toast.LENGTH_SHORT).show();
                finish();
            });
        }

        deleteBtn.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Delete Excursion?")
                    .setMessage("Are you sure you want to delete this excursion?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        cancelExcursionAlert(excursion.excursionId);
                        excursionDao.deleteExcursion(excursion);
                        Toast.makeText(this, "Excursion deleted", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    private boolean isValidDateFormat(String dateStr) {
        if (dateStr == null || !dateStr.matches("\\d{2}-\\d{2}-\\d{4}")) return false;
        try {
            sdf.setLenient(false);
            Date date = sdf.parse(dateStr);
            String reformatted = sdf.format(date);
            return dateStr.equals(reformatted);
        } catch (ParseException e) {
            return false;
        }
    }

    private boolean isDateWithinVacation(String excursionDateStr, String vacationStartStr, String vacationEndStr) {
        try {
            sdf.setLenient(false);
            Date excursionDate = sdf.parse(excursionDateStr);
            Date startDate = sdf.parse(vacationStartStr);
            Date endDate = sdf.parse(vacationEndStr);
            return !excursionDate.before(startDate) && !excursionDate.after(endDate);
        } catch (ParseException e) {
            return false;
        }
    }

    private void scheduleExcursionAlert(String dateStr, String title, int excursionId) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd-yyyy");
        try {
            LocalDate date = LocalDate.parse(dateStr, formatter);
            Calendar calendar = Calendar.getInstance();
            calendar.set(date.getYear(), date.getMonthValue() - 1, date.getDayOfMonth(), 9, 0);

            Intent intent = new Intent(this, VacationAlertReceiver.class);
            intent.putExtra("alertType", "excursion");
            intent.putExtra("vacationTitle", title);

            PendingIntent pendingIntent = PendingIntent.getBroadcast(
                    this,
                    excursionId,
                    intent,
                    PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_CANCEL_CURRENT
            );

            AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExact(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
                }
            } else {
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
            }

        } catch (DateTimeParseException e) {
            e.printStackTrace();
            Toast.makeText(this, "Invalid date format for alert", Toast.LENGTH_SHORT).show();
        }
    }

    private void cancelExcursionAlert(int excursionId) {
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(this, VacationAlertReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this,
                excursionId,
                intent,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_NO_CREATE
        );
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent);
        }
    }
}