package com.example.vacation_organizer.dao;

import androidx.lifecycle.LiveData;
import androidx.room.*;

import com.example.vacation_organizer.entities.Vacation;
import com.example.vacation_organizer.entities.VacationWithExcursions;

import java.util.List;

@Dao
public interface VacationDao {

    @Insert
    long insertVacation(Vacation vacation);

    @Update
    void updateVacation(Vacation vacation);

    @Delete
    void deleteVacation(Vacation vacation);

    @Query("SELECT * FROM Vacation WHERE userId = :userId")
    List<Vacation> getVacationsForUser(int userId);

    @Query("SELECT * FROM Vacation WHERE vacationId = :id AND userId = :userId")
    Vacation getVacationByIdForUser(int id, int userId);

    @Query("DELETE FROM Vacation WHERE vacationId = :id AND userId = :userId")
    void deleteVacationByUser(int id, int userId);

    @Query("SELECT COUNT(*) FROM Excursion WHERE vacationId = :vacationId AND userId = :userId")
    int getExcursionCountForVacationByUser(int vacationId, int userId);

    @Transaction
    @Query("SELECT * FROM Vacation WHERE userId = :userId")
    LiveData<List<VacationWithExcursions>> getVacationsWithExcursionsForUser(int userId);

    @Transaction
    @Query("SELECT * FROM Vacation WHERE vacationId = :id AND userId = :userId")
    LiveData<VacationWithExcursions> getVacationWithExcursionsByIdForUser(int id, int userId);

    @Transaction
    @Query("SELECT DISTINCT Vacation.* FROM Vacation " +
            "LEFT JOIN Excursion ON Vacation.vacationId = Excursion.vacationId " +
            "WHERE Vacation.userId = :userId AND (" +
            "Vacation.destination LIKE :query OR " +
            "Vacation.startDate LIKE :query OR " +
            "Vacation.endDate LIKE :query OR " +
            "Vacation.title LIKE :query OR " +
            "Vacation.hotel LIKE :query OR " +
            "Excursion.title LIKE :query)")
    List<VacationWithExcursions> searchVacationsWithExcursionsForUser(String query, int userId);

    @Transaction
    @Query("SELECT * FROM Vacation WHERE userId = :userId AND startDate LIKE :month || '-%' || :year")
    List<VacationWithExcursions> getVacationsWithExcursionsByMonthAndYearForUser(String month, String year, int userId);
}