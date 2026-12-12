package com.library.model;

public class EBook extends LibraryItem {
    private String author;
    private String genre;
    private double fileSizeMB;

    public EBook(String title, int year, String author, String genre, double fileSizeMB) {
        super(title, year);
        setAuthor(author);
        setGenre(genre);
        setFileSizeMB(fileSizeMB);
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

    public double getFileSizeMB() {
        return fileSizeMB;
    }

    public void setFileSizeMB(double fileSizeMB) {
        if (Double.isNaN(fileSizeMB) || Double.isInfinite(fileSizeMB) || fileSizeMB <= 0) {
            throw new IllegalArgumentException("File size must be a positive number.");
        }
        this.fileSizeMB = fileSizeMB;
    }

    @Override
    public String getDetails() {
        return "E-Book: " + getTitle()
                + "\nAuthor: " + author
                + "\nYear: " + getYear()
                + "\nGenre: " + genre
                + "\nFile size: " + fileSizeMB + " MB";
    }

    @Override
    public String toString() {
        return super.toString() + " by " + author + " - " + fileSizeMB + " MB";
    }
}