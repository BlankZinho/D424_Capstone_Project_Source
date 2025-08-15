package com.example.vacation_organizer.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.vacation_organizer.entities.User;

@Dao
public interface UserDao {

    @Query("SELECT * FROM User WHERE username = :username AND password = :password")
    User getUserByCredentials(String username, String password);

    @Query("SELECT COUNT(*) FROM User WHERE username = :username")
    int getUserCountByUsername(String username);

    @Query("SELECT userId FROM User WHERE username = :username")
    int getUserIdByUsername(String username);

    @Insert
    void insertUser(User user);
}