package com.library.model;

public class EBook extends LibraryItem {
    private double fileSizeMB;

    public EBook(String title, int year, double fileSizeMB) {
        super(title, year);
        setFileSizeMB(fileSizeMB);
    }
    public double getFileSizeMB() {
        return fileSizeMB;
    }
    public void setFileSizeMB(double fileSizeMB) {
        if (fileSizeMB <= 0) {
            throw new IllegalArgumentException("File size must be a positive number.");
        }
        this.fileSizeMB = fileSizeMB;
    }
    @Override
    public String getDetails() {
        return "E-Book: " + getTitle()
                + "\nYear: " + getYear()
                + "\nFile size: " + fileSizeMB + " MB";
    }
    @Override
    public String toString() {
        return super.toString() + " - " + fileSizeMB + " MB";
    }
}