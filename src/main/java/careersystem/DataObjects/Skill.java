package careersystem.DataObjects;

/*
 * name yunus
 * student id 2509986
 * a single skill like java with an id and a name
 */

public class Skill {
    private int skillId;
    private final String name;

    public Skill(int skillId, String name) {
        this.skillId = skillId;
        this.name = name;
    }
    public int getSkillId() {return skillId;}
    public void setSkillId(int skillId) {this.skillId = skillId;}
    public String getName() {return name;}
}
