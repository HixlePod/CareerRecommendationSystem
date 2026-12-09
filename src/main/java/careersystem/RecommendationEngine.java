/*
name: Ashley Hare
student id: 2507030
*/
package careersystem;

import careersystem.DataObjects.*;

import java.util.ArrayList;
import java.util.List;

// Recommends career based on the student's skills, interests and preferences
// Points given for each factor of recommendation
public class RecommendationEngine {
    private static final int SKILL_POINTS = 80;
    private static final int INTEREST_POINTS = 10;
    private static final int PREFERENCE_POINTS = 10;

    // Checks all careers and returns recommendations in order based on scores
    public List<Recommendation> recommend(Student student, List<Career> careers, List<LearningResource> resources) {
        List<Recommendation> results = new ArrayList<>();
        for (Career career : careers) {
            Recommendation recommendation = compare(student, career, resources);
            if (recommendation.getScore() > 0) {
                addInOrder(results, recommendation);
            }
        }
        return results;
    }

    // Compares student skills and skills needed for the career
    private Recommendation compare(Student student, Career career, List<LearningResource> resources) {
        List<CareerSkill> matched = new ArrayList<>();
        List<CareerSkill> gaps = new ArrayList<>();

        // Separates matching and missing skills
        for (CareerSkill needed : career.getRequiredSkills()) {
            if (getRating(student, needed.getSkill()) >= needed.getRequiredLevel()) {
                matched.add(needed);
            } else {
                gaps.add(needed);
            }
        }
        // Calculates score and finds resources for missing skills
        int score = calculateScore(student, career);
        return new Recommendation(career, score, matched, gaps, findResources(gaps, resources));
    }

    // Calculate suitability of career for the student
    private int calculateScore(Student student, Career career) {
        double score = 0;
        List<CareerSkill> requiredSkills = career.getRequiredSkills();
        // Gives points based on how much the students skill matches
        for (CareerSkill needed : requiredSkills) {
            // being better than the required level does not give extra points
            int rating = Math.min(getRating(student, needed.getSkill()), needed.getRequiredLevel());
            double match = (double) rating / needed.getRequiredLevel();
            score += match * SKILL_POINTS / requiredSkills.size();
        }
        // Adds points if career category matches student interest
        for (String interest : student.getInterests()) {
            if (interest.equalsIgnoreCase(career.getCategory())) {
                score += INTEREST_POINTS;
                break;
            }
        }
        // Adds points if career category matches the students preferences
        if (student.getPreferences().toLowerCase().contains(career.getCategory().toLowerCase())) {
            score += PREFERENCE_POINTS;
        }
        return (int) Math.round(score);
    }

    // Find student's rating for a certain skill
    private int getRating(Student student, Skill skill) {
        for (StudentSkill studentSkill : student.getSkills()) {
            if (studentSkill.getSkill().getName().equalsIgnoreCase(skill.getName())) {
                return studentSkill.getRating();
            }
        }
        return 0;
    }

    // Find learning resource for the skills the student is missing
    private List<LearningResource> findResources(List<CareerSkill> gaps, List<LearningResource> resources) {
        List<LearningResource> found = new ArrayList<>();
        for (CareerSkill gap : gaps) {
            for (LearningResource resource : resources) {
                if (resource.getSkill().getName().equalsIgnoreCase(gap.getSkill().getName())) {
                    found.add(resource);
                }
            }
        }
        return found;
    }

    // Add recommendations in order descending from the highest score
    private void addInOrder(List<Recommendation> results, Recommendation recommendation) {
        int position = 0;

        while (position < results.size() && results.get(position).getScore() >= recommendation.getScore()) {
            position++;
        }
        results.add(position, recommendation);
    }
}