package com.quanlyphongtro.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.io.File;

public class DatabaseConnection {

    static {

        try {
            File dll = new File("mssql-jdbc_auth-12.6.1.x64.dll");
            if (!dll.exists()) {
                dll = new File("D:\\QuanLyPhongTro\\mssql-jdbc_auth-12.6.1.x64.dll");
            }
            if (dll.exists()) {
                System.load(dll.getAbsolutePath());
                System.out.println("[DB] Đã nạp thành công mssql-jdbc_auth.dll từ: " + dll.getAbsolutePath());
            }
        } catch (Throwable t) {
            System.err.println("[DB] Không thể nạp tự động DLL: " + t.getMessage());
        }
    }

    //CẤU HÌNH KẾT NỐI
    private static final String SERVER_NAME = "localhost";
    private static final String DB_NAME = "QuanLyPhongTro";

    // Connection string Windows Authentication (không cần username/password)
    private static final String JDBC_URL =
            "jdbc:sqlserver://" + SERVER_NAME + ";databaseName=" + DB_NAME
            + ";integratedSecurity=true;encrypt=true;trustServerCertificate=true;";

    private static Connection connection = null;

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                connection = DriverManager.getConnection(JDBC_URL);
            } catch (SQLException e) {
                try {
                    java.nio.file.Files.writeString(java.nio.file.Paths.get("D:\\QuanLyPhongTro\\db_error.txt"), "Lỗi kết nối: " + e.getMessage() + "\n" + e.getStackTrace()[0].toString());
                } catch(Exception ex) {}

                if (e.getMessage().contains("Cannot open database") ||
                    e.getMessage().contains("does not exist")) {
                    createDatabaseIfNotExists();
                    connection = DriverManager.getConnection(JDBC_URL);
                } else {
                    throw e;
                }
            }
        }
        return connection;
    }

    private static void createDatabaseIfNotExists() throws SQLException {
        String masterUrl = "jdbc:sqlserver://" + SERVER_NAME
                + ";databaseName=master;integratedSecurity=true;"
                + "encrypt=true;trustServerCertificate=true;";

        try (Connection masterConn = DriverManager.getConnection(masterUrl);
             var stmt = masterConn.createStatement()) {

            String checkSql = "IF NOT EXISTS (SELECT name FROM sys.databases WHERE name = N'"
                    + DB_NAME + "') CREATE DATABASE [" + DB_NAME + "]";
            stmt.execute(checkSql);
            System.out.println("[DB] Database '" + DB_NAME + "' đã được tạo thành công.");
        }
    }

    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                connection = null;
                System.out.println("[DB] Đã đóng kết nối database.");
            } catch (SQLException e) {
                System.err.println("[DB] Lỗi khi đóng kết nối: " + e.getMessage());
            }
        }
    }

    public static boolean testConnection() {
        try {
            Connection conn = getConnection();
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            System.err.println("[DB] Không thể kết nối: " + e.getMessage());
            return false;
        }
    }
}
