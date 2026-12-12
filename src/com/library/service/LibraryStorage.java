package com.library.service;

import com.library.model.Book;
import com.library.model.EBook;
import com.library.model.LibraryItem;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Scanner;

public class LibraryStorage {

    private static final String HEADER = "Type,Title,Year,Author,Genre,FileSizeMB,Borrower";

    private LibraryStorage() {
    }

    public static class LoadResult {
        private final ArrayList<LibraryItem> items = new ArrayList<>();
        private final ArrayList<String> errors = new ArrayList<>();

        public ArrayList<LibraryItem> getItems() {
            return items;
        }

        public ArrayList<String> getErrors() {
            return errors;
        }
    }

    public static void save(Library library, File file) throws IOException {
        try (BufferedWriter out = new BufferedWriter(
                new FileWriter(file, StandardCharsets.UTF_8))) {
            out.write(HEADER);
            out.newLine();
            for (LibraryItem item : library.getAll()) {
                String line = toLine(item);
                if (line != null) {
                    out.write(line);
                    out.newLine();
                }
            }
        }
    }

    public static LoadResult load(File file) throws IOException {
        LoadResult result = new LoadResult();
        try (Scanner in = new Scanner(file, StandardCharsets.UTF_8)) {
            String first = in.hasNextLine() ? in.nextLine() : "";
            if (first.startsWith("\uFEFF")) {
                first = first.substring(1);
            }
            if (!first.trim().equals(HEADER)) {
                throw new IOException(
                        "This is not a valid library file (the header row is missing or wrong).");
            }

            int lineNumber = 1;
            while (in.hasNextLine()) {
                lineNumber++;
                String line = in.nextLine();
                if (line.trim().isEmpty()) {
                    continue;
                }
                try {
                    result.items.add(parseItem(line));
                } catch (IllegalArgumentException ex) {
                    result.errors.add("Line " + lineNumber + ": " + ex.getMessage());
                }
            }
        }
        return result;
    }

    private static String toLine(LibraryItem item) {
        if (item instanceof Book) {
            Book b = (Book) item;
            return String.join(",", "BOOK", quote(b.getTitle()),
                    String.valueOf(b.getYear()), quote(b.getAuthor()),
                    quote(b.getGenre()), "", quote(b.getBorrowerName()));
        }

        if (item instanceof EBook) {
            EBook e = (EBook) item;
            return String.join(",", "EBOOK", quote(e.getTitle()),
                    String.valueOf(e.getYear()), quote(e.getAuthor()),
                    quote(e.getGenre()), String.valueOf(e.getFileSizeMB()), "");
        }
        return null;
    }

    private static LibraryItem parseItem(String line) {
        ArrayList<String> f = parseCsvLine(line);
        if (f.size() != 7) {
            throw new IllegalArgumentException("Expected 7 fields but found " + f.size() + ".");
        }

        String type = f.get(0).trim().toUpperCase();
        String title = f.get(1);
        int year;

        try {
            year = Integer.parseInt(f.get(2).trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Year is not a whole number.");
        }

        String author = f.get(3);
        String genre = f.get(4);

        if (type.equals("BOOK")) {
            Book book = new Book(title, year, author, genre);
            String borrower = f.get(6).trim();
            if (!borrower.isEmpty()) {
                book.borrow(borrower);
            }
            return book;
        }

        if (type.equals("EBOOK")) {
            double size;
            try {
                size = Double.parseDouble(f.get(5).trim());
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("File size is not a number.");
            }
            return new EBook(title, year, author, genre, size);
        }

        throw new IllegalArgumentException("Unknown type \"" + f.get(0) + "\".");
    }

    private static String quote(String text) {
        String s = text.replace('\n', ' ').replace('\r', ' ');

        if (s.contains(",") || s.contains("\"")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }
    private static ArrayList<String> parseCsvLine(String line) {

        ArrayList<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();

        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        current.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    current.append(c);
                }
            } else if (c == '"') {
                inQuotes = true;
            } else if (c == ',') {
                fields.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        if (inQuotes) {
            throw new IllegalArgumentException("A quote is never closed.");
        }
        fields.add(current.toString());
        return fields;
    }
}