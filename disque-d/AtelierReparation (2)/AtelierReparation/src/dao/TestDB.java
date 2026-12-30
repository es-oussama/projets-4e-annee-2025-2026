package dao;

import java.sql.Connection;

public class TestDB {
    public static void main(String[] args) {
        Connection cn = DBConnection.getConnection();
        if (cn != null) {
            System.out.println("Connection successful!");
        } else {
            System.out.println("Connection failed!");
        }
    }
}
