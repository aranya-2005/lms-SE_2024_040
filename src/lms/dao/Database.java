package lms.dao;

import lms.exception.DataAccessException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class Database {

    private static final String DEFAULT_URL = "jdbc:sqlite:lms.db";

    private Database() { }

    public static Connection getConnection() {
        String url = System.getProperty("lms.db.url", DEFAULT_URL);
        try {
            Connection connection = DriverManager.getConnection(url);
            try (Statement statement = connection.createStatement()) {
                statement.execute("PRAGMA foreign_keys = ON");
            }
            return connection;
        } catch (SQLException e) {
            throw new DataAccessException("Could not open the database", e);
        }
    }

    public static void init() {
        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {

            statement.execute("""
                    CREATE TABLE IF NOT EXISTS items (
                        id     VARCHAR(20)  PRIMARY KEY,
                        type   VARCHAR(10)  NOT NULL,
                        title  VARCHAR(200) NOT NULL,
                        detail VARCHAR(200) NOT NULL
                    )""");

            statement.execute("""
                    CREATE TABLE IF NOT EXISTS members (
                        id   VARCHAR(20)  PRIMARY KEY,
                        name VARCHAR(100) NOT NULL,
                        type VARCHAR(10)  NOT NULL
                    )""");

            statement.execute("""
                    CREATE TABLE IF NOT EXISTS loans (
                        item_id     VARCHAR(20) NOT NULL,
                        member_id   VARCHAR(20) NOT NULL,
                        borrowed_at VARCHAR(30) NOT NULL,
                        returned_at VARCHAR(30),
                        PRIMARY KEY (item_id, borrowed_at),
                        FOREIGN KEY (item_id)   REFERENCES items(id),
                        FOREIGN KEY (member_id) REFERENCES members(id)
                    )""");
        } catch (SQLException e) {
            throw new DataAccessException("Could not create the tables", e);
        }
    }
}