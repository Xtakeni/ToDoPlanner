package com.example.myapplication.db;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "tasks")
public class TaskEntity {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String name;
    public String description;
    public String status;
    public String priority;
    public String date;

    public TaskEntity(String name, String description, String status, String priority, String date) {
        this.name        = name;
        this.description = description;
        this.status      = status;
        this.priority    = priority;
        this.date        = date;
    }
}
