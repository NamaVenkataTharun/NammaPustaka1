package com.nammapustaka;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface LibraryDao {
    @Query("SELECT * FROM books")
    List<Book> getAllBooks();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertBook(Book book);

    @Update
    void updateBook(Book book);

    @Delete
    void deleteBook(Book book);

    @Query("SELECT * FROM students")
    List<Student> getAllStudents();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertStudent(Student student);

    @Query("SELECT * FROM borrow_history ORDER BY id DESC")
    List<BorrowRecord> getBorrowHistory();

    @Insert
    void insertBorrowRecord(BorrowRecord record);

    @Query("SELECT * FROM reviews WHERE bookId = :bookId")
    List<Review> getReviewsForBook(String bookId);

    @Insert
    void insertReview(Review review);
    
    @Query("SELECT * FROM reviews")
    List<Review> getAllReviews();
}
