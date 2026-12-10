// Tyler Constable 2506776

package careersystem.GUI;

import careersystem.API.CareerAPI;
import careersystem.DataObjects.Career;
import careersystem.Exceptions.ValidationException;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.SQLException;

public class CareerBrowserController {

    // these connect the code to the table, its two columns and the message label in the fxml file
    @FXML private TableView<Career> careerTable;
    @FXML private TableColumn<Career, String> titleColumn;
    @FXML private TableColumn<Career, String> categoryColumn;
    @FXML private Label messageLabel;
    // these ones connect the code to the details bit on the right of the screen
    @FXML private Label titleLabel;
    @FXML private Label descriptionLabel;
    @FXML private ListView<String> skillsList;

    // initialize makes it run automatically when the screen loads
    @FXML
    public void initialize() {
        // each column calls a getter on every career
        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        categoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));

        try {
            // gets every career from the database and put them in the table
            careerTable.setItems(FXCollections.observableArrayList(CareerAPI.getAllCareers()));
        } catch (SQLException | ValidationException e) {
            // if theres an error show it on screen instead of crashing
            messageLabel.setText("Could not load careers: " + e.getMessage());
        }

        // the listener waits for a career to be clicked so it can call show career
        careerTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldCareer, newCareer) -> showCareer(newCareer));
    }

    // shows the details of whatever career was clicked
    private void showCareer(Career career) {
        // no row selected, so nothing to show
        if (career == null) {
            return;
        }
        titleLabel.setText(career.getTitle());
        descriptionLabel.setText(career.getDescription());
    }

    // when the back button is pressed changes scene back to the corresponding menu for the account
    @FXML
    public void backToDashboard() {
        SceneManager.openDashboard(Session.getCurrentUser());
    }
}