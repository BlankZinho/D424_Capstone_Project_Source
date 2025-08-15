package com.example.vacation_organizer.UI;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;
import androidx.security.crypto.MasterKeys;

import com.example.vacation_organizer.R;
import com.example.vacation_organizer.database.VacationDatabase;
import com.example.vacation_organizer.entities.Vacation;
import com.example.vacation_organizer.viewmodel.VacationViewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.io.IOException;
import java.security.GeneralSecurityException;

public class VacationList extends AppCompatActivity {

    private VacationAdapter adapter;
    private VacationViewModel vacationViewModel;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vacation_list);

        userId = loadLoggedInUserId();
        if (userId == -1) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        RecyclerView recyclerView = findViewById(R.id.vacationRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new VacationAdapter(null, userId, new VacationAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(Vacation vacation, int userId) {
                Intent intent = new Intent(VacationList.this, VacationInfo.class);
                intent.putExtra("vacationId", vacation.vacationId);
                intent.putExtra("userId", userId);
                startActivity(intent);
            }

            @Override
            public void onItemLongClick(Vacation vacation, int userId) {
                Vacation ownedVacation = VacationDatabase.getInstance(getApplicationContext())
                        .vacationDao().getVacationByIdForUser(vacation.vacationId, userId);

                if (ownedVacation == null) {
                    Toast.makeText(VacationList.this, "Unauthorized deletion attempt", Toast.LENGTH_SHORT).show();
                    return;
                }

                int count = VacationDatabase.getInstance(getApplicationContext())
                        .vacationDao().getExcursionCountForVacationByUser(vacation.vacationId, userId);

                if (count > 0) {
                    Toast.makeText(VacationList.this, "Cannot delete: Excursions are linked.", Toast.LENGTH_SHORT).show();
                } else {
                    new androidx.appcompat.app.AlertDialog.Builder(VacationList.this)
                            .setTitle("Delete Vacation")
                            .setMessage("Are you sure you want to permanently delete \"" + vacation.destination + "\" vacation?")
                            .setPositiveButton("Delete", (dialog, which) -> {
                                VacationDatabase.getInstance(getApplicationContext())
                                        .vacationDao().deleteVacationByUser(vacation.vacationId, userId);
                                Toast.makeText(VacationList.this, "Vacation deleted", Toast.LENGTH_SHORT).show();
                            })
                            .setNegativeButton("Cancel", null)
                            .show();
                }
            }
        });

        recyclerView.setAdapter(adapter);

        vacationViewModel = new ViewModelProvider(this).get(VacationViewModel.class);
        vacationViewModel.setUserId(userId);

        vacationViewModel.getFilteredVacations().observe(this, vacationWithExcursionsList -> {
            adapter.setSearchResults(vacationWithExcursionsList);
        });

        SearchView searchView = findViewById(R.id.vacationSearchView);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                vacationViewModel.searchVacations(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                vacationViewModel.searchVacations(newText);
                return true;
            }
        });

        FloatingActionButton fab = findViewById(R.id.fabAddVacation);
        fab.setOnClickListener(v -> {
            Intent intent = new Intent(VacationList.this, VacationDetails.class);
            intent.putExtra("userId", userId);
            startActivity(intent);
        });
    }

    private int loadLoggedInUserId() {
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

            return prefs.getInt("logged_in_user_id", -1);
        } catch (GeneralSecurityException | IOException e) {
            e.printStackTrace();
            return -1;
        }
    }
}