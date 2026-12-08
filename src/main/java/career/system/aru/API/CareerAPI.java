package career.system.aru.API;

import career.system.aru.DataObjects.Career;
import career.system.aru.DataObjects.Requirement;
import career.system.aru.Database.Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * @author Jimmy Gall. Student ID: 2408313
 * @version 1.0
 */
public class CareerAPI {

    public static void addCareer(String name, String description) throws SQLException {

        String SQL = "INSERT INTO Careers (career_name, description) VALUES (?, ?)";

        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(SQL)) {

            ps.setString(1, name);
            ps.setString(2, description);
            ps.executeUpdate();
        }
    }

    public static void setRequirement(int careerId, int skillId, int requiredLevel) throws SQLException {

        if (requiredLevel < 1 || requiredLevel > 5) {
            throw new IllegalArgumentException("Required level must be between 1 and 5.");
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


    public static List<Career> getAllCareers() throws SQLException {

        List<Career> careers = new ArrayList<>();

        String SQL = "SELECT * FROM Careers ORDER BY career_name";

        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                careers.add(new Career(rs.getInt("career_id"), rs.getString("career_name"), rs.getString("description")));
            }
        }

        return careers;
    }

    public static Career getCareer(int id) throws SQLException {

        String SQL = "SELECT * FROM Careers WHERE career_id = ?";

        try (Connection connection = Database.getConnection();
             PreparedStatement ps = connection.prepareStatement(SQL)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Career(rs.getInt("career_id"), rs.getString("career_name"), rs.getString("description"));
                }
            }
        }

        return null;
    }

    public static Career getCareer(String name) throws SQLException {

        String SQL = "SELECT * FROM Careers WHERE career_name = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL)) {

            ps.setString(1, name);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Career(rs.getInt("career_id"), rs.getString("career_name"), rs.getString("description"));
                }
            }
        }

        return null;
    }

    public static void updateCareer(int id, String name, String description) throws SQLException {

        String SQL = "UPDATE Careers SET career_name = ?, description = ? WHERE career_id = ?";

        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(SQL)) {

            ps.setString(1, name);
            ps.setString(2, description);
            ps.setInt(3, id);
            ps.executeUpdate();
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

    // Delete: remove one skill requirement from a career.
    public static void removeRequirement(int careerId, int skillId) throws SQLException {

        String SQL = "DELETE FROM Career_Skill_Requirements WHERE career_id = ? AND skill_id = ?";

        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(SQL)) {
            ps.setInt(1, careerId);
            ps.setInt(2, skillId);
            ps.executeUpdate();
        }
    }
}
