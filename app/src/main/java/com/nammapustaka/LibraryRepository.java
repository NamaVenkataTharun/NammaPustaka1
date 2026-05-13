package com.nammapustaka;

import android.content.Context;
import android.widget.Toast;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LibraryRepository {
    private final LibraryDao dao;
    private final LibraryApiService api;
    private final Context context;

    public LibraryRepository(Context context) {
        this.context = context.getApplicationContext();
        AppDatabase db = AppDatabase.getDatabase(context);
        this.dao = db.libraryDao();
        this.api = RetrofitClient.getClient().create(LibraryApiService.class);
    }

    public LibraryDao getDao() {
        return dao;
    }

    // Sync books from backend to local Room
    public void syncBooksFromServer() {
        api.getBooks().enqueue(new Callback<List<Book>>() {
            @Override
            public void onResponse(Call<List<Book>> call, Response<List<Book>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    new Thread(() -> {
                        for (Book book : response.body()) {
                            dao.insertBook(book);
                        }
                    }).start();
                }
            }

            @Override
            public void onFailure(Call<List<Book>> call, Throwable t) {
                // Handle failure (e.g., offline)
            }
        });
    }

    // Upload a new book to backend and local Room
    public void addBook(Book book) {
        new Thread(() -> dao.insertBook(book)).start();
        api.uploadBook(book).enqueue(new Callback<Book>() {
            @Override
            public void onResponse(Call<Book> call, Response<Book> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(context, "Synced with server", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<Book> call, Throwable t) {}
        });
    }

    public void syncBorrowRecord(BorrowRecord record) {
        new Thread(() -> dao.insertBorrowRecord(record)).start();
        api.syncBorrow(record).enqueue(new Callback<BorrowRecord>() {
            @Override public void onResponse(Call<BorrowRecord> call, Response<BorrowRecord> response) {}
            @Override public void onFailure(Call<BorrowRecord> call, Throwable t) {}
        });
    }

    public void syncReview(Review review) {
        new Thread(() -> dao.insertReview(review)).start();
        api.syncReview(review).enqueue(new Callback<Review>() {
            @Override public void onResponse(Call<Review> call, Response<Review> response) {}
            @Override public void onFailure(Call<Review> call, Throwable t) {}
        });
    }
}
