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
}