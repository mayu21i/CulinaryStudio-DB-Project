package com.culinary.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseHelper {
    private static final String DATABASE = "CulinaryStudioDB";

    private static final String URL = "jdbc:sqlserver://127.0.0.1:1433;"
            + "databaseName=" + DATABASE + ";"
            + "user=sa;password=12345678;"
            + "encrypt=true;trustServerCertificate=true;";

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            return DriverManager.getConnection(URL);
        } catch (Exception e) {
            throw new SQLException("Connection Failed: " + e.getMessage());
        }
    }
}