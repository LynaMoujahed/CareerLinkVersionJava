package Utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/careerlink";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    // Singleton connection instance
    private static Connection instance = null;

    // Private constructor to prevent instantiation
    private DBConnection() {}

    // Static method to get connection
    public static Connection getConnection() {
        if (instance == null) {
            try {
                instance = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("[OK] Connected to the database!");
            } catch (SQLException e) {
                System.out.println("[ERROR] Failed to connect to DB");
                e.printStackTrace();
            }
        }
        return instance;
    }

    public static void resetConnection() {
        if (instance != null) {
            try {
                instance.close();
            } catch (SQLException ignored) {
            } finally {
                instance = null;
            }
        }
    }
}
