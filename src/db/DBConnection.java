package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    public static Connection getConnection() throws SQLException {
        String url = System.getenv().getOrDefault(
            "db_url",
            "jdbc:mysql://localhost:3306/maze_explorer"
        );
        String user = System.getenv().getOrDefault(
            "db_user",
            "root"
        );
        String password = System.getenv().getOrDefault(
            "db_pw",
            ""
        );
        return DriverManager.getConnection(url, user, password);
    }
}