package com.parking.util;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBUtil {

    private static Connection con;

    public static Connection getConnection() {
        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");

            con = DriverManager.getConnection(
                "jdbc:oracle:thin:@localhost:1521:xe",
                "parking_user",
                "parking123"
            );

            return con;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
