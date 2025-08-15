package com.example.vacation_organizer.entities;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ColumnInfo;

@Entity
public class Vacation {

    @PrimaryKey(autoGenerate = true)
    public int vacationId;

    @ColumnInfo(name = "userId")
    public int userId;

    public String destination;
    public String startDate;
    public String endDate;
    public String title;
    public String hotel;
    public boolean notifyOnStartDate = false;
    public boolean notifyOnEndDate = false;
}