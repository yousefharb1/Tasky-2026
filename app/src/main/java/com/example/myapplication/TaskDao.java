package com.example.myapplication;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;

@Dao
public interface TaskDao {
    @Insert
    void insertTask(TaskTicket task);

    @Query("SELECT * FROM tasks ORDER BY id DESC")
    List<TaskTicket> getAllTasks();

    @Delete
    void deleteTask(TaskTicket task);
}