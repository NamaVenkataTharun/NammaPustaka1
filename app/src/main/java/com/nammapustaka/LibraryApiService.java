package com.nammapustaka;

import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;

public interface LibraryApiService {
    @GET("books")
    Call<List<Book>> getBooks();

    @POST("books")
    Call<Book> uploadBook(@Body Book book);

    @GET("students")
    Call<List<Student>> getStudents();

    @POST("borrow")
    Call<BorrowRecord> syncBorrow(@Body BorrowRecord record);

    @POST("reviews")
    Call<Review> syncReview(@Body Review review);
}
