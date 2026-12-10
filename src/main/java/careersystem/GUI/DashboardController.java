// Tyler Constable 2506776

package careersystem.GUI;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public abstract class DashboardController {

    // here were allowing the java code to see the welcome label so it can edit it
    @FXML protected Label welcomeLabel;

    // initialize makes it so javaFX immediately adds the name of the current user to welcome before the screen is seen.
    @FXML
    public void initialize() {
        welcomeLabel.setText("Welcome, " + Session.getCurrentUser().getName());
    }

    // when the log out button is pressed, this calls yunuses logout() which empties the current user and then sets the scene back to log in
    @FXML
    public void logoutSystem() {
        Session.getSavedAccount().logout();
        SceneManager.switchTo("Login.fxml", "Login");

        }

    // switches the scene to career browser when the button is pressed, written here so both dashboards inherit it
    @FXML
    public void openCareers() {
        SceneManager.switchTo("CareerBrowser.fxml", "Careers");

    }
}