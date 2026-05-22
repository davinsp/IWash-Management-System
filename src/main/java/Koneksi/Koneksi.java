package Koneksi;

import java.sql.*;

public class Koneksi {
    private static final String URL = "jdbc:mysql://localhost:3306/Loundry_data";
    private static final String USER = "root";
    private static final String PASS = "";
    
    public static Connection getKoneksi() {
        try {
            Connection conn = DriverManager.getConnection(URL, USER, PASS);
            return conn;
        } catch (SQLException e) {
            System.out.println("Koneksi gagal: " + e.getMessage());
            return null;
        }
    }
}