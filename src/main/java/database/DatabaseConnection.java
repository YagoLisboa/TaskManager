package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private final String caminhoBanco;

    public DatabaseConnection(String caminhoBanco) {
        this.caminhoBanco = caminhoBanco;
    }

    public Connection getConnection() throws SQLException {

        String url = "jdbc:sqlite:" + caminhoBanco;

        return DriverManager.getConnection(url);
    }
}
