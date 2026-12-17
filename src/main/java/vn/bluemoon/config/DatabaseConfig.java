
package vn.bluemoon.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConfig {

    private static final String DEFAULT_URL =
            "jdbc:sqlserver://localhost:1433;"
                    + "databaseName=BlueMoonDB_Final;"
                    + "encrypt=true;"
                    + "trustServerCertificate=true;";

    public static Connection getConnection() throws SQLException {
        String url = System.getenv("BLUEMOON_DB_URL");
        if (url == null || url.isBlank()) {
            url = DEFAULT_URL;
        }

        String username = System.getenv("BLUEMOON_DB_USER");
        String password = System.getenv("BLUEMOON_DB_PASSWORD");

        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new IllegalStateException(
                    "Chua cau hinh bien moi truong database!"
            );
        }

        return DriverManager.getConnection(url.trim(), username.trim(), password);
    }
}


