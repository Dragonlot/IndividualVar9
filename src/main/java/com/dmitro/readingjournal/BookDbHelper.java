package com.dmitro.readingjournal;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class BookDbHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "reading_journal.db";
    private static final int DB_VERSION = 1;

    public static final String TABLE_BOOKS = "books";
    public static final String COL_ID = "id";
    public static final String COL_TITLE = "title";
    public static final String COL_AUTHOR = "author";
    public static final String COL_CURRENT_PAGES = "current_pages";
    public static final String COL_TOTAL_PAGES = "total_pages";
    public static final String COL_RATING = "rating";

    public BookDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String sql = "CREATE TABLE " + TABLE_BOOKS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_TITLE + " TEXT NOT NULL, " +
                COL_AUTHOR + " TEXT NOT NULL, " +
                COL_CURRENT_PAGES + " INTEGER NOT NULL, " +
                COL_TOTAL_PAGES + " INTEGER NOT NULL, " +
                COL_RATING + " REAL NOT NULL" +
                ")";
        db.execSQL(sql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BOOKS);
        onCreate(db);
    }

    public long insertBook(Book book) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TITLE, book.getTitle());
        values.put(COL_AUTHOR, book.getAuthor());
        values.put(COL_CURRENT_PAGES, book.getCurrentPages());
        values.put(COL_TOTAL_PAGES, book.getTotalPages());
        values.put(COL_RATING, book.getRating());
        return db.insert(TABLE_BOOKS, null, values);
    }

    public List<Book> getAllBooks() {
        List<Book> books = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        try (Cursor cursor = db.query(
                TABLE_BOOKS,
                null,
                null,
                null,
                null,
                null,
                COL_ID + " DESC"
        )) {
            int idxId = cursor.getColumnIndexOrThrow(COL_ID);
            int idxTitle = cursor.getColumnIndexOrThrow(COL_TITLE);
            int idxAuthor = cursor.getColumnIndexOrThrow(COL_AUTHOR);
            int idxCur = cursor.getColumnIndexOrThrow(COL_CURRENT_PAGES);
            int idxTot = cursor.getColumnIndexOrThrow(COL_TOTAL_PAGES);
            int idxRating = cursor.getColumnIndexOrThrow(COL_RATING);

            while (cursor.moveToNext()) {
                Book b = new Book(
                        cursor.getLong(idxId),
                        cursor.getString(idxTitle),
                        cursor.getString(idxAuthor),
                        cursor.getInt(idxCur),
                        cursor.getInt(idxTot),
                        cursor.getFloat(idxRating)
                );
                books.add(b);
            }
        }
        return books;
    }

    public void deleteBook(long id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_BOOKS, COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    public void clearAllBooks() {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_BOOKS, null, null);
    }
}