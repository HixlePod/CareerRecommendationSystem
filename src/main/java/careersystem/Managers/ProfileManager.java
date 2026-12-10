package careersystem.Managers;


/*
 * name yunus
 * student id 2509986
 * handles changes to a students profile
 * saves qualifications interests preferences and skill ratings to the database
 */

import careersystem.API.SkillAPI;
import careersystem.API.UserAPI;
import careersystem.DataObjects.Qualification;
import careersystem.DataObjects.Skill;
import careersystem.DataObjects.Student;
import careersystem.Exceptions.ValidationException;
import careersystem.Validator;

import java.sql.SQLException;

// every change is checked first then saved to the database then the student object is updated
// so the screen and the database always show the same thing
public class ProfileManager {

    // adds a new skill or changes the rating if they already have it
    public void saveSkill(Student student, String skillName, int rating) throws ValidationException, SQLException {
        Skill skill = SkillManager.findOrCreate(skillName);
        // this checks the rating is 1 to 5 before anything is saved
        student.addOrUpdateSkill(skill, rating);
        SkillAPI.setStudentSkill(student.getUserId(), skill.getSkillId(), rating);
    }

    public void addInterest(Student student, String interest) throws ValidationException, SQLException {
        Validator.checkNotBlank(interest, "Interest");
        String trimmed = interest.trim();
        // stops the same interest being added twice
        for (String saved : student.getInterests()) {
            if (saved.equalsIgnoreCase(trimmed)) {
                throw new ValidationException(trimmed + " is already one of your interests");
            }
        }
        UserAPI.addInterest(student.getUserId(), trimmed);
        student.addInterest(trimmed);
    }

    public void removeInterest(Student student, String interest) throws ValidationException, SQLException {
        if (interest == null) {
            throw new ValidationException("Select an interest to remove");
        }
        UserAPI.removeInterest(student.getUserId(), interest);
        student.removeInterest(interest);
    }

    public void addQualification(Student student, String title, String institution, String level)
            throws ValidationException, SQLException {
        Validator.checkNotBlank(title, "Qualification title");
        Validator.checkNotBlank(institution, "Institution");
        Validator.checkNotBlank(level, "Level");
        // id is 0 until the database gives it one
        Qualification q = new Qualification(0, title.trim(), institution.trim(), level.trim());
        UserAPI.addQualification(student.getUserId(), q);
        student.addQualification(q);
    }

    public void removeQualification(Student student, Qualification q) throws ValidationException, SQLException {
        if (q == null) {
            throw new ValidationException("Select a qualification to remove");
        }
        UserAPI.deleteQualification(q.getQualificationId());
        student.removeQualification(q);
    }

    // preferences can be left empty so there is no blank check here
    public void savePreferences(Student student, String preferences) throws SQLException {
        String text = preferences == null ? "" : preferences.trim();
        UserAPI.updatePreferences(student.getUserId(), text);
        student.setPreferences(text);
    }
}