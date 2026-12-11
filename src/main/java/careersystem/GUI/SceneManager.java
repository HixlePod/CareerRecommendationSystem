// Tyler Constable 2506776

package careersystem.GUI;

import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import java.io.IOException;
import careersystem.DataObjects.User;

public class SceneManager {

    // the window the whole app uses
    private static Stage stage;

    public static void setStage(Stage primaryStage) {
        stage = primaryStage;
        }

    // loads an fxml file and shows it in the window to switch screens
    public static void switchTo(String fxmlFile, String title) {
        try {
            // finds the fxml file in the resources folder
            FXMLLoader loader = new FXMLLoader(SceneManager.class.getResource(fxmlFile));
            // turns the fxml file into actual UI like buttons
            Parent root = loader.load();
            // replaces the old screen with the new one
            stage.setScene(new Scene(root, 900, 600));
            stage.setTitle("Career App - " + title);
        } catch (IOException e) {
            // if a file fails say which one did
            throw new IllegalStateException("Could not open " + fxmlFile, e);
        }
    }

        // opens the right menu for whatever account type that logged in
        // whatever account type: either student or adviser returns its own get dashboard name we get here
        public static void openDashboard(User user) {
            switchTo(user.getDashboardName() + ".fxml", "Dashboard");
        }
}