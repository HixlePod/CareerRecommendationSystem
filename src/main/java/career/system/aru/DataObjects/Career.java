package career.system.aru.DataObjects;

// SID: 2408313
// Career object to easily access data received from the database.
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
