/*
name: Ashley Hare
student id: 2507030
*/
package careersystem.DataObjects;

import careersystem.Exceptions.ValidationException;

// Stores skill level to what a certain career needs
public class CareerSkill {
    // what skill the career needs
    private final Skill skill;
    // what the minimum level they need to have in the skill is
    private int requiredLevel;

    // Create career skill that has a required level
    public CareerSkill(Skill skill, int requiredLevel) throws ValidationException {
        checkLevel(requiredLevel);
        this.skill = skill;
        this.requiredLevel = requiredLevel;
    }

    // Returns the skill
    public Skill getSkill() { return skill; }
    // Returns the required level
    public int getRequiredLevel() { return requiredLevel; }

    // Update skill level required
    public void setRequiredLevel(int requiredLevel) throws ValidationException {
        checkLevel(requiredLevel);
        this.requiredLevel = requiredLevel;
    }


    // Checks if the level is within the allowed range
    private static void checkLevel(int level) throws ValidationException {
        if (level < StudentSkill.MIN_RATING || level > StudentSkill.MAX_RATING) {
            throw new ValidationException("Required level must be between "
                    + StudentSkill.MIN_RATING + " and " + StudentSkill.MAX_RATING);
        }
    }

    // Shows the skill name and the level needed in lists on screen
    @Override
    public String toString() {
        return skill.getName() + " (level " + requiredLevel + ")";
    }
}