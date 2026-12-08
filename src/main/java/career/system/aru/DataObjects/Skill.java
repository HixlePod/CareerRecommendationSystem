package career.system.aru.DataObjects;

/**
 * @author Jimmy Gall. Student ID: 2408313
 * @version 1.0
 */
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
