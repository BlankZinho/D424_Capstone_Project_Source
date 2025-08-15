package com.example.vacation_organizer.UI;

import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

import com.example.vacation_organizer.R;
import com.example.vacation_organizer.dao.ExcursionDao;
import com.example.vacation_organizer.database.VacationDatabase;
import com.example.vacation_organizer.entities.*;
import com.example.vacation_organizer.alerts.VacationAlertReceiver;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.time.LocalDate;
import java.time.format.*;
import java.util.*;

public class VacationDetails extends AppCompatActivity {

    private TextView textTitle, textHotel, textDestination, textStartDate, textEndDate;
    private EditText inputTitle, inputHotel, inputDestination, inputStartDate, inputEndDate, excursionInput, excursionDateInput;
    private ImageButton editTitleBtn, editHotelBtn, editDestinationBtn, editStartDateBtn, editEndDateBtn;
    private Button saveBtn, deleteBtn, emailBtn, clipboardBtn, smsBtn;
    private Button editExcursionsBtn, saveExcursionChangesBtn;
    private LinearLayout excursionContainer;
    private ImageButton addExcursionBtn;

    private List<Excursion> stagedExcursions = new ArrayList<>();
    private List<Excursion> loadedExcursions = new ArrayList<>();
    private List<Excursion> excursionsMarkedForDeletion = new ArrayList<>();

    private VacationDatabase db;
    private Vacation existingVacation;
    private int currentUserId;
    private String username;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vacation_details);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 101);
        }

        SharedPreferences prefs = null;

        try {
            MasterKey masterKey = new MasterKey.Builder(this)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build();

            prefs = EncryptedSharedPreferences.create(
                    this,
                    "SecureVacationPrefs",
                    masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            );
        } catch (GeneralSecurityException | IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Secure preferences failed to load", Toast.LENGTH_SHORT).show();
        }

// ✅ Move this AFTER prefs is initialized
        if (prefs != null) {
            username = prefs.getString("logged_in_user", null);
            currentUserId = prefs.getInt("logged_in_user_id", -1);
        } else {
            Toast.makeText(this, "Could not access secure preferences", Toast.LENGTH_LONG).show();
            finish();
            return;
        }


        // Bind views
        textTitle = findViewById(R.id.textTitle); inputTitle = findViewById(R.id.inputTitle); editTitleBtn = findViewById(R.id.editTitleBtn);
        textHotel = findViewById(R.id.textHotel); inputHotel = findViewById(R.id.inputHotel); editHotelBtn = findViewById(R.id.editHotelBtn);
        textDestination = findViewById(R.id.textDestination); inputDestination = findViewById(R.id.inputDestination); editDestinationBtn = findViewById(R.id.editDestinationBtn);
        textStartDate = findViewById(R.id.textStartDate); inputStartDate = findViewById(R.id.inputStartDate); editStartDateBtn = findViewById(R.id.editStartDateBtn);
        textEndDate = findViewById(R.id.textEndDate); inputEndDate = findViewById(R.id.inputEndDate); editEndDateBtn = findViewById(R.id.editEndDateBtn);
        excursionInput = findViewById(R.id.inputExcursionTitle);
        excursionDateInput = findViewById(R.id.inputExcursionDate);
        excursionContainer = findViewById(R.id.excursionContainer);
        editExcursionsBtn = findViewById(R.id.btnEditExcursions);
        saveExcursionChangesBtn = findViewById(R.id.btnSaveExcursionChanges);
        addExcursionBtn = findViewById(R.id.btnAddExcursion);
        saveBtn = findViewById(R.id.btnSaveVacation);
        deleteBtn = findViewById(R.id.btnDeleteVacation);
        emailBtn = findViewById(R.id.btnShareEmail);
        clipboardBtn = findViewById(R.id.btnShareClipboard);
        smsBtn = findViewById(R.id.btnShareSms);

        db = VacationDatabase.getInstance(getApplicationContext());

        int vacationId = getIntent().getIntExtra("vacationId", -1);
        if (vacationId != -1) {

            if (username == null) {
                Toast.makeText(this, "Username missing", Toast.LENGTH_LONG).show();
                finish();
                return;
            }
            existingVacation = db.vacationDao().getVacationByIdForUser(vacationId, currentUserId);
            if (existingVacation != null && existingVacation.userId == currentUserId) {
                populateFields(existingVacation);
                enableReadOnlyMode();
                deleteBtn.setVisibility(View.VISIBLE);

                loadedExcursions = db.excursionDao().getExcursionsForVacationByUser(vacationId, currentUserId);
                renderExcursionEditor(loadedExcursions, false);
                deleteBtn.setOnClickListener(v -> confirmDelete(existingVacation));
            } else {
                Toast.makeText(this, "Unauthorized access", Toast.LENGTH_LONG).show();
                finish();
            }
        } else {
            enableEditingMode();
            deleteBtn.setVisibility(View.GONE);
            editExcursionsBtn.setVisibility(View.GONE);
        }

        // Toggle editable fields
        setEditToggle(editTitleBtn, textTitle, inputTitle);
        setEditToggle(editHotelBtn, textHotel, inputHotel);
        setEditToggle(editDestinationBtn, textDestination, inputDestination);
        setEditToggle(editStartDateBtn, textStartDate, inputStartDate);
        setEditToggle(editEndDateBtn, textEndDate, inputEndDate);

        // Save vacation and staged excursions
        saveBtn.setOnClickListener(v -> {
            String title = getFieldValue(textTitle, inputTitle);
            String hotel = getFieldValue(textHotel, inputHotel);
            String destination = getFieldValue(textDestination, inputDestination);
            String startDate = getFieldValue(textStartDate, inputStartDate);
            String endDate = getFieldValue(textEndDate, inputEndDate);

            if (destination.isEmpty()) {
                Toast.makeText(this, "Destination required", Toast.LENGTH_SHORT).show(); return;
            }
            if (!isValidDateFormat(startDate) || !isValidDateFormat(endDate)) {
                Toast.makeText(this, "Dates must follow MM-DD-YYYY", Toast.LENGTH_LONG).show(); return;
            }

            try {
                DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MM-dd-yyyy");
                LocalDate start = LocalDate.parse(startDate, fmt);
                LocalDate end = LocalDate.parse(endDate, fmt);
                if (end.isBefore(start)) {
                    Toast.makeText(this, "End date must follow start", Toast.LENGTH_LONG).show(); return;
                }
            } catch (DateTimeParseException e) {
                Toast.makeText(this, "Invalid date format", Toast.LENGTH_LONG).show(); return;
            }

            int finalVacationId;

            if (existingVacation != null) {
                existingVacation.title = title;
                existingVacation.hotel = hotel;
                existingVacation.destination = destination;
                existingVacation.startDate = startDate;
                existingVacation.endDate = endDate;
                db.vacationDao().updateVacation(existingVacation);

                scheduleAlert(startDate, title, "start");
                scheduleAlert(endDate, title, "end");

                for (Excursion e : stagedExcursions) {
                    e.vacationId = existingVacation.vacationId;
                    e.userId = currentUserId;

                    if (e.excursionId == 0) {
                        db.excursionDao().insertExcursion(e);
                    } else {
                        db.excursionDao().updateExcursion(e);
                    }
                }

                loadedExcursions = db.excursionDao().getExcursionsForVacationByUser(existingVacation.vacationId, currentUserId);
                renderExcursionEditor(loadedExcursions, false);
                Toast.makeText(this, "Vacation updated", Toast.LENGTH_SHORT).show();

                finalVacationId = existingVacation.vacationId;

            } else {
                Vacation v2 = new Vacation();
                v2.title = title;
                v2.hotel = hotel;
                v2.destination = destination;
                v2.startDate = startDate;
                v2.endDate = endDate;
                v2.userId = currentUserId;
                long id = db.vacationDao().insertVacation(v2);

                scheduleAlert(startDate, title, "start");
                scheduleAlert(endDate, title, "end");

                for (Excursion e : stagedExcursions) {
                    e.vacationId = (int) id;
                    e.userId = currentUserId;
                    db.excursionDao().insertExcursion(e);
                }

                Toast.makeText(this, "Vacation added", Toast.LENGTH_SHORT).show();

                finalVacationId = (int) id;
            }

            Intent intent = new Intent(VacationDetails.this, VacationList.class);
            intent.putExtra("vacationId", finalVacationId);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });

        // Add excursion in memory
        addExcursionBtn.setOnClickListener(v -> {
            String title = excursionInput.getText().toString().trim();
            String date = excursionDateInput.getText().toString().trim();
            String startDate = getFieldValue(textStartDate, inputStartDate);
            String endDate = getFieldValue(textEndDate, inputEndDate);

            if (!isValidDateFormat(date) || !isValidDateFormat(startDate) || !isValidDateFormat(endDate)) {
                Toast.makeText(this, "Enter valid MM-DD-YYYY dates for excursion and vacation", Toast.LENGTH_LONG).show();
                return;
            }

            if (!title.isEmpty()) {
                if (!isDateWithinRange(date, startDate, endDate)) {
                    Toast.makeText(this, "Excursion date must be within vacation date range", Toast.LENGTH_LONG).show();
                    return;
                }

                Excursion e = new Excursion();
                e.title = title;
                e.excursionDate = date;
                e.userId = currentUserId;
                stagedExcursions.add(e);
                excursionInput.setText("");
                excursionDateInput.setText("");
                renderExcursionEditor(stagedExcursions, true);
                Toast.makeText(this, "Excursion staged", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Enter valid title and MM-DD-YYYY date", Toast.LENGTH_SHORT).show();
            }
        });

        // Toggle editing mode for excursions
        editExcursionsBtn.setOnClickListener(v -> {
            if (existingVacation != null) {
                loadedExcursions = db.excursionDao().getExcursionsForVacationByUser(existingVacation.vacationId, currentUserId);
                stagedExcursions = new ArrayList<>(loadedExcursions);
            }
            renderExcursionEditor(stagedExcursions, true);
            saveExcursionChangesBtn.setVisibility(View.VISIBLE);
            editExcursionsBtn.setVisibility(View.GONE);
        });

        // Save edits to stagedExcursions only
        saveExcursionChangesBtn.setOnClickListener(v -> {
            if (existingVacation != null && stagedExcursions != null) {
                for (Excursion e : excursionsMarkedForDeletion) {
                    db.excursionDao().deleteExcursion(e);
                }
                excursionsMarkedForDeletion.clear();

                for (Excursion e : stagedExcursions) {
                    e.vacationId = existingVacation.vacationId;
                    e.userId = currentUserId;

                    if (e.excursionId == 0) {
                        db.excursionDao().insertExcursion(e);
                    } else {
                        db.excursionDao().updateExcursion(e);
                    }
                }

                loadedExcursions = db.excursionDao().getExcursionsForVacationByUser(existingVacation.vacationId, currentUserId);
                renderExcursionEditor(loadedExcursions, false);
                Toast.makeText(this, "Excursions saved to database", Toast.LENGTH_SHORT).show();
                saveExcursionChangesBtn.setVisibility(View.GONE);
                editExcursionsBtn.setVisibility(View.VISIBLE);
            } else {
                Toast.makeText(this, "Missing vacation or excursions", Toast.LENGTH_SHORT).show();
            }
        });

        emailBtn.setOnClickListener(v -> {
            if (existingVacation != null && existingVacation.userId != currentUserId) {
                Toast.makeText(this, "Cannot share: unauthorized access", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent emailIntent = new Intent(Intent.ACTION_SEND);
            emailIntent.setType("message/rfc822");
            emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Vacation Details");
            emailIntent.putExtra(Intent.EXTRA_TEXT, getVacationShareText());
            startActivity(Intent.createChooser(emailIntent, "Share via Email"));
        });

        clipboardBtn.setOnClickListener(v -> {
            if (existingVacation != null && existingVacation.userId != currentUserId) {
                Toast.makeText(this, "Cannot copy: unauthorized access", Toast.LENGTH_SHORT).show();
                return;
            }
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("Vacation Details", getVacationShareText());
            clipboard.setPrimaryClip(clip);
            Toast.makeText(this, "Copied to clipboard", Toast.LENGTH_SHORT).show();
        });

        smsBtn.setOnClickListener(v -> {
            if (existingVacation != null && existingVacation.userId != currentUserId) {
                Toast.makeText(this, "Cannot send: unauthorized access", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent smsIntent = new Intent(Intent.ACTION_SENDTO);
            smsIntent.setData(Uri.parse("smsto:"));
            smsIntent.putExtra("sms_body", getVacationShareText());
            startActivity(smsIntent);
        });
    }

    private void renderExcursionEditor(List<Excursion> excursions, boolean editable) {
        excursionContainer.removeAllViews();

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MM-dd-yyyy");
        try {
            excursions.sort(Comparator.comparing(e -> LocalDate.parse(e.excursionDate, fmt)));
        } catch (DateTimeParseException e) {
            Toast.makeText(this, "Invalid excursion date format", Toast.LENGTH_SHORT).show();
        }

        for (Excursion excursion : excursions) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);

            EditText titleInput = new EditText(this);
            titleInput.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            titleInput.setText(excursion.title);
            titleInput.setEnabled(editable);
            row.addView(titleInput);

            if (editable) {
                titleInput.addTextChangedListener(new TextWatcher() {
                    @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                    @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                        excursion.title = s.toString().trim();
                    }
                    @Override public void afterTextChanged(Editable s) {}
                });

                ImageButton deleteBtn = new ImageButton(this);
                deleteBtn.setImageResource(android.R.drawable.ic_delete);
                deleteBtn.setBackground(null);
                deleteBtn.setOnClickListener(v -> {
                    excursionsMarkedForDeletion.add(excursion);
                    stagedExcursions.remove(excursion);
                    renderExcursionEditor(stagedExcursions, true);
                });
                row.addView(deleteBtn);
            }

            excursionContainer.addView(row);
        }
    }

    private void scheduleAlert(String dateStr, String title, String type) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd-yyyy");
        try {
            LocalDate date = LocalDate.parse(dateStr, formatter);
            Calendar calendar = Calendar.getInstance();
            calendar.set(date.getYear(), date.getMonthValue() - 1, date.getDayOfMonth(), 9, 0);

            Intent intent = new Intent(this, VacationAlertReceiver.class);
            intent.putExtra("vacationTitle", title);
            intent.putExtra("alertType", type);

            int requestCode = Objects.hash(title, type, currentUserId);
            PendingIntent pendingIntent = PendingIntent.getBroadcast(
                    this,
                    requestCode,
                    intent,
                    PendingIntent.FLAG_IMMUTABLE
            );

            AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);

            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    if (alarmManager.canScheduleExactAlarms()) {
                        alarmManager.setExact(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
                    } else {
                        alarmManager.set(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
                        Toast.makeText(this, "Scheduled fallback alarm (exact not permitted)", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    alarmManager.setExact(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
                }
            } catch (SecurityException e) {
                Toast.makeText(this, "Alarm scheduling failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }

        } catch (DateTimeParseException e) {
            Toast.makeText(this, "Invalid date format for alert", Toast.LENGTH_SHORT).show();
        }
    }

    private String getVacationShareText() {
        String title = getFieldValue(textTitle, inputTitle);
        String hotel = getFieldValue(textHotel, inputHotel);
        String destination = getFieldValue(textDestination, inputDestination);
        String startDate = getFieldValue(textStartDate, inputStartDate);
        String endDate = getFieldValue(textEndDate, inputEndDate);

        List<Excursion> excursions = existingVacation != null
                ? db.excursionDao().getExcursionsForVacationByUser(existingVacation.vacationId, currentUserId)
                : stagedExcursions;

        StringBuilder excursionsText = new StringBuilder();
        if (excursions != null && !excursions.isEmpty()) {
            excursionsText.append("Excursions:\n");
            for (Excursion e : excursions) {
                excursionsText.append("• ").append(e.title);
                if (e.excursionDate != null && !e.excursionDate.isEmpty()) {
                    excursionsText.append(" (").append(e.excursionDate).append(")");
                }
                excursionsText.append("\n");
            }
        } else {
            excursionsText.append("No excursions added yet.");
        }

        return "✈️ Vacation Details:\n"
                + "Title: " + title + "\n"
                + "Destination: " + destination + "\n"
                + "Hotel: " + hotel + "\n"
                + "Start: " + startDate + "\n"
                + "End: " + endDate + "\n\n"
                + excursionsText;
    }

    private boolean isValidDateFormat(String date) {
        return date.matches("\\d{2}-\\d{2}-\\d{4}");
    }

    private boolean isDateWithinRange(String excursionDate, String startDate, String endDate) {
        try {
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MM-dd-yyyy");
            LocalDate excursion = LocalDate.parse(excursionDate, fmt);
            LocalDate start = LocalDate.parse(startDate, fmt);
            LocalDate end = LocalDate.parse(endDate, fmt);
            return (!excursion.isBefore(start) && !excursion.isAfter(end));
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    private void confirmDelete(Vacation vacation) {
        int count = db.vacationDao().getExcursionCountForVacationByUser(vacation.vacationId, currentUserId);
        if (count > 0) {
            Toast.makeText(this, "Cannot delete: linked excursions exist", Toast.LENGTH_LONG).show();
        } else {
            new AlertDialog.Builder(this)
                    .setTitle("Delete Vacation")
                    .setMessage("Are you sure you want to permanently delete this vacation?")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        db.vacationDao().deleteVacationByUser(vacation.vacationId, currentUserId);
                        Toast.makeText(this, "Vacation deleted", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(this, VacationList.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                        finish();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        }
    }

    private void populateFields(Vacation vacation) {
        textTitle.setText(vacation.title != null ? vacation.title : "");
        inputTitle.setText(vacation.title != null ? vacation.title : "");
        textHotel.setText(vacation.hotel != null ? vacation.hotel : "");
        inputHotel.setText(vacation.hotel != null ? vacation.hotel : "");
        textDestination.setText(vacation.destination != null ? vacation.destination : "");
        inputDestination.setText(vacation.destination != null ? vacation.destination : "");
        textStartDate.setText(vacation.startDate != null ? vacation.startDate : "");
        inputStartDate.setText(vacation.startDate != null ? vacation.startDate : "");
        textEndDate.setText(vacation.endDate != null ? vacation.endDate : "");
        inputEndDate.setText(vacation.endDate != null ? vacation.endDate : "");
    }

    private void setEditToggle(ImageButton button, TextView textView, EditText inputView) {
        button.setOnClickListener(v -> {
            boolean isEditing = inputView.getVisibility() == View.VISIBLE;
            if (!isEditing) {
                inputView.setText(textView.getText().toString());
            } else {
                textView.setText(inputView.getText().toString());
            }
            inputView.setVisibility(isEditing ? View.GONE : View.VISIBLE);
            textView.setVisibility(isEditing ? View.VISIBLE : View.GONE);
        });
    }

    private String getFieldValue(TextView textView, EditText inputView) {
        return inputView.getVisibility() == View.VISIBLE
                ? inputView.getText().toString().trim()
                : textView.getText().toString().trim();
    }

    private void enableEditingMode() {
        textTitle.setVisibility(View.GONE); inputTitle.setVisibility(View.VISIBLE); editTitleBtn.setVisibility(View.GONE);
        textHotel.setVisibility(View.GONE); inputHotel.setVisibility(View.VISIBLE); editHotelBtn.setVisibility(View.GONE);
        textDestination.setVisibility(View.GONE); inputDestination.setVisibility(View.VISIBLE); editDestinationBtn.setVisibility(View.GONE);
        textStartDate.setVisibility(View.GONE); inputStartDate.setVisibility(View.VISIBLE); editStartDateBtn.setVisibility(View.GONE);
        textEndDate.setVisibility(View.GONE); inputEndDate.setVisibility(View.VISIBLE); editEndDateBtn.setVisibility(View.GONE);
        saveBtn.setVisibility(View.VISIBLE);
        deleteBtn.setVisibility(View.VISIBLE);
    }

    private void enableReadOnlyMode() {
        textTitle.setVisibility(View.VISIBLE); inputTitle.setVisibility(View.GONE); editTitleBtn.setVisibility(View.VISIBLE);
        textHotel.setVisibility(View.VISIBLE); inputHotel.setVisibility(View.GONE); editHotelBtn.setVisibility(View.VISIBLE);
        textDestination.setVisibility(View.VISIBLE); inputDestination.setVisibility(View.GONE); editDestinationBtn.setVisibility(View.VISIBLE);
        textStartDate.setVisibility(View.VISIBLE); inputStartDate.setVisibility(View.GONE); editStartDateBtn.setVisibility(View.VISIBLE);
        textEndDate.setVisibility(View.VISIBLE); inputEndDate.setVisibility(View.GONE); editEndDateBtn.setVisibility(View.VISIBLE);
    }
}