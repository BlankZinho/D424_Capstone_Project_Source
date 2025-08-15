package com.example.vacation_organizer.UI;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

import com.example.vacation_organizer.R;
import com.example.vacation_organizer.viewmodel.VacationViewModel;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class VacationReport extends AppCompatActivity {

    private VacationViewModel vacationViewModel;
    private VacationChartAdapter chartAdapter;
    private TextView reportHeader;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vacation_report);

        String month = getIntent().getStringExtra("month");
        String year = getIntent().getStringExtra("year");

        userId = getIntent().getIntExtra("userId", -1);
        if (userId == -1) {
            userId = loadLoggedInUserId();
        }
        if (userId == -1) {
            finish();
            return;
        }

        reportHeader = findViewById(R.id.reportHeader);

        // Generate timestamp
        String timestamp = new SimpleDateFormat("MMM dd, yyyy 'at' h:mm a", Locale.getDefault()).format(new Date());
        String reportTitle = "Vacation Report for " + month + "/" + year + " (Generated " + timestamp + ")";
        reportHeader.setText(reportTitle);

        RecyclerView recyclerView = findViewById(R.id.reportRecyclerView);
        //recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        chartAdapter = new VacationChartAdapter();
        recyclerView.setAdapter(chartAdapter);

        vacationViewModel = new ViewModelProvider(this).get(VacationViewModel.class);
        vacationViewModel.setUserId(userId);

        vacationViewModel.getVacationReport().observe(this, reportRows -> {
            chartAdapter.setReportData(reportRows);
        });

        vacationViewModel.generateReport(month, year);

        Button closeButton = findViewById(R.id.closeReportButton);
        closeButton.setOnClickListener(v -> {
            Intent intent = new Intent(VacationReport.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
    }

    private int loadLoggedInUserId() {
        try {
            MasterKey masterKey = new MasterKey.Builder(this, MasterKey.DEFAULT_MASTER_KEY_ALIAS)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build();

            SharedPreferences prefs = EncryptedSharedPreferences.create(
                    this,
                    "secure_prefs",
                    masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            );

            return prefs.getInt("userId", -1);
        } catch (Exception e) {
            e.printStackTrace();
            return -1;
        }
    }
}