package careersystem.DataObjects;

/*
 * name yunus
 * student id 2509986
 * a qualification on a student profile
 * has the title institution and level
 */

// qualifications such as this course bsc software engineering
public class Qualification {
    private int qualificationId;
    private String title;
    private String institution;
    private String level;

    public Qualification(int qualificationId, String title, String institution, String level) {
        this.qualificationId = qualificationId;
        this.title = title;
        this.institution = institution;
        this.level = level;
    }

    public int getQualificationId() { return qualificationId; }
    public void setQualificationId(int qualificationId) { this.qualificationId = qualificationId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getInstitution() { return institution; }
    public void setInstitution(String institution) { this.institution = institution; }
    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }

    // overrides the normal string so lists on screen show something readable
    @Override
    public String toString() {
        return title + " - " + institution + " (" + level + ")";
    }
}