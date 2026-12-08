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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Manage careers saved to the students shortlist
public class ShortlistManager {
    // Stores each shortlist based on the users ID
    private final Map<Integer, List<Career>> shortlists = new HashMap<>();
    // Adds a career to the shortlist

    public void addCareer(Student student, Career career) throws ValidationException {
        List<Career> shortlist = getShortlist(student);
        // Checks if career is already in the shortlist
        for (Career saved : shortlist) {
            if (saved.getCareerId() == career.getCareerId()) {
                throw new ValidationException(career.getTitle() + " is already in your shortlist");
            }
        }
        // Adds and saves the updated shortlist
        shortlist.add(career);
        shortlists.put(student.getUserId(), shortlist);
    }


    // Removes a career from the student's shortlist
    public void removeCareer(Student student, Career career) {
        List<Career> remaining = new ArrayList<>();
        // Keeps every career except what is being removed
        for (Career saved : getShortlist(student)) {
            if (saved.getCareerId() != career.getCareerId()) {
                remaining.add(saved);
            }
        }
        // Save updated shortlist
        shortlists.put(student.getUserId(), remaining);
    }

    // Returns the shortlist
    public List<Career> getShortlist(Student student) {
        // Return empty list if nothing is saved
        if (!shortlists.containsKey(student.getUserId())) {
            return new ArrayList<>();
        }
        // Returns a copy of the shortlist
        return new ArrayList<>(shortlists.get(student.getUserId()));
    }
}