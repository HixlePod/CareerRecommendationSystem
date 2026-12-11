package careersystem.API;

import careersystem.DataObjects.*;
import careersystem.Database.Database;
import careersystem.Exceptions.ValidationException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * API to manage the User table of the database.
 *
 * @author Jimmy Gall. Student ID: 2408313
 * @version 1.0
 */

public class UserAPI {

    private static final String USER_SELECT = "SELECT u.user_id, u.name, u.email, u.password, u.role, p.career_preferences FROM Users u LEFT JOIN Profiles p ON u.user_id = p.user_id ";

    /**
     * Registers a new account.
     *
     * @param user
     * @throws SQLException
     * @throws ValidationException
     */
    public static void addUser(User user) throws SQLException, ValidationException {

        String SQL = "INSERT INTO Users (name, email, password, role) VALUES (?, ?, ?, ?)";

        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPassword());
            ps.setString(4, user.getRole().name());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    user.setUserId(keys.getInt(1));
                }
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new ValidationException("That email is already registered.");
        }
    }

    /**
     * Finds a user by email address. Used at login.
     *
     * @param email
     * @return the user, or null if no account has this email
     * @throws SQLException
     */
    public static User findByEmail(String email) throws SQLException {
        return findUser("u.email = ?", email);
    }

    /**
     * Finds a user by ID.
     *
     * @param userId
     * @return the user, or null if no account has this email
     * @throws SQLException
     */
    public static User findById(int userId) throws SQLException {
        return findUser("u.user_id = ?", userId);
    }

    /**
     * Returns every student with their full profile loaded, sorted by name.
     *
     * @return all students, or an empty list if there are none
     * @throws SQLException
     */
    public static List<Student> getAllStudents() throws SQLException {

        List<Student> students = new ArrayList<>();

        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(USER_SELECT
                     + "WHERE u.role = 'STUDENT' ORDER BY u.name");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Student student = (Student) buildUser(rs);
                loadStudentDetails(con, student);
                students.add(student);
            }
        }

        return students;
    }

    /**
     * Replaces a user's stored password.
     *
     * @param userId
     * @param password
     * @throws SQLException
     */
    public static void updatePassword(int userId, String password) throws SQLException {

        String SQL = "UPDATE Users SET password = ? WHERE user_id = ?";

        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(SQL)) {
            ps.setString(1, password);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    /**
     * Saves a student's career preferences.
     *
     * @param userId
     * @param preferences
     * @throws SQLException
     */
    public static void updatePreferences(int userId, String preferences) throws SQLException {

        String SQL = "INSERT INTO Profiles (user_id, career_preferences) VALUES (?, ?) "
                + "ON DUPLICATE KEY UPDATE career_preferences = ?";

        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(SQL)) {
            ps.setInt(1, userId);
            ps.setString(2, preferences);
            ps.setString(3, preferences);
            ps.executeUpdate();
        }
    }

    /**
     * Adds an interest to a student.
     *
     * @param userId
     * @param interest
     * @throws SQLException
     */
    public static void addInterest(int userId, String interest) throws SQLException {

        String SQL = "INSERT IGNORE INTO Interests (user_id, interest_name) VALUES (?, ?)";

        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(SQL)) {
            ps.setInt(1, userId);
            ps.setString(2, interest);
            ps.executeUpdate();
        }
    }

    /**
     * Removes an interest from a student.
     *
     * @param userId
     * @param interest
     * @throws SQLException
     */
    public static void removeInterest(int userId, String interest) throws SQLException {

        String SQL = "DELETE FROM Interests WHERE user_id = ? AND interest_name = ?";

        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(SQL)) {
            ps.setInt(1, userId);
            ps.setString(2, interest);
            ps.executeUpdate();
        }
    }

    /**
     * Deletes an account. The profile, interests, qualifications, ratings and shortlist are removed
     * automatically (ON DELETE CASCADE).
     *
     * @param userId
     * @throws SQLException
     */
    public static void deleteUser(int userId) throws SQLException {

        String SQL = "DELETE FROM Users WHERE user_id = ?";

        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(SQL)) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        }
    }

    /**
     * Adds a qualification to a student.
     *
     * @param userId
     * @param q
     * @throws SQLException
     */
    public static void addQualification(int userId, Qualification q) throws SQLException {

        String SQL = "INSERT INTO Qualifications (user_id, title, institution, level) VALUES (?, ?, ?, ?)";

        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, userId);
            ps.setString(2, q.getTitle());
            ps.setString(3, q.getInstitution());
            ps.setString(4, q.getLevel());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    q.setQualificationId(keys.getInt(1));
                }
            }
        }
    }

    /**
     * Deletes a qualification.
     *
     * @param qualificationId
     * @throws SQLException
     */
    public static void deleteQualification(int qualificationId) throws SQLException {

        String SQL = "DELETE FROM Qualifications WHERE qualification_id = ?";

        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(SQL)) {
            ps.setInt(1, qualificationId);
            ps.executeUpdate();
        }
    }

    /**
     * Finds one user with the given condition, and loads the student's profile if the user is a student.
     *
     * @param condition
     * @param value
     * @return the user, or null if none matches
     * @throws SQLException
     */
    private static User findUser(String condition, Object value) throws SQLException {

        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(USER_SELECT + "WHERE " + condition)) {

            ps.setObject(1, value);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                User user = buildUser(rs);
                if (user instanceof Student) {
                    loadStudentDetails(con, (Student) user);
                }
                return user;
            }
        }
    }

    /**
     * Builds a user object from the current row.
     *
     * @param rs
     * @return the user object
     * @throws SQLException
     */
    private static User buildUser(ResultSet rs) throws SQLException {

        int id = rs.getInt("user_id");
        String name = rs.getString("name");
        String email = rs.getString("email");
        String password = rs.getString("password");
        Role role = Role.valueOf(rs.getString("role"));

        if (role == Role.STUDENT) {
            Student student = new Student(id, name, email, password);
            String preferences = rs.getString("career_preferences");
            if (preferences != null) {
                student.setPreferences(preferences);
            }
            return student;
        }

        return new CareerAdviser(id, name, email, password);
    }

    /**
     * Loads a student's interests, skill ratings and qualifications into the student object.
     *
     * @param con
     * @param student
     * @throws SQLException
     */
    private static void loadStudentDetails(Connection con, Student student) throws SQLException {

        // Interests
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT interest_name FROM Interests WHERE user_id = ?")) {
            ps.setInt(1, student.getUserId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    student.addInterest(rs.getString("interest_name"));
                }
            }
        }

        // Skill ratings. The database already keeps ratings between 1 and 5.
        String skillSql = "SELECT s.skill_id, s.skill_name, ss.proficiency "
                + "FROM Student_Skills ss JOIN Skills s ON ss.skill_id = s.skill_id WHERE ss.user_id = ?";

        try (PreparedStatement ps = con.prepareStatement(skillSql)) {
            ps.setInt(1, student.getUserId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Skill skill = new Skill(rs.getInt("skill_id"), rs.getString("skill_name"));
                    try {
                        student.addOrUpdateSkill(skill, rs.getInt("proficiency"));
                    } catch (ValidationException e) {
                        throw new IllegalStateException("Invalid rating stored in the database", e);
                    }
                }
            }
        }

        // Qualifications
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT qualification_id, title, institution, level FROM Qualifications WHERE user_id = ?")) {
            ps.setInt(1, student.getUserId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    student.addQualification(new Qualification(
                            rs.getInt("qualification_id"),
                            rs.getString("title"),
                            rs.getString("institution"),
                            rs.getString("level")));
                }
            }
        }
    }
}
