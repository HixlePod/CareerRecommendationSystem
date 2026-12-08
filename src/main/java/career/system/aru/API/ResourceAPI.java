package career.system.aru.API;

import career.system.aru.DataObjects.Resource;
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
public class ResourceAPI {

    // Create: add a new learning resource.
    public static void addResource(String title, String type, String url, String description) throws SQLException {

        String SQL = "INSERT INTO Resources (title, resource_type, url, description) VALUES (?, ?, ?, ?)";

        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(SQL)) {
            ps.setString(1, title);
            ps.setString(2, type);
            ps.setString(3, url);
            ps.setString(4, description);
            ps.executeUpdate();
        }
    }

    // Read: get every resource.
    public static List<Resource> getResources() throws SQLException {

        List<Resource> resources = new ArrayList<>();

        String SQL = "SELECT * FROM Resources ORDER BY title";

        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                resources.add(mapResource(rs));
            }
        }

        return resources;
    }

    // Read: get one resource by ID, or null if it does not exist.
    public static Resource getResource(int id) throws SQLException {

        String SQL = "SELECT * FROM Resources WHERE resource_id = ?";

        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(SQL)) {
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
    public static List<Resource> getResourcesForSkill(int skillId) throws SQLException {

        List<Resource> resources = new ArrayList<>();

        String SQL = "SELECT r.* FROM Resources r "
                + "JOIN Skill_Resources sr ON r.resource_id = sr.resource_id "
                + "WHERE sr.skill_id = ?";

        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(SQL)) {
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
    public static void updateResource(int id, String title, String type, String url, String description) throws SQLException {

        String SQL = "UPDATE Resources SET title = ?, resource_type = ?, url = ?, description = ? WHERE resource_id = ?";

        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(SQL)) {
            ps.setString(1, title);
            ps.setString(2, type);
            ps.setString(3, url);
            ps.setString(4, description);
            ps.setInt(5, id);
            ps.executeUpdate();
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
    private static Resource mapResource(ResultSet rs) throws SQLException {
        return new Resource(
                rs.getInt("resource_id"),
                rs.getString("title"),
                rs.getString("resource_type"),
                rs.getString("url"),
                rs.getString("description"));
    }
}
