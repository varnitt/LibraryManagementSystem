import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * IssueBook manages the checkout of books to registered students.
 * Performs multi-table existence checks, ensures stock availability, 
 * and handles database updates inside a robust, transaction-safe block.
 */
public class IssueBook extends JDialog {

    private JTextField txtStudentId;
    private JTextField txtBookId;
    private JTextField txtIssueDate;
    private JButton btnIssue;
    private JButton btnCancel;

    public IssueBook(JFrame parent) {
        super(parent, "Issue Book to Student", true);
        setSize(420, 320);
        setLocationRelativeTo(parent);
        setResizable(false);

        // Main Panel
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(243, 244, 246));
        setContentPane(mainPanel);

        // Header Panel
        JPanel headerPanel = new JPanel(new GridBagLayout());
        headerPanel.setBackground(new Color(225, 29, 72)); // Rose/Red accent for checkouts
        headerPanel.setPreferredSize(new Dimension(420, 60));
        JLabel lblTitle = new JLabel("ISSUE BOOK");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(Color.WHITE);
        headerPanel.add(lblTitle);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Form Fields Grid
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(new EmptyBorder(20, 30, 20, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);

        // Student ID
        JLabel lblStudentId = new JLabel("Student ID:");
        lblStudentId.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.3;
        formPanel.add(lblStudentId, gbc);

        txtStudentId = new JTextField();
        txtStudentId.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtStudentId.setBorder(BorderFactory.createLineBorder(new Color(209, 213, 219), 1));
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 0.7;
        formPanel.add(txtStudentId, gbc);

        // Book ID
        JLabel lblBookId = new JLabel("Book ID:");
        lblBookId.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.3;
        formPanel.add(lblBookId, gbc);

        txtBookId = new JTextField();
        txtBookId.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtBookId.setBorder(BorderFactory.createLineBorder(new Color(209, 213, 219), 1));
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.weightx = 0.7;
        formPanel.add(txtBookId, gbc);

        // Issue Date (Auto locked to current system date)
        JLabel lblDate = new JLabel("Issue Date:");
        lblDate.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0.3;
        formPanel.add(lblDate, gbc);

        LocalDate today = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        txtIssueDate = new JTextField(today.format(formatter));
        txtIssueDate.setFont(new Font("Segoe UI", Font.BOLD, 14));
        txtIssueDate.setEditable(false);
        txtIssueDate.setBackground(new Color(243, 244, 246));
        txtIssueDate.setBorder(BorderFactory.createLineBorder(new Color(209, 213, 219), 1));
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.weightx = 0.7;
        formPanel.add(txtIssueDate, gbc);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // Action Buttons Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setBorder(new EmptyBorder(0, 0, 15, 0));

        btnIssue = new JButton("Issue Book");
        btnIssue.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnIssue.setForeground(Color.WHITE);
        btnIssue.setBackground(new Color(225, 29, 72)); // Rose/Red
        btnIssue.setPreferredSize(new Dimension(110, 35));
        btnIssue.setFocusPainted(false);
        btnIssue.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnCancel = new JButton("Cancel");
        btnCancel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnCancel.setForeground(new Color(75, 85, 99));
        btnCancel.setBackground(new Color(229, 231, 235));
        btnCancel.setPreferredSize(new Dimension(100, 35));
        btnCancel.setFocusPainted(false);
        btnCancel.setCursor(new Cursor(Cursor.HAND_CURSOR));

        buttonPanel.add(btnIssue);
        buttonPanel.add(btnCancel);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Event Handlers
        btnCancel.addActionListener(e -> dispose());
        btnIssue.addActionListener(e -> performBookIssue());
    }

    /**
     * Executes the main business logic and updates values within a single SQL Transaction.
     */
    private void performBookIssue() {
        String studentId = txtStudentId.getText().trim();
        String bookId = txtBookId.getText().trim();
        String dateStr = txtIssueDate.getText().trim();

        // 1. Validation - Empty fields not allowed
        if (studentId.isEmpty() || bookId.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                    "Both Student ID and Book ID fields are mandatory!", 
                    "Validation Error", 
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        Connection conn = DBConnection.getConnection();
        if (conn == null) {
            JOptionPane.showMessageDialog(this, "Database connection failure!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            // Disable Auto-Commit for safe Transaction execution
            conn.setAutoCommit(false);

            // 2. Validation - Student ID must exist in STUDENTS table
            String checkStudentSql = "SELECT COUNT(*) FROM students WHERE student_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(checkStudentSql)) {
                pstmt.setString(1, studentId);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next() && rs.getInt(1) == 0) {
                        JOptionPane.showMessageDialog(this, 
                                "Student ID '" + studentId + "' not found! Please check and try again.", 
                                "Validation Error", 
                                JOptionPane.WARNING_MESSAGE);
                        conn.rollback();
                        return;
                    }
                }
            }

            // 3. Validation - Book ID must exist in BOOKS table
            String checkBookSql = "SELECT quantity FROM books WHERE book_id = ?";
            int availableQuantity = -1;
            try (PreparedStatement pstmt = conn.prepareStatement(checkBookSql)) {
                pstmt.setString(1, bookId);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        availableQuantity = rs.getInt("quantity");
                    } else {
                        JOptionPane.showMessageDialog(this, 
        "Book ID '" + bookId + "' not found! Please check and try again.", 
        "Validation Error", 
        JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                }
            }

            // 4. Validation - Quantity check (ensure book is available)
            if (availableQuantity <= 0) {
                JOptionPane.showMessageDialog(this, 
                        "Requested Book is currently OUT OF STOCK!", 
                        "Stock Issue", 
                        JOptionPane.WARNING_MESSAGE);
                conn.rollback();
                return;
            }

            // 5. Validation - Check if this student has already checked out this book
            String checkDoubleIssueSql = "SELECT COUNT(*) FROM issued_books WHERE student_id = ? AND book_id = ? AND return_date IS NULL";
            try (PreparedStatement pstmt = conn.prepareStatement(checkDoubleIssueSql)) {
                pstmt.setString(1, studentId);
                pstmt.setString(2, bookId);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        JOptionPane.showMessageDialog(this, 
                                "This student has already issued this book and has not returned it yet!", 
                                "Double Issue Blocked", 
                                JOptionPane.WARNING_MESSAGE);
                        conn.rollback();
                        return;
                    }
                }
            }

            // 6. DB Update 1: Insert row in ISSUED_BOOKS table
            String insertIssueSql = "INSERT INTO issued_books (student_id, book_id, issue_date, return_date) VALUES (?, ?, ?, NULL)";
            try (PreparedStatement pstmt = conn.prepareStatement(insertIssueSql)) {
                pstmt.setString(1, studentId);
                pstmt.setString(2, bookId);
                pstmt.setDate(3, java.sql.Date.valueOf(dateStr));
                pstmt.executeUpdate();
            }

            // 7. DB Update 2: Decrement quantity from BOOKS table
            String updateQtySql = "UPDATE books SET quantity = quantity - 1 WHERE book_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(updateQtySql)) {
                pstmt.setString(1, bookId);
                pstmt.executeUpdate();
            }

            // If both updates succeeded, commit transaction
            conn.commit();
            
            JOptionPane.showMessageDialog(this, 
                    "Book successfully issued to Student ID " + studentId + "!", 
                    "Success", 
                    JOptionPane.INFORMATION_MESSAGE);
            
            dispose(); // Close form upon success

        } catch (SQLException ex) {
            // Rollback in case of database exception
            try {
                conn.rollback();
            } catch (SQLException rollbackEx) {
                rollbackEx.printStackTrace();
            }
            JOptionPane.showMessageDialog(this, 
                    "Operation failed: " + ex.getMessage(), 
                    "Database Error", 
                    JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        } finally {
            try {
                conn.setAutoCommit(true); // Restore default
                conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
