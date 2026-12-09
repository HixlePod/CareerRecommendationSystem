/*
name: Ashley Hare
student id: 2507030
*/
package careersystem.Managers;

import careersystem.DataObjects.*;
import careersystem.Exceptions.AuthenticationException;
import careersystem.Exceptions.ValidationException;
import careersystem.RecommendationEngine;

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
            throws AuthenticationException {
        // Check if user is career adviser
        if (viewer == null || viewer.getRole() != Role.CAREER_ADVISER) {
            throw new AuthenticationException("Only career advisers can view student recommendations");
        }
        // returns empty list if there are no saved recommendations
        if (!savedRecommendations.containsKey(student.getUserId())) {
            return new ArrayList<>();
        }
        // Returns a copy of saved recommendations
        return new ArrayList<>(savedRecommendations.get(student.getUserId()));
    }
}