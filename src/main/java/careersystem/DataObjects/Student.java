package careersystem.DataObjects;

import careersystem.Exceptions.ValidationException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
/*
 * name yunus
 * student id 2509986
 * a student user
 * stores their profile with qualifications interests preferences and skills
 */
// A student user with a profile
public class Student extends User {
    private final List<Qualification> qualifications = new ArrayList<>();
    private final List<String> interests = new ArrayList<>();
    private String preferences = "";
    // uses the skill name to find the skill so there are no doubles
    private final Map<String, StudentSkill> skills = new HashMap<>();

    // sends the details up to user and sets the role to student
    public Student(int userId, String name, String email, String password) {
        super(userId, name, email, password, Role.STUDENT);
    }

    @Override
    public String getDashboardName() {
        return "StudentDashboard";
    }
    // adding and removing things on the profile
    public void addQualification(Qualification q) { qualifications.add(q); }
    public void removeQualification(Qualification q) { qualifications.remove(q); }
    public void addInterest(String interest) { interests.add(interest); }
    public void removeInterest(String interest) { interests.remove(interest); }
    public void setPreferences(String preferences) { this.preferences = preferences; }

    // adds a new skill or changes the rating if they already have it
    // lower case so Java and java count as the same skill
    public void addOrUpdateSkill(Skill skill, int rating) throws ValidationException {
        skills.put(skill.getName().toLowerCase(), new StudentSkill(skill, rating));
    }

    public void removeSkill(String skillName) {
        skills.remove(skillName.toLowerCase());
    }
    // these give back a copy so other classes cant change the real list
    public List<Qualification> getQualifications() { return new ArrayList<>(qualifications); }
    public List<String> getInterests() { return new ArrayList<>(interests); }
    public String getPreferences() { return preferences; }
    public List<StudentSkill> getSkills() { return new ArrayList<>(skills.values()); }
}