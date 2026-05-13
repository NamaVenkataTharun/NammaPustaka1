package com.nammapustaka;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

@Entity(tableName = "borrow_history")
public class BorrowRecord {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String studentName;
    public String bookTitle;
    public String action;
    public String dateText;
    public boolean overdue;

    public BorrowRecord() {}

    public BorrowRecord(String studentName, String bookTitle, String action, boolean overdue) {
        this.studentName = studentName;
        this.bookTitle = bookTitle;
        this.action = action;
        this.overdue = overdue;
        this.dateText = new SimpleDateFormat("dd MMM yyyy", Locale.US).format(new Date());
    }
}
