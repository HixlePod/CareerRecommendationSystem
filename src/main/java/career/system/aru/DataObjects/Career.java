package career.system.aru.DataObjects;

/**
 * @author Jimmy Gall. Student ID: 2408313
 * @version 1.0
 */
public class Career {

    private int careerId;
    private String careerName;
    private String description;

    public Career(int careerId, String careerName, String description) {
        this.careerId = careerId;
        this.careerName = careerName;
        this.description = description;
    }

    public int getCareerId() {
        return careerId;
    }

    public String getCareerName() {
        return careerName;
    }

    public String getDescription() {
        return description;
    }
}
