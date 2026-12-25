package com.mycompany.marketsystem;

import java.io.*;
import java.sql.*;
import java.util.Properties;

public class Database {
    public static Connection getConnection() throws SQLException {
        Properties p = new Properties();
        try (FileInputStream file = new FileInputStream("db.properties")) {
            p.load(file);
        } catch (IOException e) {
            throw new SQLException("Cannot read db.properties", e);
        }
        return DriverManager.getConnection(
                p.getProperty("url"), p.getProperty("user"), p.getProperty("password"));
    }
}