package com.example.vacation_organizer.entities;

import androidx.room.Embedded;
import androidx.room.Relation;

import java.util.List;

public class VacationWithExcursions {

    @Embedded
    public Vacation vacation;

    @Relation(
            parentColumn = "vacationId",
            entityColumn = "vacationId"
    )
    public List<Excursion> excursions;
}