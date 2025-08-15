package com.example.vacation_organizer.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.vacation_organizer.database.VacationDatabase;
import com.example.vacation_organizer.entities.VacationWithExcursions;
import com.example.vacation_organizer.model.VacationReportRow;
import com.example.vacation_organizer.repository.VacationRepository;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class VacationViewModel extends AndroidViewModel {

    private final VacationRepository repository;
    private final MutableLiveData<List<VacationWithExcursions>> filteredVacations = new MutableLiveData<>();
    private final MutableLiveData<List<VacationReportRow>> reportRows = new MutableLiveData<>();
    private final MutableLiveData<String> username = new MutableLiveData<>();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private int userId = -1;

    public VacationViewModel(@NonNull Application application) {
        super(application);
        VacationDatabase db = VacationDatabase.getInstance(application.getApplicationContext());
        repository = new VacationRepository(db.vacationDao());
    }

    public void setUserId(int userId) {
        this.userId = userId;
        searchVacations("");
    }

    public void setUsername(String name) {
        username.setValue(name);
    }

    public LiveData<String> getUsername() {
        return username;
    }

    public LiveData<List<VacationWithExcursions>> getFilteredVacations() {
        return filteredVacations;
    }

    public LiveData<List<VacationReportRow>> getVacationReport() {
        return reportRows;
    }

    public void searchVacations(String query) {
        if (userId == -1) return;
        executor.execute(() -> {
            String formattedQuery = "%" + query + "%";
            List<VacationWithExcursions> results = repository.searchVacationsWithExcursions(formattedQuery, userId);
            filteredVacations.postValue(results);
        });
    }

    public void generateReport(String month, String year) {
        if (userId == -1) return;
        executor.execute(() -> {
            List<VacationReportRow> report = repository.generateVacationReport(month, year, userId);
            reportRows.postValue(report);
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        executor.shutdown();
    }
}