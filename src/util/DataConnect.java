package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DataConnect {
    // DRIVER
    private final static String DRIVER = "com.mysql.cj.jdbc.Driver";
    // URL
    private final static String URL = "jdbc:mysql://localhost:3306/banking?createDatabaseIfNotExist=true";
    // USER
    private final static String USER = "root";
    // PASSWORD
    private final static String PASS = "123456@";

    public static Connection openConnection() {
        Connection con;
        try {
            // Khai báo Driver
            Class.forName(DRIVER);
            // Mở kết nối
            con = DriverManager.getConnection(URL, USER, PASS);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return con;
    }
}
