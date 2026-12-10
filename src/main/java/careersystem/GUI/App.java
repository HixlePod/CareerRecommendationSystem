// Tyler Constable 2506776

package careersystem.GUI;

import careersystem.DataObjects.Role;
import careersystem.Exceptions.ValidationException;
import javafx.application.Application;
import javafx.stage.Stage;

import java.sql.SQLException;

public class App extends Application {

    // creating the starting window where everything else will derive from
    @Override
    public void start(Stage stage) {

        // adds test accounts to the database the first time the app is run
        try {
            Session.getSavedAccount().register("Test Student", "student@test.com", "password1", Role.STUDENT);
            Session.getSavedAccount().register("Test Adviser", "adviser@test.com", "password1", Role.CAREER_ADVISER);
        } catch (ValidationException e) {
            // if yunuses register() fails, this catches the result and says it couldnt register the accounts
            // after the first run this just means the test accounts are already saved
            System.out.println("Could not add test accounts: " + e.getMessage());
        } catch (SQLException | IllegalStateException e) {
            // if the database isnt running or db.properties is missing say so instead of crashing
            System.out.println("Could not connect to the database: " + e.getMessage());
        }

        // asking scene manager to show the log in screen
        SceneManager.setStage(stage);
        SceneManager.switchTo("Login.fxml", "Login");
        stage.show();
    }

    // launching it
    public static void main(String[] args) {
        launch(args);
    }

}