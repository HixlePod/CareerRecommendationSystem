package careersystem.DataObjects;

/**
 * One skill requirement of a career: The skill and the level a student needs in it as an object.
 *
 * @author Jimmy Gall. Student ID: 2408313
 * @version 1.0
 */
public class Requirement {

    private final int careerId;
    private final int skillId;
    private final String skillName;
    private final int requiredLevel;

    public Requirement(int careerId, int skillId, String skillName, int requiredLevel) {
        this.careerId = careerId;
        this.skillId = skillId;
        this.skillName = skillName;
        this.requiredLevel = requiredLevel;

    }

    public int getCareerId() {
        return careerId;
    }

    public int getSkillId() {
        return skillId;
    }

    public String getSkillName() {
        return skillName;
    }

    public int getRequiredLevel() {
        return requiredLevel;
    }
}
