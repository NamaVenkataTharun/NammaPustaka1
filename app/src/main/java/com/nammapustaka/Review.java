package com.nammapustaka;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "reviews")
public class Review {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String bookId;
    public int stars;
    public String text;

    public Review() {}

    public Review(String bookId, int stars, String text) {
        this.bookId = bookId;
        this.stars = stars;
        this.text = (text == null || text.trim().isEmpty()) ? "Good book for school reading." : text;
    }
}
