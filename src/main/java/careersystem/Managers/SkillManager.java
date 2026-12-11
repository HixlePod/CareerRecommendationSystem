package careersystem.Managers;


/*
 * name yunus
 * student id 2509986
 * finds a skill by its name in the database
 * if the skill isnt there yet it gets added so it can be used straight away
 */

import careersystem.API.SkillAPI;
import careersystem.DataObjects.Skill;
import careersystem.Exceptions.ValidationException;
import careersystem.Validator;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// used by the student profile and the adviser career screen so both use the same skills
public class SkillManager {

    // gives back the skill with this name and adds it first if it doesnt exist
    public static Skill findOrCreate(String name) throws ValidationException, SQLException {
        Validator.checkNotBlank(name, "Skill name");
        String trimmed = name.trim();
        Skill skill = find(trimmed);
        if (skill == null) {
            SkillAPI.addSkill(trimmed);
            skill = find(trimmed);
        }
        return skill;
    }

    // just the names so they can go in a drop down box
    public static List<String> getSkillNames() throws SQLException {
        List<String> names = new ArrayList<>();
        for (Skill skill : SkillAPI.getSkills()) {
            names.add(skill.getName());
        }
        return names;
    }

    // ignores capitals so Java and java count as the same skill
    private static Skill find(String name) throws SQLException {
        for (Skill skill : SkillAPI.getSkills()) {
            if (skill.getName().equalsIgnoreCase(name)) {
                return skill;
            }
        }
        return null;
    }
}