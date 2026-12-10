// Tyler Constable 2506776

package careersystem.GUI;

import careersystem.DataObjects.Career;
import careersystem.DataObjects.CareerSkill;
import careersystem.DataObjects.Role;
import careersystem.DataObjects.Student;
import careersystem.Exceptions.AuthenticationException;
import careersystem.Exceptions.ValidationException;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.SQLException;

public class ShortlistController {

    // these connect the code to the table and the details on the right
    @FXML private TableView<Career> careerTable;
    @FXML private TableColumn<Career, String> titleColumn;
    @FXML private TableColumn<Career, String> categoryColumn;
    @FXML private Label messageLabel;
    @FXML private Label titleLabel;
    @FXML private Label descriptionLabel;
    @FXML private ListView<CareerSkill> skillsList;
    @FXML private Button removeButton;

    private Student student;

    // initialize makes it run automatically when the screen loads
    @FXML
    public void initialize() {
        // each column calls a getter on every career
        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        categoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));

        // uses yunuses checkRole() so only students can use this screen
        try {
            Session.getSavedAccount().checkRole(Role.STUDENT);
        } catch (AuthenticationException e) {
            Messages.error(messageLabel, e.getMessage());
            removeButton.setDisable(true);
            return;
        }
        student = (Student) Session.getCurrentUser();

        // the listener waits for a career to be clicked so it can call show career
        careerTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldCareer, newCareer) -> showCareer(newCareer));
        loadShortlist();
    }

    // gets the saved careers from ashleys shortlist manager
    private void loadShortlist() {
        try {
            careerTable.setItems(FXCollections.observableArrayList(Session.getShortlists().getShortlist(student)));
            if (careerTable.getItems().isEmpty()) {
                Messages.error(messageLabel, "Your shortlist is empty, add careers from browse careers or your recommendations");
            }
        } catch (SQLException | ValidationException e) {
            Messages.error(messageLabel, "Could not load your shortlist: " + e.getMessage());
        }
    }

    // shows the details of whatever career was clicked
    private void showCareer(Career career) {
        // no row selected, so empty the details
        if (career == null) {
            titleLabel.setText("");
            descriptionLabel.setText("");
            skillsList.getItems().clear();
            return;
        }
        titleLabel.setText(career.getTitle());
        descriptionLabel.setText(career.getDescription());
        skillsList.setItems(FXCollections.observableArrayList(career.getRequiredSkills()));
    }

    // removes the selected career from the shortlist
    @FXML
    public void removeFromShortlist() {
        Career career = careerTable.getSelectionModel().getSelectedItem();
        try {
            Session.getShortlists().removeCareer(student, career);
            loadShortlist();
            Messages.success(messageLabel, career.getTitle() + " removed from your shortlist");
        } catch (ValidationException e) {
            Messages.error(messageLabel, e.getMessage());
        } catch (SQLException e) {
            Messages.error(messageLabel, "Could not save to the database: " + e.getMessage());
        }
    }

    // when the back button is pressed changes scene back to the corresponding menu for the account
    @FXML
    public void backToDashboard() {
        SceneManager.openDashboard(Session.getCurrentUser());
    }
}