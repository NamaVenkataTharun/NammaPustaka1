package com.nammapustaka;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "books")
public class Book {
    @PrimaryKey
    @NonNull
    public String id = "";
    public String title;
    public String author;
    public String category;
    public String language;
    public int pages;
    public float rating;
    public String summary;
    public String kannadaSummary;
    public boolean available;

    public Book() {}

    public Book(@NonNull String id, String title, String author, String category, String language, int pages,
                float rating, String summary, String kannadaSummary, boolean available) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.category = category;
        this.language = language;
        this.pages = pages;
        this.rating = rating;
        this.summary = summary;
        this.kannadaSummary = kannadaSummary;
        this.available = available;
    }
}
