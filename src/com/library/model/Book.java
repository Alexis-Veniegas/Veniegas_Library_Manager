package com.library.model;

public class Book extends LibraryItem implements Borrowable {
    private String author;
    private String genre;
    private boolean borrowed;
    private String borrowerName;

    public Book(String title, int year, String author, String genre) {
        super(title, year);
        setAuthor(author);
        setGenre(genre);
        this.borrowed = false;
        this.borrowerName = "";
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        if (author == null || author.trim().isEmpty()) {
            throw new IllegalArgumentException("Author cannot be empty.");
        }
        this.author = author.trim();
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        if (genre == null || genre.trim().isEmpty()) {
            throw new IllegalArgumentException("Genre cannot be empty.");
        }
        this.genre = genre.trim();
    }

    public String getBorrowerName() {
        return borrowerName;
    }

    @Override
    public void borrow(String name) {
        if (borrowed) {
            throw new IllegalStateException("This book is already borrowed.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Borrower name cannot be empty.");
        }
        this.borrowed = true;
        this.borrowerName = name.trim();
    }

    @Override
    public void returnItem() {
        this.borrowed = false;
        this.borrowerName = "";
    }

    @Override
    public boolean isBorrowed() {
        return borrowed;
    }

    @Override
    public String getDetails() {
        String status = borrowed ? "Borrowed by " + borrowerName : "Available";
        return "Book: " + getTitle()
                + "\nAuthor: " + author
                + "\nYear: " + getYear()
                + "\nGenre: " + genre
                + "\nStatus: " + status;
    }

    @Override
    public String toString() {
        return super.toString() + " by " + author;
    }
}