package dao;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/atelier_db?serverTimezone=UTC";
    private static final String USER = "root";   // change if needed
    private static final String PASSWORD = "";   // change if needed

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("MySQL driver loaded.");
        } catch (Exception e) {
            System.out.println("Error loading MySQL driver!");
            e.printStackTrace();
        }
    }

    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (Exception e) {
            System.out.println("Error connecting to DB!");
            e.printStackTrace();
            return null;
        }
    }
}
