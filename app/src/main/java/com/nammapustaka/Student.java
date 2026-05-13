package com.nammapustaka;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "students")
public class Student {
    @PrimaryKey
    @NonNull
    public String id = "";
    public String name;
    public int pagesRead;

    public Student() {}

    public Student(@NonNull String id, String name, int pagesRead) {
        this.id = id;
        this.name = name;
        this.pagesRead = pagesRead;
    }
}
