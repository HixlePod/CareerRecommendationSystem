/*
name: Ashley Hare
student id: 2507030
*/
package careersystem.Managers;

import careersystem.API.ShortlistAPI;
import careersystem.DataObjects.Career;
import careersystem.DataObjects.Student;
import careersystem.Exceptions.ValidationException;

import java.sql.SQLException;
import java.util.List;

// Manage careers saved to the students shortlist
// Shortlists are saved in the database so they are still there after logging out
public class ShortlistManager {
    // Adds a career to the shortlist

    public void addCareer(Student student, Career career) throws ValidationException, SQLException {
        // Checks a career has been chosen
        if (career == null) {
            throw new ValidationException("Select a career first");
        }
        // Checks if career is already in the shortlist
        for (Career saved : getShortlist(student)) {
            if (saved.getCareerId() == career.getCareerId()) {
                throw new ValidationException(career.getTitle() + " is already in your shortlist");
            }
        }
        // Adds and saves the career to the database
        ShortlistAPI.addCareer(student.getUserId(), career.getCareerId());
    }


    // Removes a career from the student's shortlist
    public void removeCareer(Student student, Career career) throws ValidationException, SQLException {
        // Checks a career has been chosen
        if (career == null) {
            throw new ValidationException("Select a career to remove");
        }
        // Removes the career from the database
        ShortlistAPI.removeCareer(student.getUserId(), career.getCareerId());
    }

    // Returns the shortlist
    public List<Career> getShortlist(Student student) throws ValidationException, SQLException {
        // Returns the student's saved careers from the database
        return ShortlistAPI.getShortlist(student.getUserId());
    }
}
