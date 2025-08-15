package com.example.vacation_organizer.UI;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.vacation_organizer.R;
import com.example.vacation_organizer.database.VacationDatabase;
import com.example.vacation_organizer.entities.Excursion;

import java.util.List;

public class ExcursionList extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ExcursionAdapter adapter;
    private int vacationId;
    private int currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_excursion_list);

        vacationId = getIntent().getIntExtra("vacationId", -1);
        currentUserId = getIntent().getIntExtra("userId", -1);

        if (vacationId == -1 || currentUserId == -1) {
            finish();
            return;
        }

        recyclerView = findViewById(R.id.excursionRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        View backButton = findViewById(R.id.buttonBackToVacationInfo);
        backButton.setOnClickListener(v -> finish());

        View addExcursionButton = findViewById(R.id.buttonAddExcursion);
        addExcursionButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, ExcursionDetails.class);
            intent.putExtra("vacationId", vacationId);
            intent.putExtra("userId", currentUserId);
            startActivity(intent);
        });

        loadExcursions();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadExcursions();
    }

    private void loadExcursions() {
        List<Excursion> excursions = VacationDatabase.getInstance(this)
                .excursionDao().getExcursionsForVacationByUser(vacationId, currentUserId);

        adapter = new ExcursionAdapter(excursions, excursion -> {
            Intent intent = new Intent(this, ExcursionDetails.class);
            intent.putExtra("excursionId", excursion.excursionId);
            intent.putExtra("vacationId", excursion.vacationId);
            intent.putExtra("userId", currentUserId);
            startActivity(intent);
        });

        recyclerView.setAdapter(adapter);
    }
}