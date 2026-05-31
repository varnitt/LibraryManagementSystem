import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Dashboard is the core navigation center of the Library Management System.
 * Displays live stats (Total Books, Issued Books) and lists management features.
 */
public class Dashboard extends JFrame {

    private JLabel lblTotalBooksVal;
    private JLabel lblIssuedBooksVal;

    public Dashboard() {
        // Setup Window Properties
        setTitle("Library Management System - Dashboard");
        setSize(900, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(800, 550));

        // Main Layout
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(243, 244, 246)); // Soft light gray
        setContentPane(mainPanel);

        // 1. Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(30, 58, 138)); // Deep Royal Blue
        headerPanel.setPreferredSize(new Dimension(900, 80));
        headerPanel.setBorder(new EmptyBorder(10, 30, 10, 30));

        JLabel lblTitle = new JLabel("Library Management System");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(Color.WHITE);
        headerPanel.add(lblTitle, BorderLayout.WEST);

        JLabel lblSubtitle = new JLabel("Administrator Workspace");
        lblSubtitle.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        lblSubtitle.setForeground(new Color(209, 213, 219));
        headerPanel.add(lblSubtitle, BorderLayout.EAST);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Container for Center Content (Stats + Buttons)
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(new Color(243, 244, 246));
        contentPanel.setBorder(new EmptyBorder(25, 40, 25, 40));
        mainPanel.add(contentPanel, BorderLayout.CENTER);

        // 2. Stats Panel (Two Cards)
        JPanel statsPanel = new JPanel(new GridLayout(1, 2, 30, 0));
        statsPanel.setBackground(new Color(243, 244, 246));
        statsPanel.setMaximumSize(new Dimension(1000, 120));
        statsPanel.setPreferredSize(new Dimension(820, 110));

        // Total Books Card
        JPanel cardTotal = createStatCard("TOTAL PHYSICAL BOOKS", new Color(13, 148, 136)); // Teal card
        lblTotalBooksVal = (JLabel) cardTotal.getClientProperty("valueLabel");
        statsPanel.add(cardTotal);

        // Issued Books Card
        JPanel cardIssued = createStatCard("BOOKS CURRENTLY ISSUED", new Color(225, 29, 72)); // Rose/Red card
        lblIssuedBooksVal = (JLabel) cardIssued.getClientProperty("valueLabel");
        statsPanel.add(cardIssued);

        contentPanel.add(statsPanel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 30))); // Spacer

        // 3. Navigation Buttons Grid Header
        JPanel menuHeaderPanel = new JPanel(new BorderLayout());
        menuHeaderPanel.setBackground(new Color(243, 244, 246));
        menuHeaderPanel.setMaximumSize(new Dimension(1000, 30));
        JLabel lblMenu = new JLabel("MANAGEMENT OPERATIONS");
        lblMenu.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblMenu.setForeground(new Color(75, 85, 99));
        menuHeaderPanel.add(lblMenu, BorderLayout.WEST);
        contentPanel.add(menuHeaderPanel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 10))); // Spacer

        // 4. Buttons Grid
        JPanel buttonsGrid = new JPanel(new GridLayout(2, 3, 20, 20));
        buttonsGrid.setBackground(new Color(243, 244, 246));
        buttonsGrid.setMaximumSize(new Dimension(1000, 300));
        buttonsGrid.setPreferredSize(new Dimension(820, 250));

        // Create Styled Navigation Buttons
        JButton btnAddBook = createMenuButton("Add New Book", "add_book.png", new Color(255, 255, 255));
        JButton btnViewBooks = createMenuButton("View & Manage Books", "view_books.png", new Color(255, 255, 255));
        JButton btnStudentForm = createMenuButton("Student Management", "student.png", new Color(255, 255, 255));
        JButton btnIssueBook = createMenuButton("Issue Book", "issue.png", new Color(255, 255, 255));
        JButton btnReturnBook = createMenuButton("Return Book", "return.png", new Color(255, 255, 255));
        JButton btnLogout = createMenuButton("Log Out", "logout.png", new Color(255, 255, 255));

        // Set distinctive styling for logout
        btnLogout.setForeground(new Color(225, 29, 72));

        buttonsGrid.add(btnAddBook);
        buttonsGrid.add(btnViewBooks);
        buttonsGrid.add(btnStudentForm);
        buttonsGrid.add(btnIssueBook);
        buttonsGrid.add(btnReturnBook);
        buttonsGrid.add(btnLogout);

        contentPanel.add(buttonsGrid);

        // Load initial live counts from database
        refreshStats();

        // 5. Button Actions (Using Modal dialogs allows automatic refreshing on close)
        
        btnAddBook.addActionListener(e -> {
            AddBook form = new AddBook(this);
            form.setVisible(true);
            refreshStats(); // Auto-refresh counts when subform closes
        });

        btnViewBooks.addActionListener(e -> {
            ViewBooks form = new ViewBooks(this);
            form.setVisible(true);
            refreshStats();
        });

        btnStudentForm.addActionListener(e -> {
            StudentForm form = new StudentForm(this);
            form.setVisible(true);
            refreshStats();
        });

        btnIssueBook.addActionListener(e -> {
            IssueBook form = new IssueBook(this);
            form.setVisible(true);
            refreshStats();
        });

        btnReturnBook.addActionListener(e -> {
            ReturnBook form = new ReturnBook(this);
            form.setVisible(true);
            refreshStats();
        });

        btnLogout.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, 
                    "Are you sure you want to log out?", 
                    "Log Out Confirmation", 
                    JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                // Return to Login Screen
                LoginForm login = new LoginForm();
                login.setVisible(true);
                this.dispose();
            }
        });
    }

    /**
     * Helper to create a sleek, dynamic statistic card.
     */
    private JPanel createStatCard(String title, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 5, 0, 0, accentColor), // Color bar on the left
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblTitle.setForeground(new Color(156, 163, 175)); // Slate text
        card.add(lblTitle, BorderLayout.NORTH);

        JLabel lblVal = new JLabel("0");
        lblVal.setFont(new Font("Segoe UI", Font.BOLD, 36));
        lblVal.setForeground(new Color(17, 24, 39)); // Dark charcoal value
        card.add(lblVal, BorderLayout.CENTER);

        // Attach value label to the card client property for external reference
        card.putClientProperty("valueLabel", lblVal);

        return card;
    }

    /**
     * Helper to create styled grid buttons.
     */
    private JButton createMenuButton(String text, String iconName, Color bg) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 15));
        button.setForeground(new Color(31, 41, 55));
        button.setBackground(bg);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(229, 231, 235), 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        // Simple hover animation
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(249, 250, 251)); // subtle white-gray
                button.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(156, 163, 175), 1),
                        BorderFactory.createEmptyBorder(20, 20, 20, 20)
                ));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bg);
                button.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(229, 231, 235), 1),
                        BorderFactory.createEmptyBorder(20, 20, 20, 20)
                ));
            }
        });

        return button;
    }

    /**
     * Connects to MySQL and refreshes the Dashboard statistics dynamically.
     */
    public void refreshStats() {
        Connection conn = DBConnection.getConnection();
        if (conn == null) {
            lblTotalBooksVal.setText("ERR");
            lblIssuedBooksVal.setText("ERR");
            return;
        }

        String sqlTotal = "SELECT SUM(quantity) FROM books";
        String sqlIssued = "SELECT COUNT(*) FROM issued_books WHERE return_date IS NULL";

        try {
            // Fetch total quantity
            try (PreparedStatement pstmtTotal = conn.prepareStatement(sqlTotal);
                 ResultSet rsTotal = pstmtTotal.executeQuery()) {
                if (rsTotal.next()) {
                    int total = rsTotal.getInt(1);
                    lblTotalBooksVal.setText(String.valueOf(total));
                }
            }

            // Fetch issued count
            try (PreparedStatement pstmtIssued = conn.prepareStatement(sqlIssued);
                 ResultSet rsIssued = pstmtIssued.executeQuery()) {
                if (rsIssued.next()) {
                    int issued = rsIssued.getInt(1);
                    lblIssuedBooksVal.setText(String.valueOf(issued));
                }
            }
        } catch (SQLException ex) {
            System.err.println("Failed to fetch dashboard stats: " + ex.getMessage());
            lblTotalBooksVal.setText("ERR");
            lblIssuedBooksVal.setText("ERR");
        } finally {
            try {
                conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
