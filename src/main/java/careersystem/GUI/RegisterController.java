// Tyler Constable 2506776

package careersystem.GUI;

import careersystem.DataObjects.Role;
import careersystem.Exceptions.ValidationException;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.sql.SQLException;

public class RegisterController {

    // connects the java to the boxes in the register fxml file
    @FXML private TextField nameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmField;
    @FXML private ComboBox<String> roleBox;
    @FXML private Label messageLabel;

    // fills the role drop down when the screen loads
    @FXML
    public void initialize() {
        roleBox.getItems().addAll("Student", "Career Adviser");
        roleBox.getSelectionModel().selectFirst();
    }

    // runs when the create account button is pressed
    @FXML
    public void registerAccount() {
        // checks both passwords match before sending anything to yunuses register()
        if (!passwordField.getText().equals(confirmField.getText())) {
            Messages.error(messageLabel, "Passwords do not match");
            return;
        }
        // turns the words in the drop down into the role the code uses
        Role role = "Career Adviser".equals(roleBox.getValue()) ? Role.CAREER_ADVISER : Role.STUDENT;

        try {
            Session.getSavedAccount().register(nameField.getText(), emailField.getText(), passwordField.getText(), role);
            Messages.success(messageLabel, "Account created, you can now log in");
            // empties the boxes so the same account isnt made twice by accident
            nameField.clear();
            emailField.clear();
            passwordField.clear();
            confirmField.clear();
        } catch (ValidationException e) {
            // shows whatever yunuses validator didnt like, for example a bad email
            Messages.error(messageLabel, e.getMessage());
        } catch (SQLException | IllegalStateException e) {
            Messages.error(messageLabel, "Could not connect to the database: " + e.getMessage());
        }
    }

    // when the back button is pressed go back to the log in screen
    @FXML
    public void backToLogin() {
        SceneManager.switchTo("Login.fxml", "Login");
    }
}
