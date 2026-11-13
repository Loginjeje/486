package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class Connexio {
    private static final String URL = System.getProperty("botiga.db.url", "jdbc:mysql://localhost:3306/botiga?serverTimezone=UTC");
    private static final String USER = System.getProperty("botiga.db.user", "root");
    private static final String PASSWORD = System.getProperty("botiga.db.password", "");

    private Connexio() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
