import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * AddBook provides a modal dialog form for adding a new book to the library database.
 * Includes complete input validations and prevents duplicate Book IDs.
 */
public class AddBook extends JDialog {

    private JTextField txtBookId;
    private JTextField txtTitle;
    private JTextField txtAuthor;
    private JComboBox<String> comboCategory;
    private JTextField txtQuantity;
    private JButton btnSave;
    private JButton btnCancel;

    public AddBook(JFrame parent) {
        super(parent, "Add New Book", true); // Create modal JDialog
        setSize(450, 400);
        setLocationRelativeTo(parent);
        setResizable(false);

        // Main Panel
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(243, 244, 246));
        setContentPane(mainPanel);

        // Header Panel
        JPanel headerPanel = new JPanel(new GridBagLayout());
        headerPanel.setBackground(new Color(13, 148, 136)); // Teal theme for adding items
        headerPanel.setPreferredSize(new Dimension(450, 60));
        JLabel lblTitle = new JLabel("ADD NEW BOOK");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(Color.WHITE);
        headerPanel.add(lblTitle);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Form fields layout
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(new EmptyBorder(20, 30, 20, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);

        // Book ID
        JLabel lblId = new JLabel("Book ID:");
        lblId.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.3;
        formPanel.add(lblId, gbc);

        txtBookId = new JTextField();
        txtBookId.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtBookId.setBorder(BorderFactory.createLineBorder(new Color(209, 213, 219), 1));
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 0.7;
        formPanel.add(txtBookId, gbc);

        // Title
        JLabel lblTitleField = new JLabel("Book Title:");
        lblTitleField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.3;
        formPanel.add(lblTitleField, gbc);

        txtTitle = new JTextField();
        txtTitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtTitle.setBorder(BorderFactory.createLineBorder(new Color(209, 213, 219), 1));
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.weightx = 0.7;
        formPanel.add(txtTitle, gbc);

        // Author
        JLabel lblAuthor = new JLabel("Author:");
        lblAuthor.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0.3;
        formPanel.add(lblAuthor, gbc);

        txtAuthor = new JTextField();
        txtAuthor.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtAuthor.setBorder(BorderFactory.createLineBorder(new Color(209, 213, 219), 1));
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.weightx = 0.7;
        formPanel.add(txtAuthor, gbc);

        // Category
        JLabel lblCategory = new JLabel("Category:");
        lblCategory.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 0.3;
        formPanel.add(lblCategory, gbc);

        String[] categories = {"Computer Science", "Fiction", "Science", "History", "Mathematics", "Others"};
        comboCategory = new JComboBox<>(categories);
        comboCategory.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        comboCategory.setBackground(Color.WHITE);
        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.weightx = 0.7;
        formPanel.add(comboCategory, gbc);

        // Quantity
        JLabel lblQty = new JLabel("Quantity:");
        lblQty.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.weightx = 0.3;
        formPanel.add(lblQty, gbc);

        txtQuantity = new JTextField();
        txtQuantity.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtQuantity.setBorder(BorderFactory.createLineBorder(new Color(209, 213, 219), 1));
        gbc.gridx = 1;
        gbc.gridy = 4;
        gbc.weightx = 0.7;
        formPanel.add(txtQuantity, gbc);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // Action Buttons Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setBorder(new EmptyBorder(0, 0, 15, 0));

        btnSave = new JButton("Save");
        btnSave.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnSave.setForeground(Color.WHITE);
        btnSave.setBackground(new Color(13, 148, 136)); // Teal
        btnSave.setPreferredSize(new Dimension(100, 35));
        btnSave.setFocusPainted(false);
        btnSave.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnCancel = new JButton("Cancel");
        btnCancel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnCancel.setForeground(new Color(75, 85, 99));
        btnCancel.setBackground(new Color(229, 231, 235));
        btnCancel.setPreferredSize(new Dimension(100, 35));
        btnCancel.setFocusPainted(false);
        btnCancel.setCursor(new Cursor(Cursor.HAND_CURSOR));

        buttonPanel.add(btnSave);
        buttonPanel.add(btnCancel);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Event Handlers
        btnCancel.addActionListener(e -> dispose());
        btnSave.addActionListener(e -> saveBook());
    }

    /**
     * Gathers inputs, runs strict field validation, checks database for duplicate ID,
     * and performs INSERT.
     */
    private void saveBook() {
        String bookId = txtBookId.getText().trim();
        String title = txtTitle.getText().trim();
        String author = txtAuthor.getText().trim();
        String category = (String) comboCategory.getSelectedItem();
        String qtyStr = txtQuantity.getText().trim();

        // 1. Validation - Empty fields not allowed
        if (bookId.isEmpty() || title.isEmpty() || author.isEmpty() || qtyStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                    "All fields are mandatory. Please fill in all details!", 
                    "Validation Error", 
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 2. Validation - Quantity cannot be negative, must be integer
        int quantity = 0;
        try {
            quantity = Integer.parseInt(qtyStr);
            if (quantity < 0) {
                JOptionPane.showMessageDialog(this, 
                        "Quantity cannot be negative!", 
                        "Validation Error", 
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, 
                    "Quantity must be a valid non-negative integer!", 
                    "Validation Error", 
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        Connection conn = DBConnection.getConnection();
        if (conn == null) {
            JOptionPane.showMessageDialog(this, 
                    "Database connection failure!", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            // 3. Validation - Duplicate book IDs not allowed
            String checkSql = "SELECT COUNT(*) FROM books WHERE book_id = ?";
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setString(1, bookId);
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        JOptionPane.showMessageDialog(this, 
                                "Book ID '" + bookId + "' already exists! Duplicate IDs are not allowed.", 
                                "Validation Error", 
                                JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                }
            }

            // 4. JDBC Insert Operation using PreparedStatement
            String insertSql = "INSERT INTO books (book_id, title, author, category, quantity) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(insertSql)) {
                pstmt.setString(1, bookId);
                pstmt.setString(2, title);
                pstmt.setString(3, author);
                pstmt.setString(4, category);
                pstmt.setInt(5, quantity);

                int rowsAffected = pstmt.executeUpdate();
                if (rowsAffected > 0) {
                    JOptionPane.showMessageDialog(this, 
                            "Book successfully added to the database!", 
                            "Success", 
                            JOptionPane.INFORMATION_MESSAGE);
                    dispose(); // Close form upon success
                } else {
                    JOptionPane.showMessageDialog(this, 
                            "Failed to add book. Please try again.", 
                            "Error", 
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, 
                    "Database operation failed: " + ex.getMessage(), 
                    "Database Error", 
                    JOptionPane.ERROR_MESSAGE);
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
