// Tyler Constable 2506776

package careersystem.GUI;

import javafx.fxml.FXML;

// continues on from dashboard controller for advisers
public class AdviserDashboardController extends DashboardController {

    // only advisers have this button so goes here and not in dashboard controller
    // sends the adviser to the manage careers screen
    @FXML
    public void openManageCareers() {
        SceneManager.switchTo("ManageCareers.fxml", "Manage careers");
    }

    // sends the adviser to the manage learning resources screen
    @FXML
    public void openManageResources() {
        SceneManager.switchTo("ManageResources.fxml", "Manage resources");
    }

    // sends the adviser to the recommendations screen where they pick a student to look at
    // same screen the students use, it changes depending on who is logged in
    @FXML
    public void openStudentRecommendations() {
        SceneManager.switchTo("Recommendations.fxml", "Student recommendations");
    }
}
