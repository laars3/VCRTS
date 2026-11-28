package storage;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

// opens a connection to the vcrts database, login details come from db.properties !!!!! don't commit this file, each person has to create their own, see the group chat

public class Database {
    private static final String FILE_NAME = "db.properties";

    public static Connection getConnection() throws SQLException {
        Properties settings = new Properties();

        try (FileInputStream in = new FileInputStream(FILE_NAME)) {
            settings.load(in);
        } catch (IOException e) {
            throw new SQLException("Could not read " + FILE_NAME + ": " + e.getMessage());
        }

        return DriverManager.getConnection(
                settings.getProperty("url"),
                settings.getProperty("user"),
                settings.getProperty("password"));
    }
}