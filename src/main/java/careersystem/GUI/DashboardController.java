// Tyler Constable 2506776

package careersystem.GUI;

import careersystem.Exceptions.AuthenticationException;
import careersystem.Exceptions.ValidationException;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.util.Optional;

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

    // opens a small pop up to change the password, both dashboards inherit this too
    @FXML
    public void changePassword() {
        // the pop up is made in code because its only two boxes
        PasswordField oldField = new PasswordField();
        oldField.setPromptText("Current password");
        PasswordField newField = new PasswordField();
        newField.setPromptText("New password (8 or more characters)");

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Change password");
        dialog.getDialogPane().setContent(new VBox(10, oldField, newField));
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        // only changes it if ok was pressed
        Optional<ButtonType> answer = dialog.showAndWait();
        if (answer.isEmpty() || answer.get() != ButtonType.OK) {
            return;
        }
        try {
            // yunuses changePassword() checks the old one is right before changing anything
            Session.getSavedAccount().changePassword(oldField.getText(), newField.getText());
            Messages.popup(Alert.AlertType.INFORMATION, "Password changed");
        } catch (AuthenticationException | ValidationException e) {
            Messages.popup(Alert.AlertType.ERROR, e.getMessage());
        } catch (SQLException e) {
            Messages.popup(Alert.AlertType.ERROR, "Could not save to the database: " + e.getMessage());
        }
    }

    // deletes the account after asking first, then goes back to log in
    @FXML
    public void deleteAccount() {
        if (!Messages.confirm("This will permanently delete your account and everything saved on it. Continue?")) {
            return;
        }
        try {
            Session.getSavedAccount().deleteAccount();
            SceneManager.switchTo("Login.fxml", "Login");
        } catch (AuthenticationException e) {
            Messages.popup(Alert.AlertType.ERROR, e.getMessage());
        } catch (SQLException e) {
            Messages.popup(Alert.AlertType.ERROR, "Could not delete the account: " + e.getMessage());
        }
    }
}