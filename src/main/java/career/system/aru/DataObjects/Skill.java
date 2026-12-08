package career.system.aru.DataObjects;

// SID: 2408313
// A skill from the Skills table.
public class Skill {

    private final int skillId;
    private final String skillName;
    private final String category;

    public Skill(int skillId, String skillName, String category) {
        this.skillId = skillId;
        this.skillName = skillName;
        this.category = category;
    }

    public int getSkillId() {
        return skillId;
    }

    public String getSkillName() {
        return skillName;
    }

    public String getCategory() {
        return category;
    }
}
