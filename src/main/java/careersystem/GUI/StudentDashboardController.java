// Tyler Constable 2506776

package careersystem.GUI;

import javafx.fxml.FXML;

// continues on from dashboard controller for students
public class StudentDashboardController extends DashboardController {

    // only students have these buttons so they go here and not in dashboard controller
    // sends the student to their profile to add skills, interests and qualifications
    @FXML
    public void openProfile() {
        SceneManager.switchTo("Profile.fxml", "My profile");
    }

    // sends the student to the recommendations screen
    @FXML
    public void openRecommendations() {
        SceneManager.switchTo("Recommendations.fxml", "Recommendations");
    }

    // sends the student to their saved shortlist
    @FXML
    public void openShortlist() {
        SceneManager.switchTo("Shortlist.fxml", "My shortlist");
    }
}