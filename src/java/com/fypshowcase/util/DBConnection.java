package com.fypshowcase.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Shared by every module: opens a connection to the Java DB database. */
public final class DBConnection {

    private static final String URL = "jdbc:derby://localhost:1527/fypshowcase";
    private static final String USER = "app";
    private static final String PASSWORD = "app";

    private DBConnection() {
    }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("org.apache.derby.jdbc.ClientDriver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Java DB driver not found. Add the Java DB Driver library.", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
