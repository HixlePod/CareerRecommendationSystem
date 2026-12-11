/*
name: Ashley Hare
student id: 2507030
*/
package careersystem.Managers;

import careersystem.API.CareerAPI;
import careersystem.API.ResourceAPI;
import careersystem.DataObjects.*;
import careersystem.Exceptions.AuthenticationException;
import careersystem.Exceptions.ValidationException;
import careersystem.RecommendationEngine;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Mangers creating, saving and viewing the career recommendations
public class RecommendationManager {
    // Creates the recommendation egine
    private final RecommendationEngine engine = new RecommendationEngine();
    // Stores the recommendation using the student's user ID
    private final Map<Integer, List<Recommendation>> savedRecommendations = new HashMap<>();

    // Creates and saves student recommendations using the careers and resources in the database
    public List<Recommendation> generate(Student student) throws ValidationException, SQLException {
        return generate(student, CareerAPI.getAllCareers(), ResourceAPI.getResources());
    }

    // Creates and saves student recommendations
    public List<Recommendation> generate(Student student, List<Career> careers, List<LearningResource> resources)
            throws ValidationException {
        // Ensures at least 1 skill has been added
        if (student.getSkills().isEmpty()) {
            throw new ValidationException("Add at least one skill to your profile first");
        }
        List<Recommendation> results = engine.recommend(student, careers, resources);
        savedRecommendations.put(student.getUserId(), results);
        // Returns a copy of the recommendations
        return new ArrayList<>(results);
    }
    // Allows career advisers to see student's saved recommendations
    public List<Recommendation> viewStudentRecommendations(User viewer, Student student)
            throws AuthenticationException, ValidationException, SQLException {
        // Check if user is career adviser
        if (viewer == null || viewer.getRole() != Role.CAREER_ADVISER) {
            throw new AuthenticationException("Only career advisers can view student recommendations");
        }
        // If the student hasn't generated any yet, they are generated from their saved profile
        if (!savedRecommendations.containsKey(student.getUserId())) {
            // returns empty list if the student has no skills to compare
            if (student.getSkills().isEmpty()) {
                return new ArrayList<>();
            }
            return generate(student);
        }
        // Returns a copy of saved recommendations
        return new ArrayList<>(savedRecommendations.get(student.getUserId()));
    }
}
