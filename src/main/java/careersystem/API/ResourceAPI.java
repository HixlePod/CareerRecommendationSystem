package careersystem.API;

import careersystem.DataObjects.LearningResource;
import careersystem.DataObjects.Resource;
import careersystem.DataObjects.Skill;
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
public class ResourceAPI {

    private static final String RESOURCE_SELECT = "SELECT r.resource_id, r.title, r.link, s.skill_id, s.skill_name FROM Resources r JOIN Skills s ON r.skill_id = s.skill_id ";

    // Create: add a new learning resource.
    public static void addResource(String title, String link, int skillId)
            throws SQLException, ValidationException {

        Validator.checkNotBlank(title, "Title");

        String SQL = "INSERT INTO Resources (title, link, skill_id) VALUES (?, ?, ?)";

        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(SQL)) {
            ps.setString(1, title);
            ps.setString(2, link);
            ps.setInt(3, skillId);
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new ValidationException("Choose a skill that exists in the catalogue.");
        }
    }

    // Read: get every resource.
    public static List<LearningResource> getResources() throws SQLException {

        List<LearningResource> resources = new ArrayList<>();

        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(RESOURCE_SELECT + "ORDER BY r.title");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                resources.add(mapResource(rs));
            }
        }

        return resources;
    }

    // Read: get one resource by ID, or null if it does not exist.
    public static LearningResource getResource(int id) throws SQLException {

        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(RESOURCE_SELECT + "WHERE r.resource_id = ?")) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResource(rs);
                }
            }
        }

        return null;
    }

    // Read: the resources that help with a given skill. Used when suggesting learning for skill gaps.
    public static List<LearningResource> getResourcesForSkill(int skillId) throws SQLException {

        List<LearningResource> resources = new ArrayList<>();

        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(RESOURCE_SELECT + "WHERE r.skill_id = ?")) {

            ps.setInt(1, skillId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resources.add(mapResource(rs));
                }
            }
        }

        return resources;
    }

    // Update: change a resource's details.
    public static void updateResource(int id, String title, String link, int skillId)
            throws SQLException, ValidationException {

        Validator.checkNotBlank(title, "Title");

        String SQL = "UPDATE Resources SET title = ?, link = ?, skill_id = ? WHERE resource_id = ?";

        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(SQL)) {
            ps.setString(1, title);
            ps.setString(2, link);
            ps.setInt(3, skillId);
            ps.setInt(4, id);
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new ValidationException("Choose a skill that exists in the catalogue.");
        }
    }

    // Delete: remove a resource and its skill links (ON DELETE CASCADE).
    public static void deleteResource(int id) throws SQLException {

        String SQL = "DELETE FROM Resources WHERE resource_id = ?";

        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(SQL)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // Link: say that a resource helps develop a skill.
    public static void linkResourceToSkill(int resourceId, int skillId) throws SQLException {

        String SQL = "INSERT INTO Skill_Resources (skill_id, resource_id) VALUES (?, ?)";

        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(SQL)) {
            ps.setInt(1, skillId);
            ps.setInt(2, resourceId);
            ps.executeUpdate();
        }
    }

    // Helper: turns one database row into a Resource object. Avoids repeating this code.
    private static LearningResource mapResource(ResultSet rs) throws SQLException {
        Skill skill = new Skill(rs.getInt("skill_id"), rs.getString("skill_name"));
        return new LearningResource(
                rs.getInt("resource_id"),
                rs.getString("title"),
                rs.getString("link"),
                skill);
    }
}
