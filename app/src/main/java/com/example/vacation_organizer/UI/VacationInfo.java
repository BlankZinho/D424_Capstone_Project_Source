package com.example.vacation_organizer.UI;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

import com.example.vacation_organizer.R;
import com.example.vacation_organizer.alerts.VacationAlertReceiver;
import com.example.vacation_organizer.database.VacationDatabase;
import com.example.vacation_organizer.entities.Excursion;
import com.example.vacation_organizer.entities.Vacation;
import com.example.vacation_organizer.dao.VacationDao;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Calendar;
import java.util.List;
import java.util.Objects;

public class VacationInfo extends AppCompatActivity {

    private TextView titleView, destinationView, hotelView, startView, endView, excursionView;
    private Button editButton;
    private CheckBox notifyStartCheckbox, notifyEndCheckbox;
    private VacationDao vacationDao;
    private int vacationId;
    private int userId;
    private Vacation vacation;
    private static final String CHANNEL_ID = "vacation_notifications";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vacation_info);
        createNotificationChannel();

        titleView = findViewById(R.id.vacationTitle);
        destinationView = findViewById(R.id.vacationDestination);
        hotelView = findViewById(R.id.vacationHotel);
        startView = findViewById(R.id.vacationStart);
        endView = findViewById(R.id.vacationEnd);
        excursionView = findViewById(R.id.excursionList);
        notifyStartCheckbox = findViewById(R.id.checkbox_notify_start);
        notifyEndCheckbox = findViewById(R.id.checkbox_notify_end);
        editButton = findViewById(R.id.buttonEditVacation);

        vacationId = getIntent().getIntExtra("vacationId", -1);
        vacationDao = VacationDatabase.getInstance(getApplicationContext()).vacationDao();

        userId = getIntent().getIntExtra("userId", -1);
        if (userId == -1) {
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

                userId = prefs.getInt("userId", -1);
            } catch (GeneralSecurityException | IOException e) {
                e.printStackTrace();
                Toast.makeText(this, "Secure preferences failed", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
        }

        if (userId == -1 || vacationId == -1) {
            Toast.makeText(this, "Missing user or vacation info", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        vacationDao.getVacationWithExcursionsByIdForUser(vacationId, userId).observe(this, data -> {
            if (data != null) {
                vacation = data.vacation;
                titleView.setText(vacation.title);
                destinationView.setText("Destination: " + vacation.destination);
                hotelView.setText("Hotel: " + vacation.hotel);
                startView.setText("Start Date: " + vacation.startDate);
                endView.setText("End Date: " + vacation.endDate);

                notifyStartCheckbox.setChecked(vacation.notifyOnStartDate);
                notifyEndCheckbox.setChecked(vacation.notifyOnEndDate);

                List<Excursion> excursions = data.excursions;
                if (excursions != null && !excursions.isEmpty()) {
                    StringBuilder formatted = new StringBuilder();
                    for (Excursion e : excursions) {
                        formatted.append("• ").append(e.title).append("\n");
                    }
                    excursionView.setText(formatted.toString().trim());
                } else {
                    excursionView.setText("No excursions added");
                }
            }
        });

        notifyStartCheckbox.setOnCheckedChangeListener((btn, isChecked) -> {
            if (vacation != null) {
                vacation.notifyOnStartDate = isChecked;
                vacationDao.updateVacation(vacation);
                handleAlarmForDate(vacation.startDate, isChecked, "start");
            }
        });

        notifyEndCheckbox.setOnCheckedChangeListener((btn, isChecked) -> {
            if (vacation != null) {
                vacation.notifyOnEndDate = isChecked;
                vacationDao.updateVacation(vacation);
                handleAlarmForDate(vacation.endDate, isChecked, "end");
            }
        });

        Button viewExcursionsBtn = findViewById(R.id.btnViewExcursions);
        viewExcursionsBtn.setOnClickListener(v -> {
            Intent intent = new Intent(VacationInfo.this, ExcursionList.class);
            intent.putExtra("vacationId", vacationId);
            intent.putExtra("userId", userId);
            startActivity(intent);
        });

        editButton.setOnClickListener(v -> {
            Intent intent = new Intent(VacationInfo.this, VacationDetails.class);
            intent.putExtra("vacationId", vacationId);
            intent.putExtra("userId", userId);
            startActivity(intent);
        });

        Button backButton = findViewById(R.id.buttonBackToList);
        backButton.setOnClickListener(v -> {
            Intent intent = new Intent(VacationInfo.this, VacationList.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        });
    }

    private void handleAlarmForDate(String dateStr, boolean shouldSchedule, String typeTag) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd-yyyy");
        try {
            LocalDate date = LocalDate.parse(dateStr, formatter);
            Calendar calendar = Calendar.getInstance();
            calendar.set(date.getYear(), date.getMonthValue() - 1, date.getDayOfMonth(), 9, 0);

            Intent intent = new Intent(this, VacationAlertReceiver.class);
            intent.putExtra("alertType", typeTag);
            intent.putExtra("vacationTitle", vacation.title);

            int requestCode = Objects.hash(typeTag, vacation.title, userId);

            PendingIntent pendingIntent = PendingIntent.getBroadcast(
                    this,
                    requestCode,
                    intent,
                    PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_CANCEL_CURRENT
            );

            AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);

            if (shouldSchedule) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                        !alarmManager.canScheduleExactAlarms()) {
                    return;
                }
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
            } else {
                alarmManager.cancel(pendingIntent);
            }

        } catch (DateTimeParseException e) {
            e.printStackTrace();
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Vacation Alerts";
            String description = "Notifications for vacation start/end dates";
            int importance = NotificationManager.IMPORTANCE_DEFAULT;
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);
            NotificationManager nm = getSystemService(NotificationManager.class);
            nm.createNotificationChannel(channel);
        }
    }
}