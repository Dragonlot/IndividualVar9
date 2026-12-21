package com.dmitro.readingjournal;

public class Book {
    private String title;
    private String author;
    private int currentPages;
    private int totalPages;
    private float rating;

    public Book(String title, String author, int currentPages, int totalPages, float rating) {
        this.title = title;
        this.author = author;
        this.currentPages = currentPages;
        this.totalPages = totalPages;
        this.rating = rating;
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
        if (totalPages <= 0) return 0;
        return Math.min(100, (int) ((currentPages * 100.0f) / totalPages));
    }

    public String toFileString() {
        return title + "|" + author + "|" + currentPages + "|" + totalPages + "|" + rating;
    }

    public static Book fromFileString(String line) {
        String[] parts = line.split("\\|");
        if (parts.length != 5) return null;
        try {
            String title = parts[0];
            String author = parts[1];
            int current = Integer.parseInt(parts[2]);
            int total = Integer.parseInt(parts[3]);
            float rating = Float.parseFloat(parts[4]);
            return new Book(title, author, current, total, rating);
        } catch (Exception e) {
            return null;
        }
    }
}