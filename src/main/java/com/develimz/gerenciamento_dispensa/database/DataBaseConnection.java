package com.develimz.gerenciamento_dispensa.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DataBaseConnection {

    private static final String URL = "jdbc:sqlite:despensa.db";
    private static final String TEST_URL = "jdbc:sqlite:despensa-test.db";
        public  static Connection getConnection() throws SQLException {
            return connect(URL);
        }
        public  static Connection getTestConnection() throws SQLException {
            return connect(TEST_URL);
        }

    private static Connection connect(String url) throws SQLException {
        Connection connection = DriverManager.getConnection(url);

        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        } catch (SQLException e) {
            connection.close();
            throw e;
        }

        return connection;
    }

}
