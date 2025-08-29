package org.payroc.DAO;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

class ConnectionManager {
    private static final String baseURL = System.getProperty("user.dir") + "/data";
    private static final String db = baseURL+"/users.db";
    private static final String URL = "jdbc:sqlite:"+db; // Update with your database URL
    private static final String USER = ""; // SQLite doesn't use user/password but if it were MySQL, you might need it
    private static final String PASSWORD = ""; // Same as above

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
