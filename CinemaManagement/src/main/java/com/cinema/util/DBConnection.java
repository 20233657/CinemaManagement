package com.cinema.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Kết nối tới SQL Server.
 * Sửa SERVER / PORT / USER / PASSWORD cho đúng với máy của bạn.
 * Cần bật: SQL Server Authentication (Mixed Mode) và giao thức TCP/IP (cổng 1433).
 */
public class DBConnection {

    private static final String SERVER = "DESKTOP-HR9FFQ0";
    private static final String PORT = "1433";
    private static final String DATABASE = "cinema_db";
    private static final String USER = "sa";
    private static final String PASSWORD = "1"; // đổi thành mật khẩu tài khoản sa của bạn

    private static final String URL = "jdbc:sqlserver://" + SERVER + ":" + PORT
            + ";databaseName=" + DATABASE
            + ";encrypt=true;trustServerCertificate=true";

    static {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("Không tìm thấy SQL Server JDBC Driver", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
