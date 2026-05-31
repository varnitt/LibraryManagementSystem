import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * ViewBooks provides a fully integrated management interface for books.
 * Displays all records in a custom JTable, allows unified searching by ID or Title,
 * and features an interactive editing panel to update or delete selected records.
 */
public class ViewBooks extends JDialog {

    private JTable tableBooks;
    private DefaultTableModel tableModel;
    private JTextField txtSearch;
    private JButton btnSearch;
    private JButton btnClearSearch;

    // Fields in the Editing Panel
    private JTextField txtBookId;
    private JTextField txtTitle;
    private JTextField txtAuthor;
    private JComboBox<String> comboCategory;
    private JTextField txtQuantity;

    private JButton btnUpdate;
    private JButton btnDelete;

    public ViewBooks(JFrame parent) {
        super(parent, "Manage Books", true);
        setSize(850, 550);
        setLocationRelativeTo(parent);
        setMinimumSize(new Dimension(800, 500));

        // Main Container
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(243, 244, 246));
        setContentPane(mainPanel);

        // Header Panel
        JPanel headerPanel = new JPanel(new GridBagLayout());
        headerPanel.setBackground(new Color(30, 58, 138)); // Deep Royal Blue
        headerPanel.setPreferredSize(new Dimension(850, 60));
        JLabel lblHeader = new JLabel("BOOK DIRECTORY & INVENTORY");
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblHeader.setForeground(Color.WHITE);
        headerPanel.add(lblHeader);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Center Split Panel (Top: Search & Table, Bottom: Editor Form)
        JPanel centerPanel = new JPanel(new BorderLayout(0, 10));
        centerPanel.setBackground(new Color(243, 244, 246));
        centerPanel.setBorder(new EmptyBorder(15, 20, 15, 20));
        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // 1. Search Bar Panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        searchPanel.setBackground(new Color(243, 244, 246));

        JLabel lblSearch = new JLabel("Search Book:");
        lblSearch.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblSearch.setForeground(new Color(75, 85, 99));
        searchPanel.add(lblSearch);

        txtSearch = new JTextField(25);
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtSearch.setBorder(BorderFactory.createLineBorder(new Color(209, 213, 219), 1));
        searchPanel.add(txtSearch);

        btnSearch = new JButton("Search");
        btnSearch.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnSearch.setBackground(new Color(13, 148, 136));
        btnSearch.setForeground(Color.WHITE);
        btnSearch.setPreferredSize(new Dimension(80, 26));
        btnSearch.setFocusPainted(false);
        btnSearch.setCursor(new Cursor(Cursor.HAND_CURSOR));
        searchPanel.add(btnSearch);

        btnClearSearch = new JButton("Reset");
        btnClearSearch.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnClearSearch.setBackground(new Color(229, 231, 235));
        btnClearSearch.setForeground(new Color(75, 85, 99));
        btnClearSearch.setPreferredSize(new Dimension(80, 26));
        btnClearSearch.setFocusPainted(false);
        btnClearSearch.setCursor(new Cursor(Cursor.HAND_CURSOR));
        searchPanel.add(btnClearSearch);

        centerPanel.add(searchPanel, BorderLayout.NORTH);

        // 2. JTable Panel
        String[] columnNames = {"Book ID", "Title", "Author", "Category", "Quantity"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Cell is not editable directly in JTable
            }
        };

        tableBooks = new JTable(tableModel);
        tableBooks.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tableBooks.setRowHeight(25);
        tableBooks.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tableBooks.getTableHeader().setBackground(new Color(229, 231, 235));
        tableBooks.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(tableBooks);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(209, 213, 219), 1));
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        // 3. Bottom Panel (Interactive Editing Fields + Actions)
        JPanel bottomEditorPanel = new JPanel(new BorderLayout());
        bottomEditorPanel.setBackground(Color.WHITE);
        bottomEditorPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(229, 231, 235), 1),
                new EmptyBorder(15, 20, 15, 20)
        ));

        JLabel lblEditorTitle = new JLabel("EDIT / DELETE SELECTED BOOK DETAILS");
        lblEditorTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblEditorTitle.setForeground(new Color(17, 24, 39));
        lblEditorTitle.setBorder(new EmptyBorder(0, 0, 10, 0));
        bottomEditorPanel.add(lblEditorTitle, BorderLayout.NORTH);

        JPanel fieldsGrid = new JPanel(new GridLayout(2, 5, 12, 10));
        fieldsGrid.setBackground(Color.WHITE);

        // Row 1 elements
        JLabel lblBookId = new JLabel("Book ID (Lock):");
        lblBookId.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtBookId = new JTextField();
        txtBookId.setFont(new Font("Segoe UI", Font.BOLD, 12));
        txtBookId.setEditable(false);
        txtBookId.setBackground(new Color(243, 244, 246));
        txtBookId.setBorder(BorderFactory.createLineBorder(new Color(209, 213, 219), 1));

        JLabel lblTitleField = new JLabel("Book Title:");
        lblTitleField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtTitle = new JTextField();
        txtTitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtTitle.setBorder(BorderFactory.createLineBorder(new Color(209, 213, 219), 1));

        JLabel lblAuthorField = new JLabel("Author:");
        lblAuthorField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtAuthor = new JTextField();
        txtAuthor.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtAuthor.setBorder(BorderFactory.createLineBorder(new Color(209, 213, 219), 1));

        // Row 2 elements
        JLabel lblCatField = new JLabel("Category:");
        lblCatField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        String[] categories = {"Computer Science", "Fiction", "Science", "History", "Mathematics", "Others"};
        comboCategory = new JComboBox<>(categories);
        comboCategory.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        comboCategory.setBackground(Color.WHITE);

        JLabel lblQtyField = new JLabel("Quantity:");
        lblQtyField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtQuantity = new JTextField();
        txtQuantity.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtQuantity.setBorder(BorderFactory.createLineBorder(new Color(209, 213, 219), 1));

        // Populate fieldsGrid
        fieldsGrid.add(lblBookId);
        fieldsGrid.add(txtBookId);
        fieldsGrid.add(lblTitleField);
        fieldsGrid.add(txtTitle);
        fieldsGrid.add(lblAuthorField);
        fieldsGrid.add(txtAuthor);
        fieldsGrid.add(lblCatField);
        fieldsGrid.add(comboCategory);
        fieldsGrid.add(lblQtyField);
        fieldsGrid.add(txtQuantity);

        bottomEditorPanel.add(fieldsGrid, BorderLayout.CENTER);

        // Edit Actions Panel (Right side of Editor Panel)
        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        actionsPanel.setBackground(Color.WHITE);

        btnUpdate = new JButton("Update");
        btnUpdate.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnUpdate.setBackground(new Color(13, 148, 136)); // Teal
        btnUpdate.setForeground(Color.WHITE);
        btnUpdate.setPreferredSize(new Dimension(95, 30));
        btnUpdate.setFocusPainted(false);
        btnUpdate.setEnabled(false); // Enable only when table row is selected
        btnUpdate.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnDelete = new JButton("Delete");
        btnDelete.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnDelete.setBackground(new Color(225, 29, 72)); // Rose/Red
        btnDelete.setForeground(Color.WHITE);
        btnDelete.setPreferredSize(new Dimension(95, 30));
        btnDelete.setFocusPainted(false);
        btnDelete.setEnabled(false);
        btnDelete.setCursor(new Cursor(Cursor.HAND_CURSOR));

        actionsPanel.add(btnUpdate);
        actionsPanel.add(btnDelete);
        bottomEditorPanel.add(actionsPanel, BorderLayout.SOUTH);

        centerPanel.add(bottomEditorPanel, BorderLayout.SOUTH);

        // Load initial records
        loadBooksData("");

        // Selection Listener - Populate fields when user selects a JTable row
        tableBooks.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    int selectedRow = tableBooks.getSelectedRow();
                    if (selectedRow != -1) {
                        txtBookId.setText(tableBooks.getValueAt(selectedRow, 0).toString());
                        txtTitle.setText(tableBooks.getValueAt(selectedRow, 1).toString());
                        txtAuthor.setText(tableBooks.getValueAt(selectedRow, 2).toString());
                        comboCategory.setSelectedItem(tableBooks.getValueAt(selectedRow, 3).toString());
                        txtQuantity.setText(tableBooks.getValueAt(selectedRow, 4).toString());

                        btnUpdate.setEnabled(true);
                        btnDelete.setEnabled(true);
                    } else {
                        clearEditorFields();
                    }
                }
            }
        });

        // Event Handlers for buttons
        btnSearch.addActionListener(e -> performSearch());
        txtSearch.addActionListener(e -> performSearch());
        btnClearSearch.addActionListener(e -> {
            txtSearch.setText("");
            loadBooksData("");
            clearEditorFields();
        });

        btnUpdate.addActionListener(e -> updateBookDetails());
        btnDelete.addActionListener(e -> deleteBookRecord());
    }

    /**
     * Resets the input text fields in the editor panel and disables action buttons.
     */
    private void clearEditorFields() {
        txtBookId.setText("");
        txtTitle.setText("");
        txtAuthor.setText("");
        comboCategory.setSelectedIndex(0);
        txtQuantity.setText("");
        btnUpdate.setEnabled(false);
        btnDelete.setEnabled(false);
    }

    /**
     * Executes SELECT * on books table. If query string is active, filters by ID/Title.
     */
    private void loadBooksData(String query) {
        // Clear previous rows
        tableModel.setRowCount(0);

        Connection conn = DBConnection.getConnection();
        if (conn == null) {
            JOptionPane.showMessageDialog(this, "Database connection failure!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String sql = "SELECT * FROM books";
        if (!query.isEmpty()) {
            sql += " WHERE book_id LIKE ? OR title LIKE ?";
        }

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if (!query.isEmpty()) {
                pstmt.setString(1, "%" + query + "%");
                pstmt.setString(2, "%" + query + "%");
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Object[] row = {
                            rs.getString("book_id"),
                            rs.getString("title"),
                            rs.getString("author"),
                            rs.getString("category"),
                            rs.getInt("quantity")
                    };
                    tableModel.addRow(row);
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        } finally {
            try {
                conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * Gathers search bar query and loads data.
     */
    private void performSearch() {
        String query = txtSearch.getText().trim();
        loadBooksData(query);
        clearEditorFields();
    }

    /**
     * Performs validations on editing form fields, executing an UPDATE command.
     */
    private void updateBookDetails() {
        String bookId = txtBookId.getText().trim();
        String title = txtTitle.getText().trim();
        String author = txtAuthor.getText().trim();
        String category = (String) comboCategory.getSelectedItem();
        String qtyStr = txtQuantity.getText().trim();

        // 1. Validation - Empty fields not allowed
        if (bookId.isEmpty() || title.isEmpty() || author.isEmpty() || qtyStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Fields cannot be empty during updates!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 2. Validation - Quantity cannot be negative, must be integer
        int quantity = 0;
        try {
            quantity = Integer.parseInt(qtyStr);
            if (quantity < 0) {
                JOptionPane.showMessageDialog(this, "Quantity cannot be negative!", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Quantity must be a valid non-negative integer!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Connection conn = DBConnection.getConnection();
        if (conn == null) {
            JOptionPane.showMessageDialog(this, "Database connection failure!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String sql = "UPDATE books SET title = ?, author = ?, category = ?, quantity = ? WHERE book_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, title);
            pstmt.setString(2, author);
            pstmt.setString(3, category);
            pstmt.setInt(4, quantity);
            pstmt.setString(5, bookId);

            int rowsUpdated = pstmt.executeUpdate();
            if (rowsUpdated > 0) {
                JOptionPane.showMessageDialog(this, "Book details successfully updated!", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadBooksData(txtSearch.getText().trim()); // Reload current view
                clearEditorFields();
            } else {
                JOptionPane.showMessageDialog(this, "Book ID not found in database.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database update operation failed: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        } finally {
            try {
                conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * Confirms deletion, then executes SQL DELETE command for the selected Book ID.
     */
    private void deleteBookRecord() {
        String bookId = txtBookId.getText().trim();
        if (bookId.isEmpty()) return;

        int confirm = JOptionPane.showConfirmDialog(this, 
                "Are you absolutely sure you want to delete book '" + bookId + "'?\n" +
                "Warning: This will also cascade delete all active issues of this book!", 
                "Confirm Deletion", 
                JOptionPane.YES_NO_OPTION, 
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            Connection conn = DBConnection.getConnection();
            if (conn == null) {
                JOptionPane.showMessageDialog(this, "Database connection failure!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String sql = "DELETE FROM books WHERE book_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, bookId);

                int rowsDeleted = pstmt.executeUpdate();
                if (rowsDeleted > 0) {
                    JOptionPane.showMessageDialog(this, "Book successfully deleted from database!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    loadBooksData(txtSearch.getText().trim());
                    clearEditorFields();
                } else {
                    JOptionPane.showMessageDialog(this, "Book ID not found.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Database delete operation failed: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            } finally {
                try {
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
