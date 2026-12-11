package careersystem.API;

import careersystem.DataObjects.Skill;
import careersystem.Database.Database;
import careersystem.Exceptions.ValidationException;
import careersystem.Validator;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * API to manage the Skill table of the database.
 *
 * @author Jimmy Gall. Student ID: 2408313
 * @version 1.0
 */
public class SkillAPI {

    /**
     * Adds a skill to the catalogue.
     *
     * @param name
     * @throws SQLException
     * @throws ValidationException
     */
    public static void addSkill(String name) throws SQLException, ValidationException {

        Validator.checkNotBlank(name, "Skill name");

        String SQL = "INSERT INTO Skills (skill_name) VALUES (?)";

        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(SQL)) {
            ps.setString(1, name);
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new ValidationException("A skill called '" + name + "' already exists.");
        }
    }

    /**
     * Returns every skill in the catalogue, sorted by name.
     *
     * @return all skills, or an empty list if there are none
     * @throws SQLException
     */
    public static List<Skill> getSkills() throws SQLException {

        List<Skill> skills = new ArrayList<>();

        String SQL = "SELECT skill_id, skill_name FROM Skills ORDER BY skill_name";

        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                skills.add(new Skill(rs.getInt("skill_id"), rs.getString("skill_name")));
            }
        }

        return skills;
    }

    /**
     * Renames a skill. Links to the skill are kept, because they use its ID.
     *
     * @param id
     * @param name
     * @throws SQLException
     * @throws ValidationException
     */
    public static void updateSkill(int id, String name) throws SQLException, ValidationException {

        Validator.checkNotBlank(name, "Skill name");

        String SQL = "UPDATE Skills SET skill_name = ? WHERE skill_id = ?";

        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(SQL)) {
            ps.setString(1, name);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new ValidationException("Another skill is already called '" + name + "'.");
        }
    }

    /**
     * Deletes a skill. Every rating, career requirement and learning resource that uses the skill
     * is also deleted (ON DELETE CASCADE).
     *
     * @param id
     * @throws SQLException
     */
    public static void deleteSkill(int id) throws SQLException {

        String SQL = "DELETE FROM Skills WHERE skill_id = ?";

        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(SQL)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /**
     * Creates or updates a student's rating for a skill.
     *
     * @param userId
     * @param skillId
     * @param proficiency
     * @throws SQLException
     */
    public static void setStudentSkill(int userId, int skillId, int proficiency) throws SQLException {

        if (proficiency < 1 || proficiency > 5) {
            throw new IllegalArgumentException("Proficiency must be between 1 and 5.");
        }

        String SQL = "INSERT INTO Student_Skills (user_id, skill_id, proficiency) VALUES (?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE proficiency = ?";

        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(SQL)) {
            ps.setInt(1, userId);
            ps.setInt(2, skillId);
            ps.setInt(3, proficiency);
            ps.setInt(4, proficiency);
            ps.executeUpdate();
        }
    }

    /**
     * Returns a student's skill ratings, keyed by skill name.
     *
     * @param userId
     * @return a map from skill name to rating (1 to 5), empty if the student has rated nothing
     * @throws SQLException
     */
    public static Map<String, Integer> getStudentSkills(int userId) throws SQLException {

        Map<String, Integer> ratings = new HashMap<>();

        String SQL = "SELECT s.skill_name, ss.proficiency FROM Student_Skills ss "
                + "JOIN Skills s ON ss.skill_id = s.skill_id WHERE ss.user_id = ?";

        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(SQL)) {
            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ratings.put(rs.getString("skill_name"), rs.getInt("proficiency"));
                }
            }
        }

        return ratings;
    }
}
