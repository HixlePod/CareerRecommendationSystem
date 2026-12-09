package careersystem.API;

import careersystem.DataObjects.*;
import careersystem.Database.Database;
import careersystem.Exceptions.ValidationException;
import careersystem.Validator;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * @author Jimmy Gall. Student ID: 2408313
 * @version 1.0
 */
public class CareerAPI {

    private static final String CAREER_SELECT = "SELECT career_id, title, description, category FROM Careers ";

    public static void addCareer(String title, String description, String category)
            throws SQLException, ValidationException {

        Validator.checkNotBlank(title, "Title");
        Validator.checkNotBlank(category, "Category");

        String SQL = "INSERT INTO Careers (title, description, category) VALUES (?, ?, ?)";

        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(SQL)) {
            ps.setString(1, title);
            ps.setString(2, description);
            ps.setString(3, category);
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new ValidationException("A career called '" + title + "' already exists.");
        }
    }

    public static List<Career> getAllCareers() throws SQLException, ValidationException {

        List<Career> careers = new ArrayList<>();

        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(CAREER_SELECT + "ORDER BY title");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Career career = mapCareer(rs);
                loadRequirements(con, career);
                careers.add(career);
            }
        }

        return careers;
    }

    public static Career getCareer(int id) throws SQLException, ValidationException {

        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(CAREER_SELECT + "WHERE career_id = ?")) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Career career = mapCareer(rs);
                loadRequirements(con, career);
                return career;
            }
        }
    }

    public static void updateCareer(int id, String title, String description, String category)
            throws SQLException, ValidationException {

        Validator.checkNotBlank(title, "Title");
        Validator.checkNotBlank(category, "Category");

        String SQL = "UPDATE Careers SET title = ?, description = ?, category = ? WHERE career_id = ?";

        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(SQL)) {
            ps.setString(1, title);
            ps.setString(2, description);
            ps.setString(3, category);
            ps.setInt(4, id);
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new ValidationException("Another career is already called '" + title + "'.");
        }
    }

    // Delete a career from the database. Delete part of CRUD.
    public static void deleteCareer(int id) throws SQLException {

        String SQL = "DELETE FROM Careers WHERE career_id = ?";

        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(SQL)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public static void setRequirement(int careerId, int skillId, int requiredLevel)
            throws SQLException, ValidationException {

        if (requiredLevel < StudentSkill.MIN_RATING || requiredLevel > StudentSkill.MAX_RATING) {
            throw new ValidationException("Required level must be between "
                    + StudentSkill.MIN_RATING + " and " + StudentSkill.MAX_RATING);
        }

        String SQL = "INSERT INTO Career_Skill_Requirements (career_id, skill_id, required_level) VALUES (?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE required_level = ?";

        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(SQL)) {
            ps.setInt(1, careerId);
            ps.setInt(2, skillId);
            ps.setInt(3, requiredLevel);
            ps.setInt(4, requiredLevel);
            ps.executeUpdate();
        }
    }

    public static List<Requirement> getRequirements(int careerId) throws SQLException {

        List<Requirement> requirements = new ArrayList<>();

        String SQL = "SELECT r.career_id, r.skill_id, s.skill_name, r.required_level "
                + "FROM Career_Skill_Requirements r JOIN Skills s ON r.skill_id = s.skill_id "
                + "WHERE r.career_id = ?";

        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(SQL)) {
            ps.setInt(1, careerId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    requirements.add(new Requirement(
                            rs.getInt("career_id"),
                            rs.getInt("skill_id"),
                            rs.getString("skill_name"),
                            rs.getInt("required_level")));
                }
            }
        }

        return requirements;
    }

    // Delete: remove one skill requirement from a career.
    public static void removeRequirement(int careerId, int skillId) throws SQLException {

        String SQL = "DELETE FROM Career_Skill_Requirements WHERE career_id = ? AND skill_id = ?";

        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(SQL)) {
            ps.setInt(1, careerId);
            ps.setInt(2, skillId);
            ps.executeUpdate();
        }
    }

    private static Career mapCareer(ResultSet rs) throws SQLException {
        return new Career(
                rs.getInt("career_id"),
                rs.getString("title"),
                rs.getString("description"),
                rs.getString("category"));
    }

    private static void loadRequirements(Connection con, Career career) throws SQLException, ValidationException {

        String SQL = "SELECT s.skill_id, s.skill_name, r.required_level "
                + "FROM Career_Skill_Requirements r JOIN Skills s ON r.skill_id = s.skill_id "
                + "WHERE r.career_id = ?";

        try (PreparedStatement ps = con.prepareStatement(SQL)) {
            ps.setInt(1, career.getCareerId());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Skill skill = new Skill(rs.getInt("skill_id"), rs.getString("skill_name"));
                    career.addRequiredSkill(new CareerSkill(skill, rs.getInt("required_level")));
                }
            }
        }
    }
}
