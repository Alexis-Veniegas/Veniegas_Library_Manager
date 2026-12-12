package com.library.ui;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import com.library.service.Library;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import com.library.model.Book;
import com.library.model.EBook;
import com.library.model.Borrowable;
import com.library.model.LibraryItem;
import java.util.ArrayList;

public class MainFrame extends JFrame {
    private final Library library = new Library();
    private final JComboBox<String> typeCombo = new JComboBox<>(new String[]{"Book", "E-Book"});
    private final JTextField titleField = new JTextField();
    private final JTextField authorField = new JTextField();
    private final JTextField yearField = new JTextField();
    private final JComboBox<String> genreCombo = new JComboBox<>(new String[]{
            "Fiction", "Non-Fiction", "Sci-Fi", "Fantasy", "Mystery",
            "Romance", "Biography", "History", "Other"});
    private final JTextField fileSizeField = new JTextField();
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
        setSize(900, 680);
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
        updateFormForType();
        refreshTable();
    }
    private JPanel buildFormPanel() {
        JPanel form = new JPanel(new GridLayout(6, 2, 5, 5));
        form.setBorder(BorderFactory.createTitledBorder("Item Details"));
        form.add(new JLabel("Type:"));
        form.add(typeCombo);
        form.add(new JLabel("Title:"));
        form.add(titleField);
        form.add(new JLabel("Author:"));
        form.add(authorField);
        form.add(new JLabel("Year:"));
        form.add(yearField);
        form.add(new JLabel("Genre:"));
        form.add(genreCombo);
        form.add(new JLabel("File size (MB):"));
        form.add(fileSizeField);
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
        showItems(library.search(searchField.getText()));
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
        } else if (item instanceof EBook) {
            EBook ebook = (EBook) item;
            author = ebook.getAuthor();
            genre = ebook.getGenre();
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
        editButton.addActionListener(e -> editItem());
        deleteButton.addActionListener(e -> deleteItem());
        searchButton.addActionListener(e -> searchItems());
        searchField.addActionListener(e -> searchItems());
        clearButton.addActionListener(e -> clearSearch());
        borrowButton.addActionListener(e -> borrowItem());
        returnButton.addActionListener(e -> returnItem());
        typeCombo.addActionListener(e -> updateFormForType());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillFormFromSelection();
            }
        });
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.rowAtPoint(e.getPoint()) != -1) {
                    showDetails();
                }
            }
        });
    }
    private void addItem() {
        String title = titleField.getText().trim();
        String author = authorField.getText().trim();
        String genre = (String) genreCombo.getSelectedItem();
        Integer year = readYear();
        if (year == null) {
            return;
        }
        try {
            LibraryItem item;
            if (isEBookSelected()) {
                Double size = readFileSize();
                if (size == null) {
                    return;
                }
                item = new EBook(title, year, author, genre, size);
            } else {
                item = new Book(title, year, author, genre);
            }
            library.add(item);
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
            return;
        }
        searchField.setText("");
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
    private LibraryItem getSelectedItem() {
        int viewRow = table.getSelectedRow();
        if (viewRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a row first.",
                    "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        int id = (int) tableModel.getValueAt(modelRow, 0);
        return library.getById(id);
    }
    private void fillFormFromSelection() {
        int viewRow = table.getSelectedRow();
        if (viewRow == -1) {
            return;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        int id = (int) tableModel.getValueAt(modelRow, 0);
        LibraryItem item = library.getById(id);
        if (item == null) {
            return;
        }
        if (item instanceof Book) {
            Book book = (Book) item;
            typeCombo.setSelectedItem("Book");
            authorField.setText(book.getAuthor());
            genreCombo.setSelectedItem(book.getGenre());
        } else if (item instanceof EBook) {
            EBook ebook = (EBook) item;
            typeCombo.setSelectedItem("E-Book");
            authorField.setText(ebook.getAuthor());
            genreCombo.setSelectedItem(ebook.getGenre());
            fileSizeField.setText(String.valueOf(ebook.getFileSizeMB()));
        }
        titleField.setText(item.getTitle());
        yearField.setText(String.valueOf(item.getYear()));
    }
    private void editItem() {
        LibraryItem selected = getSelectedItem();
        if (selected == null) {
            return;
        }
        if ((selected instanceof EBook) != isEBookSelected()) {
            showError("The Type in the form must match the selected item.");
            return;
        }
        Integer year = readYear();
        if (year == null) {
            return;
        }
        String title = titleField.getText().trim();
        String author = authorField.getText().trim();
        String genre = (String) genreCombo.getSelectedItem();
        try {
            boolean updated;
            if (selected instanceof EBook) {
                Double size = readFileSize();
                if (size == null) {
                    return;
                }
                updated = library.updateEBook(selected.getId(), title, year,
                        author, genre, size);
            } else {
                updated = library.update(selected.getId(), title, year, author, genre);
            }
            if (!updated) {
                showError("The item could not be updated.");
                return;
            }
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
            return;
        }
        refreshTable();
        clearForm();
    }
    private void deleteItem() {
        LibraryItem selected = getSelectedItem();
        if (selected == null) {
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "Delete \"" + selected.getTitle() + "\"?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            library.remove(selected.getId());
            refreshTable();
            clearForm();
        }
    }
    private void searchItems() {
        refreshTable();

        String keyword = searchField.getText().trim();
        if (tableModel.getRowCount() == 0 && !keyword.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No items match \"" + keyword + "\".",
                    "No Results", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    private void clearSearch() {
        searchField.setText("");
        refreshTable();
    }
    private void borrowItem() {
        LibraryItem selected = getSelectedItem();
        if (selected == null) {
            return;
        }
        if (!(selected instanceof Borrowable)) {
            JOptionPane.showMessageDialog(this,
                    "\"" + selected.getTitle() + "\" cannot be borrowed.",
                    "Not Borrowable", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Borrowable item = (Borrowable) selected;
        if (item.isBorrowed()) {
            JOptionPane.showMessageDialog(this,
                    "\"" + selected.getTitle() + "\" is already borrowed.",
                    "Already Borrowed", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String name = JOptionPane.showInputDialog(this,
                "Borrower's name:", "Borrow Item", JOptionPane.QUESTION_MESSAGE);
        if (name == null) {
            return;
        }
        try {
            item.borrow(name);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            showError(ex.getMessage());
            return;
        }
        refreshTable();
        clearForm();
    }
    private void returnItem() {
        LibraryItem selected = getSelectedItem();
        if (selected == null) {
            return;
        }
        if (!(selected instanceof Borrowable)) {
            JOptionPane.showMessageDialog(this,
                    "\"" + selected.getTitle() + "\" cannot be borrowed or returned.",
                    "Not Borrowable", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Borrowable item = (Borrowable) selected;
        if (!item.isBorrowed()) {
            JOptionPane.showMessageDialog(this,
                    "\"" + selected.getTitle() + "\" is not currently borrowed.",
                    "Not Borrowed", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        item.returnItem();
        refreshTable();
        clearForm();
    }
    private void showDetails() {
        LibraryItem item = getSelectedItem();
        if (item == null) {
            return;
        }
        JOptionPane.showMessageDialog(this, item.getDetails(),
                "Item Details", JOptionPane.INFORMATION_MESSAGE);
    }
    private boolean isEBookSelected() {
        return "E-Book".equals(typeCombo.getSelectedItem());
    }
    private void updateFormForType() {
        boolean ebook = isEBookSelected();
        fileSizeField.setEnabled(ebook);
        if (!ebook) {
            fileSizeField.setText("");
        }
    }
    private Double readFileSize() {
        try {
            return Double.parseDouble(fileSizeField.getText().trim());
        } catch (NumberFormatException ex) {
            showError("File size must be a number (for example 4.5).");
            return null;
        }
    }
    private Integer readYear() {
        try {
            return Integer.parseInt(yearField.getText().trim());
        } catch (NumberFormatException ex) {
            showError("Year must be a whole number (for example 1999).");
            return null;
        }
    }
}