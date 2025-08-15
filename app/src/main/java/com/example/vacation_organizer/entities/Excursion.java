package com.example.vacation_organizer.entities;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;
import androidx.room.ColumnInfo;

@Entity(
        foreignKeys = {
                @ForeignKey(
                        entity = Vacation.class,
                        parentColumns = "vacationId",
                        childColumns = "vacationId",
                        onDelete = ForeignKey.CASCADE
                )
        }
)
public class Excursion {

    @PrimaryKey(autoGenerate = true)
    public int excursionId;

    @ColumnInfo(name = "vacationId")
    public int vacationId;

    @ColumnInfo(name = "userId")
    public int userId;

    public String title;
    public String excursionDate;

    public boolean notifyOnExcursionDate = false;
}