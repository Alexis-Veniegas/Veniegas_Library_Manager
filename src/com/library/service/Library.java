package com.library.service;

import com.library.model.Book;
import com.library.model.EBook;
import com.library.model.LibraryItem;

import java.util.ArrayList;

public class Library {

    private final ArrayList<LibraryItem> items = new ArrayList<>();

    public void add(LibraryItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Item cannot be null.");
        }
        items.add(item);
    }

    public boolean remove(int id) {
        return items.removeIf(item -> item.getId() == id);
    }

    public LibraryItem getById(int id) {
        for (LibraryItem item : items) {
            if (item.getId() == id) {
                return item;
            }
        }
        return null;
    }

    public boolean update(int id, String title, int year, String author, String genre) {
        LibraryItem found = getById(id);
        if (!(found instanceof Book)) {
            return false;
        }
        Book book = (Book) found;

        String oldTitle = book.getTitle();
        int oldYear = book.getYear();
        String oldAuthor = book.getAuthor();
        String oldGenre = book.getGenre();

        try {
            book.setTitle(title);
            book.setYear(year);
            book.setAuthor(author);
            book.setGenre(genre);
        } catch (IllegalArgumentException e) {
            book.setTitle(oldTitle);
            book.setYear(oldYear);
            book.setAuthor(oldAuthor);
            book.setGenre(oldGenre);
            throw e;
        }
        return true;
    }
    public boolean updateEBook(int id, String title, int year,
                               String author, String genre, double fileSizeMB) {
        LibraryItem found = getById(id);
        if (!(found instanceof EBook)) {
            return false;
        }
        EBook ebook = (EBook) found;

        String oldTitle = ebook.getTitle();
        int oldYear = ebook.getYear();
        String oldAuthor = ebook.getAuthor();
        String oldGenre = ebook.getGenre();
        double oldSize = ebook.getFileSizeMB();

        try {
            ebook.setTitle(title);
            ebook.setYear(year);
            ebook.setAuthor(author);
            ebook.setGenre(genre);
            ebook.setFileSizeMB(fileSizeMB);
        } catch (IllegalArgumentException e) {
            ebook.setTitle(oldTitle);
            ebook.setYear(oldYear);
            ebook.setAuthor(oldAuthor);
            ebook.setGenre(oldGenre);
            ebook.setFileSizeMB(oldSize);
            throw e;
        }
        return true;
    }
    public ArrayList<LibraryItem> getAll() {
        return new ArrayList<>(items);
    }
    public void replaceAll(ArrayList<LibraryItem> newItems) {
        items.clear();
        items.addAll(newItems);
    }
    public ArrayList<LibraryItem> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAll();
        }
        String k = keyword.trim().toLowerCase();
        ArrayList<LibraryItem> results = new ArrayList<>();
        for (LibraryItem item : items) {
            boolean match = item.getTitle().toLowerCase().contains(k);

            String author = null;
            if (item instanceof Book) {
                author = ((Book) item).getAuthor();
            } else if (item instanceof EBook) {
                author = ((EBook) item).getAuthor();
            }
            if (!match && author != null && author.toLowerCase().contains(k)) {
                match = true;
            }

            if (match) {
                results.add(item);
            }
        }
        return results;
    }
}