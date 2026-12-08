/*
name: Ashley Hare
student id: 2507030
*/
package careersystem.Tests;

import careersystem.DataObjects.*;
import careersystem.Exceptions.AuthenticationException;
import careersystem.Exceptions.ValidationException;
import careersystem.Managers.RecommendationManager;
import careersystem.Managers.ShortlistManager;

import java.util.ArrayList;
import java.util.List;


public class RecommendationTest {
    public static void main(String[] args) {
        Student student = new Student(1, "Test Student", "student@example.com", "password1");
        CareerAdviser adviser = new CareerAdviser(2, "Test Adviser", "adviser@example.com", "password2");
        RecommendationManager recommendations = new RecommendationManager();
        ShortlistManager shortlists = new ShortlistManager();

        Skill java = new Skill(1, "Java");
        Skill sql = new Skill(2, "SQL");
        Skill design = new Skill(3, "Design");

        List<LearningResource> resources = new ArrayList<>();
        resources.add(new LearningResource(1, "SQL Tutorial", "https://www.w3schools.com/sql/", sql));
        resources.add(new LearningResource(2, "Design basics", "https://example.com/design", design));

        try {
            Career designer = new Career(1, "Graphic Designer", "Makes logos and posters", "Art");
            designer.addRequiredSkill(new CareerSkill(design, 4));
            Career developer = new Career(2, "Software Developer", "Builds programs", "Technology");
            developer.addRequiredSkill(new CareerSkill(java, 4));
            developer.addRequiredSkill(new CareerSkill(sql, 4));

            List<Career> careers = new ArrayList<>();
            careers.add(designer);
            careers.add(developer);

            student.addInterest("Technology");
            student.addOrUpdateSkill(java, 5);
            student.addOrUpdateSkill(sql, 2);
            student.addOrUpdateSkill(design, 1);

            for (Recommendation r : recommendations.generate(student, careers, resources)) {
                System.out.println(r.getCareer().getTitle() + " score " + r.getScore());
                for (CareerSkill skill : r.getMatchedSkills()) {
                    System.out.println("  matched " + skill.getSkill().getName());
                }
                for (CareerSkill skill : r.getSkillGaps()) {
                    System.out.println("  gap " + skill.getSkill().getName() + " needs " + skill.getRequiredLevel());
                }
                for (LearningResource resource : r.getResources()) {
                    System.out.println("  try " + resource.getTitle());
                }
            }

            System.out.println("Adviser can see "
                    + recommendations.viewStudentRecommendations(adviser, student).size());

            shortlists.addCareer(student, developer);
            System.out.println("Shortlist has " + shortlists.getShortlist(student).size());
            shortlists.removeCareer(student, developer);
            System.out.println("Shortlist has " + shortlists.getShortlist(student).size());

            shortlists.addCareer(student, designer);
            shortlists.addCareer(student, designer);
        } catch (ValidationException e) {
            System.out.println("Rejected: " + e.getMessage());
        } catch (AuthenticationException e) {
            System.out.println("Not allowed: " + e.getMessage());
        }

        try {
            recommendations.viewStudentRecommendations(student, student);
        } catch (AuthenticationException e) {
            System.out.println("Not allowed: " + e.getMessage());
        }
    }
}