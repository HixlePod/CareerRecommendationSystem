// Tyler Constable 2506776

package careersystem.GUI;

import careersystem.API.CareerAPI;
import careersystem.DataObjects.Career;
import careersystem.DataObjects.CareerSkill;
import careersystem.DataObjects.Role;
import careersystem.DataObjects.Skill;
import careersystem.Exceptions.AuthenticationException;
import careersystem.Exceptions.ValidationException;
import careersystem.Managers.SkillManager;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Spinner;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;

import java.sql.SQLException;

// lets advisers create, update and delete careers and set the skills each one needs
public class ManageCareersController {

    // the table of careers on the left
    @FXML private TableView<Career> careerTable;
    @FXML private TableColumn<Career, String> titleColumn;
    @FXML private TableColumn<Career, String> categoryColumn;
    @FXML private Label messageLabel;
    // the form on the right
    @FXML private VBox formBox;
    @FXML private TextField titleField;
    @FXML private TextField categoryField;
    @FXML private TextArea descriptionArea;
    // the skills needed for the selected career
    @FXML private ListView<CareerSkill> requirementList;
    @FXML private ComboBox<String> skillBox;
    @FXML private Spinner<Integer> levelSpinner;

    // initialize makes it run automatically when the screen loads
    @FXML
    public void initialize() {
        // each column calls a getter on every career
        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        categoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));

        // uses yunuses checkRole() so only advisers can change careers
        try {
            Session.getSavedAccount().checkRole(Role.CAREER_ADVISER);
        } catch (AuthenticationException e) {
            Messages.error(messageLabel, e.getMessage());
            careerTable.setDisable(true);
            formBox.setDisable(true);
            return;
        }

        // the listener waits for a career to be clicked so it can fill the form
        careerTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldCareer, newCareer) -> showCareer(newCareer));

        loadCareers();
        loadSkillNames();
    }

    // gets every career from the database and puts them in the table
    private void loadCareers() {
        try {
            careerTable.setItems(FXCollections.observableArrayList(CareerAPI.getAllCareers()));
        } catch (SQLException | ValidationException e) {
            Messages.error(messageLabel, "Could not load careers: " + e.getMessage());
        }
    }

    // fills the skill drop down, advisers can also type a new skill in
    private void loadSkillNames() {
        try {
            skillBox.setItems(FXCollections.observableArrayList(SkillManager.getSkillNames()));
        } catch (SQLException e) {
            Messages.error(messageLabel, "Could not load skills: " + e.getMessage());
        }
    }

    // fills the form with the career that was clicked
    private void showCareer(Career career) {
        if (career == null) {
            requirementList.getItems().clear();
            return;
        }
        titleField.setText(career.getTitle());
        categoryField.setText(career.getCategory());
        descriptionArea.setText(career.getDescription());
        requirementList.setItems(FXCollections.observableArrayList(career.getRequiredSkills()));
    }

    // reloads the table and selects the career again so the adviser doesnt lose their place
    private void reloadAndSelect(String title) {
        loadCareers();
        for (Career career : careerTable.getItems()) {
            if (career.getTitle().equalsIgnoreCase(title)) {
                careerTable.getSelectionModel().select(career);
                return;
            }
        }
    }

    // gives back the selected career, or shows a message if nothing is selected
    private Career getSelected() {
        Career career = careerTable.getSelectionModel().getSelectedItem();
        if (career == null) {
            Messages.error(messageLabel, "Select a career in the table first");
        }
        return career;
    }

    // create part of crud
    @FXML
    public void addCareer() {
        try {
            String title = titleField.getText().trim();
            CareerAPI.addCareer(title, descriptionArea.getText(), categoryField.getText().trim());
            reloadAndSelect(title);
            Messages.success(messageLabel, title + " added, now add the skills it needs below");
        } catch (ValidationException e) {
            // for example a blank title or a career that already exists
            Messages.error(messageLabel, e.getMessage());
        } catch (SQLException e) {
            Messages.error(messageLabel, "Could not save to the database: " + e.getMessage());
        }
    }

    // update part of crud
    @FXML
    public void updateCareer() {
        Career career = getSelected();
        if (career == null) {
            return;
        }
        try {
            String title = titleField.getText().trim();
            CareerAPI.updateCareer(career.getCareerId(), title, descriptionArea.getText(), categoryField.getText().trim());
            reloadAndSelect(title);
            Messages.success(messageLabel, "Career updated");
        } catch (ValidationException e) {
            Messages.error(messageLabel, e.getMessage());
        } catch (SQLException e) {
            Messages.error(messageLabel, "Could not save to the database: " + e.getMessage());
        }
    }

    // delete part of crud, asks first because it cant be undone
    @FXML
    public void deleteCareer() {
        Career career = getSelected();
        if (career == null || !Messages.confirm("Delete " + career.getTitle() + "? This cannot be undone.")) {
            return;
        }
        try {
            CareerAPI.deleteCareer(career.getCareerId());
            clearForm();
            loadCareers();
            Messages.success(messageLabel, career.getTitle() + " deleted");
        } catch (SQLException e) {
            Messages.error(messageLabel, "Could not delete from the database: " + e.getMessage());
        }
    }

    // empties the form so a new career can be typed in
    @FXML
    public void clearForm() {
        careerTable.getSelectionModel().clearSelection();
        titleField.clear();
        categoryField.clear();
        descriptionArea.clear();
        requirementList.getItems().clear();
        messageLabel.setText("");
    }

    // adds a skill to the selected career or changes the level if its already there
    @FXML
    public void setRequirement() {
        Career career = getSelected();
        if (career == null) {
            return;
        }
        try {
            // yunuses skill manager finds the skill or makes it if its new
            Skill skill = SkillManager.findOrCreate(skillBox.getEditor().getText());
            CareerAPI.setRequirement(career.getCareerId(), skill.getSkillId(), levelSpinner.getValue());
            reloadAndSelect(career.getTitle());
            loadSkillNames();
            // empties the skill box so the next one can be typed
            skillBox.setValue(null);
            skillBox.getEditor().clear();
            Messages.success(messageLabel, skill.getName() + " set to level " + levelSpinner.getValue());
        } catch (ValidationException e) {
            Messages.error(messageLabel, e.getMessage());
        } catch (SQLException e) {
            Messages.error(messageLabel, "Could not save to the database: " + e.getMessage());
        }
    }

    // removes the selected skill from the selected career
    @FXML
    public void removeRequirement() {
        Career career = getSelected();
        CareerSkill requirement = requirementList.getSelectionModel().getSelectedItem();
        if (career == null) {
            return;
        }
        if (requirement == null) {
            Messages.error(messageLabel, "Select a skill in the list first");
            return;
        }
        try {
            CareerAPI.removeRequirement(career.getCareerId(), requirement.getSkill().getSkillId());
            reloadAndSelect(career.getTitle());
            Messages.success(messageLabel, requirement.getSkill().getName() + " removed");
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