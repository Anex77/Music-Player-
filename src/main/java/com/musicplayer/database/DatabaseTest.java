package com.musicplayer.database;

import java.sql.Connection;

public class DatabaseTest {

    public static void main(String[] args) throws java.sql.SQLException {

        System.out.println("Testing MySQL database connection...");

        Connection connection = DBConnection.getConnection();

        if (connection != null) {

            System.out.println("Connection test successful!");

            try {
                connection.close();
                System.out.println("Database connection closed.");

            } catch (Exception e) {
                e.printStackTrace();
            }

        } else {

            System.out.println("Connection test failed.");
        }
    }
}