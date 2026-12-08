package careersystem;

import careersystem.API.CareerAPI;
import careersystem.API.SkillAPI;
import careersystem.DataObjects.Career;
import careersystem.DataObjects.CareerSkill;
import careersystem.Exceptions.ValidationException;

import java.sql.SQLException;

public class Main {
    public static void main(String[] args) throws SQLException, ValidationException {

        try {
            SkillAPI.addSkill("Java Programming");
        } catch (ValidationException e) {
            System.out.println("Skill: " + e.getMessage());
        }

        try {
            CareerAPI.addCareer("Software Developer", "Builds software.", "Technology");
        } catch (ValidationException e) {
            System.out.println("Career: " + e.getMessage());
        }

        try {
            CareerAPI.setRequirement(1, 1, 4);   // Software Developer needs Java Programming at level 4
        } catch (ValidationException e) {
            System.out.println("Requirement: " + e.getMessage());
        }

        for (Career career : CareerAPI.getAllCareers()) {
            System.out.println(career.getCareerId() + ": " + career.getTitle() + " (" + career.getCategory() + ")");
            for (CareerSkill cs : career.getRequiredSkills()) {
                System.out.println("  needs " + cs.getSkill().getName() + " at " + cs.getRequiredLevel());
            }
        }
    }
}