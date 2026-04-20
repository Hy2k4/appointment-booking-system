package main;

import java.sql.Connection;
import manager.DBConnection;

public class TestDB {
    public static void main(String[] args) {
        try {
            Connection conn = DBConnection.getConnection();
            System.out.println("✅ Kết nối SQL Server thành công!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}