package career.system.aru.Database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * @author Jimmy Gall. Student ID: 2408313
 * @version 1.0
 */
public class Database {

    static final String SERVER_URL = "jdbc:mysql://localhost:3306/";
    static final String DB_NAME = "career_system";
    static final String URL = SERVER_URL + DB_NAME;

    static final String USERNAME = System.getenv("DB_USERNAME"); //root
    static final String PASSWORD = System.getenv("DB_PASSWORD"); //N*tVerySecureP@ssw*rd!123_

    private static boolean schemaChecked = false;

    public static Connection getConnection() throws SQLException {
        if (USERNAME == null || PASSWORD == null) {
            throw new IllegalStateException("Make sure the DB_USER and DB_PASSWORD environment variables are set.");
        }

        ensureSchema();

        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }

    private static synchronized void ensureSchema() throws SQLException {
        if (!schemaChecked) {
            SchemaManager.upgrade();
            schemaChecked = true;
        }
    }
}
