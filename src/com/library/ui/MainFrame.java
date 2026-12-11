package com.library.ui;

import com.library.service.Library;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import com.library.model.Book;
import com.library.model.Borrowable;
import com.library.model.LibraryItem;
import java.util.ArrayList;

public class MainFrame extends JFrame {
    private final Library library = new Library();
    private final JTextField titleField = new JTextField();
    private final JTextField authorField = new JTextField();
    private final JTextField yearField = new JTextField();
    private final JComboBox<String> genreCombo = new JComboBox<>(new String[]{
            "Fiction", "Non-Fiction", "Sci-Fi", "Fantasy", "Mystery",
            "Romance", "Biography", "History", "Other"});

    private final JTextField searchField = new JTextField(15);

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID", "Title", "Author", "Year", "Genre", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);
    private final JButton addButton = new JButton("Add");
    private final JButton editButton = new JButton("Edit");
    private final JButton deleteButton = new JButton("Delete");
    private final JButton borrowButton = new JButton("Borrow");
    private final JButton returnButton = new JButton("Return");
    private final JButton searchButton = new JButton("Search");
    private final JButton clearButton = new JButton("Clear");

    public MainFrame() {
        setTitle("Veniegas' Library Manager");
        setSize(900, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        getRootPane().setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.removeColumn(table.getColumnModel().getColumn(0));

        add(buildFormPanel(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buildButtonPanel(), BorderLayout.SOUTH);
        setupListeners();
        refreshTable();
    }
    private JPanel buildFormPanel() {
        JPanel form = new JPanel(new GridLayout(4, 2, 5, 5));
        form.setBorder(BorderFactory.createTitledBorder("Book Details"));
        form.add(new JLabel("Title:"));
        form.add(titleField);
        form.add(new JLabel("Author:"));
        form.add(authorField);
        form.add(new JLabel("Year:"));
        form.add(yearField);
        form.add(new JLabel("Genre:"));
        form.add(genreCombo);
        return form;
    }
    private JPanel buildButtonPanel() {
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        actions.add(addButton);
        actions.add(editButton);
        actions.add(deleteButton);
        actions.add(borrowButton);
        actions.add(returnButton);
        JPanel search = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        search.add(new JLabel("Search (title or author):"));
        search.add(searchField);
        search.add(searchButton);
        search.add(clearButton);

        JPanel south = new JPanel(new GridLayout(2, 1));
        south.add(actions);
        south.add(search);
        return south;
    }
    private void refreshTable() {
        showItems(library.getAll());
    }
    private void showItems(ArrayList<LibraryItem> items) {
        tableModel.setRowCount(0);
        for (LibraryItem item : items) {
            tableModel.addRow(toRow(item));
        }
    }
    private Object[] toRow(LibraryItem item) {
        String author = "-";
        String genre = "-";
        if (item instanceof Book) {
            Book book = (Book) item;
            author = book.getAuthor();
            genre = book.getGenre();
        }
        String status = "-";
        if (item instanceof Borrowable) {
            status = ((Borrowable) item).isBorrowed() ? "Borrowed" : "Available";
        }
        return new Object[]{item.getId(), item.getTitle(), author,
                item.getYear(), genre, status};
    }
    private void setupListeners() {
        addButton.addActionListener(e -> addItem());
    }
    private void addItem() {
        String title = titleField.getText().trim();
        String author = authorField.getText().trim();
        String yearText = yearField.getText().trim();
        String genre = (String) genreCombo.getSelectedItem();

        int year;

        try {
            year = Integer.parseInt(yearText);
        } catch (NumberFormatException ex) {
            showError("Year must be a whole number (for example 1967).");
            return;
        }
        try {
            Book book = new Book(title, year, author, genre);
            library.add(book);
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
            return;
        }
        refreshTable();
        clearForm();
    }
    private void clearForm() {
        titleField.setText("");
        authorField.setText("");
        yearField.setText("");
        genreCombo.setSelectedIndex(0);
        titleField.requestFocus();
    }
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Invalid Input", JOptionPane.ERROR_MESSAGE);
    }
}