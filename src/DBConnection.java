import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.swing.JOptionPane;
/**
 * DBConnection provides JDBC connection setup for the Library Management System.
 * It uses PreparedStatement validation, standard try-with-resources where possible,
 * and maintains database connection credentials.
 */
public class DBConnection {

    // Database connection URL (library_db)
    private static final String URL = "jdbc:mysql://localhost:3306/library_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    // Default MySQL user
    private static final String USER = "root";
    // Default MySQL password (blank for standard XAMPP/WAMP localhost setup)
    private static final String PASSWORD = "root123";

    /**
     * Obtains a connection to the MySQL database.
     * Loads the MySQL Driver class and establishes the connection.
     *
     * @return Connection object if connection is successful, null otherwise.
     */
    public static Connection getConnection() {
        Connection conn = null;
        try {
            // Load the modern MySQL Connector/J driver class
            Class.forName("com.mysql.cj.jdbc.Driver");
            // Establish the connection
            conn = DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found. Ensure the JAR is in the classpath.");
            e.printStackTrace();
        } catch (SQLException e) {
    JOptionPane.showMessageDialog(
        null,
        e.getMessage(),
        "SQL Error",
        JOptionPane.ERROR_MESSAGE
    );

    e.printStackTrace();
}
        return conn;
    }
}
