// Tyler Constable 2506776

package careersystem.GUI;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import careersystem.DataObjects.User;
import careersystem.Exceptions.AuthenticationException;

public class LoginController {

    // connects the java to the fxml file so the code can read whats inputted in the log in boxes
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    // runs when the log in button is pressed
    @FXML
    public void loginSystem() {
        try {
            // reads what was typed in the log in boxes and checks if it matches a user in account manager
            User user = Session.getSavedAccount().login(emailField.getText(), passwordField.getText());
            // whatever is matched makes scene manager open the scene corresponding to that account type
            SceneManager.openDashboard(user);
        } catch (AuthenticationException e) {
            // if yunuses login() doesnt return a user, show the error message on screen instead of crashing
            errorLabel.setText(e.getMessage());
        }

    }
}