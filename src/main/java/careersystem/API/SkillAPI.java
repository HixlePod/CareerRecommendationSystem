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
 * @author Jimmy Gall. Student ID: 2408313
 * @version 1.0
 */
public class SkillAPI {

    // Create: add a new skill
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

    // Read: get every skill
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

    // Update: change a skill's name and category.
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

    // Delete: remove a skill. Related rows are removed automatically (ON DELETE CASCADE).
    public static void deleteSkill(int id) throws SQLException {

        String SQL = "DELETE FROM Skills WHERE skill_id = ?";

        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(SQL)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // Create or update a student's rating (1 to 5) for a skill.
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

    // Read a student skills.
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
