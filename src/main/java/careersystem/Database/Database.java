package careersystem.Database;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Provides database connection for the whole application.
 *
 * @author Jimmy Gall. Student ID: 2408313
 * @version 1.0
 */
public class Database {

    /** Settings file */
    private static final String CONFIG_FILE = "db.properties";

    /** Full server address, Database name, URL, Username and password. Is loaded later on. */
    static String SERVER_URL;
    static String DB_NAME;
    static String URL;
    static String USERNAME;
    static String PASSWORD;

    private static boolean configLoaded = false;
    private static boolean schemaChecked = false;

    /**
     * Returns a new connection to the application database.
     *
     * @return
     * @throws SQLException
     */
    public static Connection getConnection() throws SQLException {
        loadConfig();
        ensureSchema();

        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }

    /**
     * Reads db.properties once and stores the current settings in the variables above.
     */
    private static void loadConfig() {
        if (configLoaded) {
            return;
        }

        Path path = Paths.get(CONFIG_FILE);
        if (!Files.exists(path)) {
            throw new IllegalStateException(
                    "Cannot find " + CONFIG_FILE + " in " + Paths.get("").toAbsolutePath() + ". Copy db.properties.example to db.properties and fill in your details.");
        }

        Properties props = new Properties();
        try (InputStream in = Files.newInputStream(path)) {
            props.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Could not read " + CONFIG_FILE + ": " + e.getMessage(), e);
        }

        String host = props.getProperty("db.host", "localhost").trim();
        String port = props.getProperty("db.port", "3306").trim();
        DB_NAME = props.getProperty("db.name", "career_system").trim();
        USERNAME = props.getProperty("db.user", "").trim();
        PASSWORD = props.getProperty("db.password", "");

        if (USERNAME.isEmpty() || PASSWORD.isEmpty()) {
            throw new IllegalStateException("db.user and db.password must be set in " + CONFIG_FILE + ".");
        }

        SERVER_URL = "jdbc:mysql://" + host + ":" + port + "/";
        URL = SERVER_URL + DB_NAME;
        configLoaded = true;
    }

    /**
     * Runs the schema upgrade first before connecting to the database.
     * The Synchronized keyword prevents two threads from upgrading the database at once.
     * @throws SQLException Upgrade failed.
     */
    private static synchronized void ensureSchema() throws SQLException {
        if (!schemaChecked) {
            SchemaManager.upgrade();
            schemaChecked = true;
        }
    }
}
