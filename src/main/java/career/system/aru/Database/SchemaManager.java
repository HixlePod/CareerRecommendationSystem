package career.system.aru.Database;

import java.sql.*;
import java.util.List;

/**
 * @author Jimmy Gall. Student ID: 2408313
 * @version 1.0
 */
public class SchemaManager {

    private static final List<String> STEPS = List.of(

            """
            CREATE TABLE IF NOT EXISTS Users (
                user_id       INT AUTO_INCREMENT PRIMARY KEY,
                username      VARCHAR(50)  NOT NULL UNIQUE,
                email         VARCHAR(255) NOT NULL UNIQUE,
                full_name     VARCHAR(100) NOT NULL,
                password_hash VARCHAR(255) NOT NULL,
                salt          VARCHAR(255) NOT NULL,
                role          ENUM('STUDENT', 'CAREER_ADVISER') NOT NULL
            )
            """,

            """
            CREATE TABLE IF NOT EXISTS Profiles (
                user_id            INT PRIMARY KEY,
                career_preferences TEXT,
                FOREIGN KEY (user_id) REFERENCES Users(user_id) ON DELETE CASCADE
            )
            """,

            """
            CREATE TABLE IF NOT EXISTS Interests (
                interest_id   INT AUTO_INCREMENT PRIMARY KEY,
                user_id       INT NOT NULL,
                interest_name VARCHAR(100) NOT NULL,
                UNIQUE (user_id, interest_name),
                FOREIGN KEY (user_id) REFERENCES Users(user_id) ON DELETE CASCADE
            )
            """,

            """
            CREATE TABLE IF NOT EXISTS Skills (
                skill_id   INT AUTO_INCREMENT PRIMARY KEY,
                skill_name VARCHAR(100) NOT NULL UNIQUE,
                category   VARCHAR(100)
            )
            """,

            """
            CREATE TABLE IF NOT EXISTS Student_Skills (
                user_id     INT NOT NULL,
                skill_id    INT NOT NULL,
                proficiency TINYINT NOT NULL CHECK (proficiency BETWEEN 1 AND 5),
                PRIMARY KEY (user_id, skill_id),
                FOREIGN KEY (user_id) REFERENCES Users(user_id) ON DELETE CASCADE,
                FOREIGN KEY (skill_id) REFERENCES Skills(skill_id) ON DELETE CASCADE
            )
            """,

            """
            CREATE TABLE IF NOT EXISTS Careers (
                career_id   INT AUTO_INCREMENT PRIMARY KEY,
                career_name VARCHAR(150) NOT NULL UNIQUE,
                description TEXT
            )
            """,

            """
            CREATE TABLE IF NOT EXISTS Career_Skill_Requirements (
                career_id      INT NOT NULL,
                skill_id       INT NOT NULL,
                required_level TINYINT NOT NULL CHECK (required_level BETWEEN 1 AND 5),
                PRIMARY KEY (career_id, skill_id),
                FOREIGN KEY (career_id) REFERENCES Careers(career_id) ON DELETE CASCADE,
                FOREIGN KEY (skill_id) REFERENCES Skills(skill_id) ON DELETE CASCADE
            )
            """,

            """
            CREATE TABLE IF NOT EXISTS Resources (
                resource_id   INT AUTO_INCREMENT PRIMARY KEY,
                title         VARCHAR(150) NOT NULL,
                resource_type VARCHAR(50),
                url           VARCHAR(500),
                description   TEXT
            )
            """,

            """
            CREATE TABLE IF NOT EXISTS Skill_Resources (
                skill_id    INT NOT NULL,
                resource_id INT NOT NULL,
                PRIMARY KEY (skill_id, resource_id),
                FOREIGN KEY (skill_id) REFERENCES Skills(skill_id) ON DELETE CASCADE,
                FOREIGN KEY (resource_id) REFERENCES Resources(resource_id) ON DELETE CASCADE
            )
            """,

            """
            CREATE TABLE IF NOT EXISTS Shortlist (
                user_id   INT NOT NULL,
                career_id INT NOT NULL,
                added_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                PRIMARY KEY (user_id, career_id),
                FOREIGN KEY (user_id) REFERENCES Users(user_id) ON DELETE CASCADE,
                FOREIGN KEY (career_id) REFERENCES Careers(career_id) ON DELETE CASCADE
            )
            """,

            """
            CREATE TABLE IF NOT EXISTS Qualifications (
                qualification_id INT AUTO_INCREMENT PRIMARY KEY,
                user_id          INT NOT NULL,
                title            VARCHAR(150) NOT NULL,
                institution      VARCHAR(150) NOT NULL,
                level            VARCHAR(50)  NOT NULL,
                FOREIGN KEY (user_id) REFERENCES Users(user_id) ON DELETE CASCADE
            )
            """
    );

    static void upgrade() throws SQLException {

        // Step A: create the database. This connects to the server without naming a database.
        try (Connection server = DriverManager.getConnection(
                Database.SERVER_URL, Database.USERNAME, Database.PASSWORD);
             Statement st = server.createStatement()) {
            st.executeUpdate("CREATE DATABASE IF NOT EXISTS " + Database.DB_NAME);
        }

        // Step B: create the version table and run any new steps.
        try (Connection con = DriverManager.getConnection(
                Database.URL, Database.USERNAME, Database.PASSWORD);
             Statement st = con.createStatement()) {

            st.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS SchemaVersion ("
                            + "  version    INT PRIMARY KEY,"
                            + "  applied_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");

            int applied = currentVersion(st);

            for (int i = applied; i < STEPS.size(); i++) {
                st.executeUpdate(STEPS.get(i));
                st.executeUpdate("INSERT INTO SchemaVersion (version) VALUES (" + (i + 1) + ")");
            }
        }
    }

    /** Returns how many steps have already run (0 for a brand new database). */
    private static int currentVersion(Statement st) throws SQLException {
        try (ResultSet rs = st.executeQuery("SELECT COALESCE(MAX(version), 0) FROM SchemaVersion")) {
            rs.next();
            return rs.getInt(1);
        }
    }
}
