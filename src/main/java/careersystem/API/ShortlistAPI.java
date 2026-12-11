package careersystem.API;

import careersystem.DataObjects.Career;
import careersystem.Database.Database;
import careersystem.Exceptions.ValidationException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * API to manage the Shortlist table of the database.
 *
 * @author Jimmy Gall. Student ID: 2408313
 * @version 1.0
 */
public class ShortlistAPI {

    /**
     * Adds a career to a student's shortlist.
     *
     * @param userId
     * @param careerId
     * @throws SQLException
     * @throws ValidationException
     */
    public static void addCareer(int userId, int careerId) throws SQLException, ValidationException {

        String SQL = "INSERT INTO Shortlist (user_id, career_id) VALUES (?, ?)";

        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(SQL)) {
            ps.setInt(1, userId);
            ps.setInt(2, careerId);
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new ValidationException("That career is already in your shortlist.");
        }
    }

    /**
     * Removes a career from a student's shortlist.
     *
     * @param userId
     * @param careerId
     * @throws SQLException
     */
    public static void removeCareer(int userId, int careerId) throws SQLException {

        String SQL = "DELETE FROM Shortlist WHERE user_id = ? AND career_id = ?";

        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(SQL)) {
            ps.setInt(1, userId);
            ps.setInt(2, careerId);
            ps.executeUpdate();
        }
    }

    /**
     * Returns a student's shortlisted careers, sorted by title, each with its requirements loaded.
     *
     * @param userId
     * @return the shortlisted careers, or an empty list if there are none
     * @throws SQLException
     * @throws ValidationException
     */
    public static List<Career> getShortlist(int userId) throws SQLException, ValidationException {

        List<Integer> careerIds = new ArrayList<>();
        String SQL = "SELECT s.career_id FROM Shortlist s JOIN Careers c ON s.career_id = c.career_id "
                + "WHERE s.user_id = ? ORDER BY c.title";

        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(SQL)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    careerIds.add(rs.getInt("career_id"));
                }
            }
        }

        List<Career> careers = new ArrayList<>();
        for (int id : careerIds) {
            Career career = CareerAPI.getCareer(id);
            if (career != null) {
                careers.add(career);
            }
        }
        return careers;
    }
}
