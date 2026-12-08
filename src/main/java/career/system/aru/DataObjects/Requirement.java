package career.system.aru.DataObjects;

// SID: 2408313
// One skill requirement for a career.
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
