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
 * ReturnBook manages the returns of books checked out by students.
 * Queries active checkout transactions and updates inventory levels
 * inside an SQL transaction block.
 */
public class ReturnBook extends JDialog {

    private JTextField txtStudentId;
    private JTextField txtBookId;
    private JTextField txtReturnDate;
    private JButton btnReturn;
    private JButton btnCancel;

    public ReturnBook(JFrame parent) {
        super(parent, "Return Issued Book", true);
        setSize(420, 320);
        setLocationRelativeTo(parent);
        setResizable(false);

        // Main Panel
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(243, 244, 246));
        setContentPane(mainPanel);

        // Header Panel
        JPanel headerPanel = new JPanel(new GridBagLayout());
        headerPanel.setBackground(new Color(30, 58, 138)); // Deep Royal Blue
        headerPanel.setPreferredSize(new Dimension(420, 60));
        JLabel lblTitle = new JLabel("RETURN BOOK");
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

        // Return Date (Auto locked to current system date)
        JLabel lblDate = new JLabel("Return Date:");
        lblDate.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0.3;
        formPanel.add(lblDate, gbc);

        LocalDate today = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        txtReturnDate = new JTextField(today.format(formatter));
        txtReturnDate.setFont(new Font("Segoe UI", Font.BOLD, 14));
        txtReturnDate.setEditable(false);
        txtReturnDate.setBackground(new Color(243, 244, 246));
        txtReturnDate.setBorder(BorderFactory.createLineBorder(new Color(209, 213, 219), 1));
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.weightx = 0.7;
        formPanel.add(txtReturnDate, gbc);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // Action Buttons Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setBorder(new EmptyBorder(0, 0, 15, 0));

        btnReturn = new JButton("Return Book");
        btnReturn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnReturn.setForeground(Color.WHITE);
        btnReturn.setBackground(new Color(30, 58, 138)); // Deep Royal Blue
        btnReturn.setPreferredSize(new Dimension(120, 35));
        btnReturn.setFocusPainted(false);
        btnReturn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnCancel = new JButton("Cancel");
        btnCancel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnCancel.setForeground(new Color(75, 85, 99));
        btnCancel.setBackground(new Color(229, 231, 235));
        btnCancel.setPreferredSize(new Dimension(100, 35));
        btnCancel.setFocusPainted(false);
        btnCancel.setCursor(new Cursor(Cursor.HAND_CURSOR));

        buttonPanel.add(btnReturn);
        buttonPanel.add(btnCancel);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Event Handlers
        btnCancel.addActionListener(e -> dispose());
        btnReturn.addActionListener(e -> performBookReturn());
    }

    /**
     * Finds active issue ID, performs updates inside a secure SQL Transaction block.
     */
    private void performBookReturn() {
        String studentId = txtStudentId.getText().trim();
        String bookId = txtBookId.getText().trim();
        String returnDateStr = txtReturnDate.getText().trim();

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

            // 2. Verification - Locate active checkout record
            String findIssueSql = "SELECT issue_id FROM issued_books WHERE student_id = ? AND book_id = ? AND return_date IS NULL LIMIT 1";
            int activeIssueId = -1;
            try (PreparedStatement pstmt = conn.prepareStatement(findIssueSql)) {
                pstmt.setString(1, studentId);
                pstmt.setString(2, bookId);

                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        activeIssueId = rs.getInt("issue_id");
                    }
                }
            }

            // 3. Validation - Active checkout check
            if (activeIssueId == -1) {
                JOptionPane.showMessageDialog(this, 
                        "No active issue record found for Student ID '" + studentId + "' and Book ID '" + bookId + "'.\n" +
                        "Please verify the details.", 
                        "Record Not Found", 
                        JOptionPane.WARNING_MESSAGE);
                conn.rollback();
                return;
            }

            // 4. DB Update 1: Set return date in ISSUED_BOOKS table
            String updateIssueSql = "UPDATE issued_books SET return_date = ? WHERE issue_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(updateIssueSql)) {
                pstmt.setDate(1, java.sql.Date.valueOf(returnDateStr));
                pstmt.setInt(2, activeIssueId);
                pstmt.executeUpdate();
            }

            // 5. DB Update 2: Increment book quantity in BOOKS table
            String updateQtySql = "UPDATE books SET quantity = quantity + 1 WHERE book_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(updateQtySql)) {
                pstmt.setString(1, bookId);
                pstmt.executeUpdate();
            }

            // Commit transaction
            conn.commit();

            JOptionPane.showMessageDialog(this, 
                    "Book successfully returned! Inventory updated.", 
                    "Success", 
                    JOptionPane.INFORMATION_MESSAGE);
            
            dispose(); // Close form upon success

        } catch (SQLException ex) {
            // Rollback on database exception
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
