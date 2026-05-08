package com.culinary.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseHelper {

    private static final String SERVER = "DESKTOP-5QF1TBF\\MSSQLSERVER01";
    private static final String DATABASE = "CulinaryStudioDB";
    private static final String URL = "jdbc:sqlserver://" + SERVER
            + ";databaseName=" + DATABASE
            + ";integratedSecurity=true"
            + ";trustServerCertificate=true";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }
}