/*
name: Ashley Hare
student id: 2507030
*/
package careersystem.DataObjects;

import careersystem.Exceptions.ValidationException;
import careersystem.Validator;

// Create the resource details
public class LearningResource {
    private int resourceId;
    private String title;
    private String link;
    private Skill skill;

    // Creates the actual resource with the stored details
    public LearningResource(int resourceId, String title, String link, Skill skill) {
        this.resourceId = resourceId;
        this.title = title;
        this.link = link;
        this.skill = skill;
    }

    // Getters and Setters for resource ID, resource Title, resource Link and Skills
    public int getResourceId() { return resourceId; }
    public void setResourceId(int resourceId) { this.resourceId = resourceId; }

    public String getTitle() { return title; }
    public void setTitle(String title) throws ValidationException {
        Validator.checkNotBlank(title, "Title");
        this.title = title;
    }

    public String getLink() { return link; }
    public void setLink(String link) { this.link = link; }

    public Skill getSkill() { return skill; }
    public void setSkill(Skill skill) { this.skill = skill; }

    // Shows the resource title and link in lists on screen
    @Override
    public String toString() {
        if (link == null || link.isBlank()) {
            return title + " (" + skill.getName() + ")";
        }
        return title + " (" + skill.getName() + ") - " + link;
    }
}