// Tyler Constable 2506776

package careersystem.GUI;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;

import java.util.Optional;

// shared bits for showing messages so every screen does it the same way
public class Messages {

    // red text for when something goes wrong
    public static void error(Label label, String text) {
        label.setStyle("-fx-text-fill: red;");
        label.setText(text);
    }

    // green text for when something works
    public static void success(Label label, String text) {
        label.setStyle("-fx-text-fill: green;");
        label.setText(text);
    }

    // pop up that asks yes or no before doing something that cant be undone like deleting
    public static boolean confirm(String text) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, text, ButtonType.YES, ButtonType.NO);
        alert.setHeaderText(null);
        Optional<ButtonType> answer = alert.showAndWait();
        return answer.isPresent() && answer.get() == ButtonType.YES;
    }

    // pop up with just an ok button
    public static void popup(Alert.AlertType type, String text) {
        Alert alert = new Alert(type, text, ButtonType.OK);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
