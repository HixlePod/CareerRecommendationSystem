package career.system.aru.API;

import career.system.aru.DataObjects.Career;
import career.system.aru.Database.Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// SID: 2408313
// API for the Careers section of the database following the CRUD operations. (Create, Read, Update & Delete)
public class CareerAPI {

    // Add a new career to the SQL database. Create part of CRUD
    public static void addCareer(String name, String description) throws SQLException {

        String SQL = "INSERT INTO Careers (career_name, description) VALUES (?, ?)";

        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(SQL)) {

            ps.setString(1, name);
            ps.setString(2, description);
            ps.executeUpdate();
        }
    }

    // Gets all the careers from the database represented as a list of strings. Read part of CRUD.
    public static List<String> getCareers() throws SQLException {

        List<String> careers = new ArrayList<>();

        String SQL = "SELECT career_name FROM Careers";

        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(SQL); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                careers.add(rs.getString("career_name"));
            }
        }

        return careers;
    }

    // Get a career from the database via int ID returned as a Career Object. Read part of CRUD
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

    // Get a career from the database via String name returned as a Career Object. Read part of CRUD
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

    // Update a career from the database. Update part of CRUD.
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
}
