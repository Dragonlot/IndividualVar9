package com.dmitro.readingjournal;

public class Book {
    private final long id;
    private final String title;
    private final String author;
    private final int currentPages;
    private final int totalPages;
    private final float rating;

    public Book(long id, String title, String author, int currentPages, int totalPages, float rating) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.currentPages = currentPages;
        this.totalPages = totalPages;
        this.rating = rating;
    }

    public Book(String title, String author, int currentPages, int totalPages, float rating) {
        this(0, title, author, currentPages, totalPages, rating);
    }

    public long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public int getCurrentPages() {
        return currentPages;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public float getRating() {
        return rating;
    }

    public int getProgressPercent() {
        if (totalPages <= 0) {
            return 0;
        }
        return Math.min(100, (int) ((currentPages * 100.0f) / totalPages));
    }
}