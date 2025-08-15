package com.example.vacation_organizer.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.vacation_organizer.dao.ExcursionDao;
import com.example.vacation_organizer.dao.UserDao;
import com.example.vacation_organizer.dao.VacationDao;
import com.example.vacation_organizer.entities.Excursion;
import com.example.vacation_organizer.entities.User;
import com.example.vacation_organizer.entities.Vacation;

@Database(entities = {Vacation.class, Excursion.class, User.class}, version = 3)
public abstract class VacationDatabase extends RoomDatabase {

    private static VacationDatabase instance;

    public abstract VacationDao vacationDao();
    public abstract ExcursionDao excursionDao();
    public abstract UserDao userDao();

    public static synchronized VacationDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                            VacationDatabase.class, "vacation_database")
                    .fallbackToDestructiveMigration()
                    .allowMainThreadQueries()
                    .build();
        }
        return instance;
    }
}