package career.system.aru.Database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// SID: 2408313
// Database connection class using URL, Username & Password with validation checks.
public class Database {

    private static final String URL = "jdbc:mysql://localhost:3306/career_system";

    private static final String USERNAME = "root";
    private static final String PASSWORD = "N*tVerySecureP@ssw*rd!123_";

    public static Connection getConnection() throws SQLException {
        if (USERNAME == null || PASSWORD == null) {
            throw new IllegalStateException("Username or password is incorrect or not configured.");
        }
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }
}
