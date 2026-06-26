import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    // XAMPP MySQL defaults
    private static final String URL = "jdbc:mysql://localhost:3606/faculty_db"; // Default port is 3306
    private static final String USER = "root";
    private static final String PASSWORD = ""; // Default XAMPP has no password

    public static Connection getConnection() {
        Connection connection = null;
        try {
            // Load MySQL JDBC Driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("Database connected successfully!");
        } catch (ClassNotFoundException e) {
            System.out.println("MySQL Driver not found! Did you add the JAR file?");
            e.printStackTrace();
        } catch (SQLException e) {
            System.out.println("Connection failed! Check XAMPP settings.");
            e.printStackTrace();
        }
        return connection;
    }
}