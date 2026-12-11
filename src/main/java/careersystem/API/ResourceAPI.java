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
 * API to manage the Resource table of the database.
 *
 * @author Jimmy Gall. Student ID: 2408313
 * @version 1.0
 */
public class ResourceAPI {

    private static final String RESOURCE_SELECT = "SELECT r.resource_id, r.title, r.link, s.skill_id, s.skill_name FROM Resources r JOIN Skills s ON r.skill_id = s.skill_id ";

    /**
     * Adds a learning resource for a skill.
     *
     * @param title
     * @param link
     * @param skillId
     * @throws SQLException
     * @throws ValidationException
     */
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

    /**
     * Returns every resource, sorted by title.
     *
     * @return All resources ordered by title.
     * @throws SQLException
     */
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

    /**
     * Returns one resource.
     *
     * @param id
     * @return The resource
     * @throws SQLException
     */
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

    /**
     * Returns the resources linked to one skill. Used when suggesting learning for skill gaps.
     *
     * @param skillId
     * @return The matching resources, or an empty list if there are none
     * @throws SQLException
     */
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

    /**
     * Changes a resource's details.
     *
     * @param id
     * @param title
     * @param link
     * @param skillId
     * @throws SQLException
     * @throws ValidationException
     */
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

    /**
     * Deletes a resource.
     *
     * @param id
     * @throws SQLException
     */
    public static void deleteResource(int id) throws SQLException {

        String SQL = "DELETE FROM Resources WHERE resource_id = ?";

        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(SQL)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /**
     * Records that a resource helps develop a skill.
     *
     * @param resourceId
     * @param skillId
     * @throws SQLException
     */
    public static void linkResourceToSkill(int resourceId, int skillId) throws SQLException {

        String SQL = "INSERT INTO Skill_Resources (skill_id, resource_id) VALUES (?, ?)";

        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(SQL)) {
            ps.setInt(1, skillId);
            ps.setInt(2, resourceId);
            ps.executeUpdate();
        }
    }

    /**
     * Converts the current row of a resource result set into a LearningResource object.
     *
     * @param rs
     * @return the resource object, with its linked skill
     * @throws SQLException
     */
    private static LearningResource mapResource(ResultSet rs) throws SQLException {
        Skill skill = new Skill(rs.getInt("skill_id"), rs.getString("skill_name"));
        return new LearningResource(
                rs.getInt("resource_id"),
                rs.getString("title"),
                rs.getString("link"),
                skill);
    }
}
