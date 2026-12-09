/*
name: Ashley Hare
student id: 2507030
*/
package careersystem.DataObjects;

import careersystem.Exceptions.ValidationException;
import careersystem.Validator;

import java.util.ArrayList;
import java.util.List;

// Define the career and the skills it needs
public class Career {
    // Stores the career details
    private int careerId;
    private String title;
    private String description;
    private String category;
    // Stores the skills needed for the career
    private final List<CareerSkill> requiredSkills = new ArrayList<>();

    // Creates career
    public Career(int careerId, String title, String description, String category) {
        this.careerId = careerId;
        this.title = title;
        this.description = description;
        this.category = category;
    }
    // Adds skill to the career
    public void addRequiredSkill(CareerSkill skill) { requiredSkills.add(skill); }
    // Remove required skill from the career
    public void removeRequiredSkill(CareerSkill skill) { requiredSkills.remove(skill); }

    // Returns required skill lists
    public List<CareerSkill> getRequiredSkills() { return new ArrayList<>(requiredSkills); }



    // Getter and Setters for career ID, Title, career description and career category
    public int getCareerId() { return careerId; }
    public void setCareerId(int careerId) { this.careerId = careerId; }


    public String getTitle() { return title; }
    public void setTitle(String title) throws ValidationException {
        Validator.checkNotBlank(title, "Title");
        this.title = title;
    }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCategory() { return category; }
    public void setCategory(String category) throws ValidationException {
        Validator.checkNotBlank(category, "Category");
        this.category = category;
    }
}