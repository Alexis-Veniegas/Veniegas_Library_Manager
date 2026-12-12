package com.library.model;

import java.time.Year;

public abstract class LibraryItem {
    private static int nextId = 1;
    private final int id;
    private String title;
    private int year;

    public LibraryItem(String title, int year) {
        this.id = nextId++;
        setTitle(title);
        setYear(year);
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be empty.");
        }
        this.title = title.trim();
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        int currentYear = Year.now().getValue();
        if (year < 1450 || year > currentYear) {
            throw new IllegalArgumentException("Year must be between 1450 and " + currentYear + ".");
        }
        this.year = year;
    }

    public abstract String getDetails();

    @Override
    public String toString() {
        return "[" + id + "] " + title + " (" + year + ")";
    }
}