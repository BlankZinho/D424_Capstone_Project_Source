package com.example.vacation_organizer.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.vacation_organizer.entities.Excursion;

import java.util.List;

@Dao
public interface ExcursionDao {

    @Insert
    void insertExcursion(Excursion excursion);

    @Update
    void updateExcursion(Excursion excursion);

    @Delete
    void deleteExcursion(Excursion excursion);

    @Query("SELECT * FROM Excursion WHERE excursionId = :excursionId")
    Excursion getExcursionById(int excursionId);

    @Query("SELECT * FROM Excursion WHERE vacationId = :vacationId AND userId = :userId")
    List<Excursion> getExcursionsForVacationByUser(int vacationId, int userId);

    @Query("DELETE FROM Excursion WHERE excursionId = :excursionId AND userId = :userId")
    void deleteExcursionByUser(int excursionId, int userId);
}