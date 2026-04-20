package manager;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {
    private static final String URL =
    "jdbc:sqlserver://localhost:1433;databaseName=appointment_db;encrypt=false;trustServerCertificate=true";

    private static final String USER = "sa"; // hoặc user bạn tạo
    private static final String PASSWORD = "123"; // sửa theo máy bạn

    public static Connection getConnection() throws Exception {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}