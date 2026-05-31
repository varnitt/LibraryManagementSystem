import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * StudentForm provides an integrated interface to manage student records.
 * Left Panel: Interactive Form to register new students with phone & duplicate ID validation.
 * Right Panel: Directory showing students in a JTable with filtering/search functionality.
 */
public class StudentForm extends JDialog {

    // Left Panel - Add Fields
    private JTextField txtAddId;
    private JTextField txtAddName;
    private JTextField txtAddPhone;
    private JButton btnAdd;

    // Right Panel - Search & Table
    private JTextField txtSearch;
    private JButton btnSearch;
    private JButton btnResetSearch;
    private JTable tableStudents;
    private DefaultTableModel tableModel;

    public StudentForm(JFrame parent) {
        super(parent, "Student Management", true);
        setSize(850, 500);
        setLocationRelativeTo(parent);
        setMinimumSize(new Dimension(800, 450));

        // Main Container
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(243, 244, 246));
        setContentPane(mainPanel);

        // Header Panel
        JPanel headerPanel = new JPanel(new GridBagLayout());
        headerPanel.setBackground(new Color(30, 58, 138)); // Deep Royal Blue
        headerPanel.setPreferredSize(new Dimension(850, 60));
        JLabel lblHeader = new JLabel("STUDENT REGISTRATION & DIRECTORY");
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblHeader.setForeground(Color.WHITE);
        headerPanel.add(lblHeader);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Center Split Container
        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        centerPanel.setBackground(new Color(243, 244, 246));
        centerPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // ==========================================
        // LEFT PANEL - Registration Form
        // ==========================================
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBackground(Color.WHITE);
        leftPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(229, 231, 235), 1),
                new EmptyBorder(20, 20, 20, 20)
        ));

        JLabel lblAddTitle = new JLabel("REGISTER NEW STUDENT");
        lblAddTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblAddTitle.setForeground(new Color(17, 24, 39));
        lblAddTitle.setBorder(new EmptyBorder(0, 0, 15, 0));
        leftPanel.add(lblAddTitle, BorderLayout.NORTH);

        JPanel fieldsPanel = new JPanel(new GridBagLayout());
        fieldsPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 8, 8, 8);

        // ID Label & Field
        JLabel lblId = new JLabel("Student ID:");
        lblId.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.3;
        fieldsPanel.add(lblId, gbc);

        txtAddId = new JTextField();
        txtAddId.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtAddId.setBorder(BorderFactory.createLineBorder(new Color(209, 213, 219), 1));
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 0.7;
        fieldsPanel.add(txtAddId, gbc);

        // Name Label & Field
        JLabel lblName = new JLabel("Full Name:");
        lblName.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.3;
        fieldsPanel.add(lblName, gbc);

        txtAddName = new JTextField();
        txtAddName.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtAddName.setBorder(BorderFactory.createLineBorder(new Color(209, 213, 219), 1));
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.weightx = 0.7;
        fieldsPanel.add(txtAddName, gbc);

        // Phone Label & Field
        JLabel lblPhone = new JLabel("Phone (10 digits):");
        lblPhone.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0.3;
        fieldsPanel.add(lblPhone, gbc);

        txtAddPhone = new JTextField();
        txtAddPhone.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtAddPhone.setBorder(BorderFactory.createLineBorder(new Color(209, 213, 219), 1));
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.weightx = 0.7;
        fieldsPanel.add(txtAddPhone, gbc);

        leftPanel.add(fieldsPanel, BorderLayout.CENTER);

        // Add Button
        JPanel leftButtonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        leftButtonPanel.setBackground(Color.WHITE);
        leftButtonPanel.setBorder(new EmptyBorder(10, 0, 0, 0));

        btnAdd = new JButton("Register Student");
        btnAdd.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnAdd.setForeground(Color.WHITE);
        btnAdd.setBackground(new Color(13, 148, 136)); // Teal
        btnAdd.setPreferredSize(new Dimension(160, 35));
        btnAdd.setFocusPainted(false);
        btnAdd.setCursor(new Cursor(Cursor.HAND_CURSOR));
        leftButtonPanel.add(btnAdd);

        leftPanel.add(leftButtonPanel, BorderLayout.SOUTH);
        centerPanel.add(leftPanel);

        // ==========================================
        // RIGHT PANEL - Directory & Search
        // ==========================================
        JPanel rightPanel = new JPanel(new BorderLayout(0, 10));
        rightPanel.setBackground(new Color(243, 244, 246));

        // Search Panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchPanel.setBackground(new Color(243, 244, 246));

        JLabel lblSearch = new JLabel("Search:");
        lblSearch.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblSearch.setForeground(new Color(75, 85, 99));
        searchPanel.add(lblSearch);

        txtSearch = new JTextField(15);
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtSearch.setBorder(BorderFactory.createLineBorder(new Color(209, 213, 219), 1));
        searchPanel.add(txtSearch);

        btnSearch = new JButton("Filter");
        btnSearch.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnSearch.setBackground(new Color(30, 58, 138));
        btnSearch.setForeground(Color.WHITE);
        btnSearch.setPreferredSize(new Dimension(70, 26));
        btnSearch.setFocusPainted(false);
        btnSearch.setCursor(new Cursor(Cursor.HAND_CURSOR));
        searchPanel.add(btnSearch);

        btnResetSearch = new JButton("Reset");
        btnResetSearch.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnResetSearch.setBackground(new Color(229, 231, 235));
        btnResetSearch.setForeground(new Color(75, 85, 99));
        btnResetSearch.setPreferredSize(new Dimension(70, 26));
        btnResetSearch.setFocusPainted(false);
        btnResetSearch.setCursor(new Cursor(Cursor.HAND_CURSOR));
        searchPanel.add(btnResetSearch);

        rightPanel.add(searchPanel, BorderLayout.NORTH);

        // JTable
        String[] columnNames = {"Student ID", "Name", "Phone Number"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tableStudents = new JTable(tableModel);
        tableStudents.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tableStudents.setRowHeight(25);
        tableStudents.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tableStudents.getTableHeader().setBackground(new Color(229, 231, 235));

        JScrollPane scrollPane = new JScrollPane(tableStudents);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(229, 231, 235), 1));
        rightPanel.add(scrollPane, BorderLayout.CENTER);

        centerPanel.add(rightPanel);

        // Load data initial
        loadStudentsData("");

        // Event Handlers
        btnAdd.addActionListener(e -> registerStudent());
        btnSearch.addActionListener(e -> performSearch());
        txtSearch.addActionListener(e -> performSearch());
        btnResetSearch.addActionListener(e -> {
            txtSearch.setText("");
            loadStudentsData("");
        });
    }

    /**
     * Connects to DB, queries students and refreshes table.
     */
    private void loadStudentsData(String query) {
        tableModel.setRowCount(0);

        Connection conn = DBConnection.getConnection();
        if (conn == null) return;

        String sql = "SELECT * FROM students";
        if (!query.isEmpty()) {
            sql += " WHERE student_id LIKE ? OR student_name LIKE ?";
        }

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if (!query.isEmpty()) {
                pstmt.setString(1, "%" + query + "%");
                pstmt.setString(2, "%" + query + "%");
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Object[] row = {
                            rs.getString("student_id"),
                            rs.getString("student_name"),
                            rs.getString("phone")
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

    private void performSearch() {
        loadStudentsData(txtSearch.getText().trim());
    }

    /**
     * Extracts fields, runs validations, and registers a new student record in MySQL.
     */
    private void registerStudent() {
        String id = txtAddId.getText().trim();
        String name = txtAddName.getText().trim();
        String phone = txtAddPhone.getText().trim();

        // 1. Validation - Empty fields not allowed
        if (id.isEmpty() || name.isEmpty() || phone.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                    "All fields (ID, Name, Phone) are required!", 
                    "Validation Error", 
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 2. Validation - Phone must be exactly 10 digits
        if (!phone.matches("\\d{10}")) {
            JOptionPane.showMessageDialog(this, 
                    "Phone number must be exactly 10 digits!", 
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
            // 3. Validation - Duplicate Student IDs not allowed
            String checkSql = "SELECT COUNT(*) FROM students WHERE student_id = ?";
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setString(1, id);
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        JOptionPane.showMessageDialog(this, 
                                "Student ID '" + id + "' already exists!", 
                                "Validation Error", 
                                JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                }
            }

            // 4. JDBC Insert Operation
            String insertSql = "INSERT INTO students (student_id, student_name, phone) VALUES (?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(insertSql)) {
                pstmt.setString(1, id);
                pstmt.setString(2, name);
                pstmt.setString(3, phone);

                int rowsAffected = pstmt.executeUpdate();
                if (rowsAffected > 0) {
                    JOptionPane.showMessageDialog(this, 
                            "Student successfully registered!", 
                            "Success", 
                            JOptionPane.INFORMATION_MESSAGE);
                    
                    // Reset fields
                    txtAddId.setText("");
                    txtAddName.setText("");
                    txtAddPhone.setText("");
                    txtAddId.requestFocus();

                    // Refresh table view
                    loadStudentsData("");
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to register student.", "Error", JOptionPane.ERROR_MESSAGE);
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
