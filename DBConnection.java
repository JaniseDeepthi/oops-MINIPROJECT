package database;

import java.sql.*;

public class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/recruitment_db";
    private static final String USER = "root";  // your MySQL username
    private static final String PASSWORD = "deepthi2245"; // replace this

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
