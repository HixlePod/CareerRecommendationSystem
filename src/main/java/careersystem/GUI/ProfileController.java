// Tyler Constable 2506776

package careersystem.GUI;

import careersystem.DataObjects.Qualification;
import careersystem.DataObjects.Role;
import careersystem.DataObjects.Student;
import careersystem.DataObjects.StudentSkill;
import careersystem.Exceptions.AuthenticationException;
import careersystem.Exceptions.ValidationException;
import careersystem.Managers.SkillManager;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

import java.sql.SQLException;

public class ProfileController {

    // connects the code to the message label at the top and the main section
    @FXML private Label messageLabel;
    @FXML private GridPane profileGrid;
    // skills section
    @FXML private ListView<StudentSkill> skillList;
    @FXML private ComboBox<String> skillBox;
    @FXML private Spinner<Integer> ratingSpinner;
    // interests section
    @FXML private ListView<String> interestList;
    @FXML private TextField interestField;
    // qualifications section
    @FXML private ListView<Qualification> qualificationList;
    @FXML private TextField qualTitleField;
    @FXML private TextField qualInstitutionField;
    @FXML private TextField qualLevelField;
    // preferences section
    @FXML private TextArea preferencesArea;

    // the student whos logged in, so we dont have to keep asking session
    private Student student;

    // initialize makes it run automatically when the screen loads
    @FXML
    public void initialize() {
        // uses yunuses checkRole() so only students can use this screen
        try {
            Session.getSavedAccount().checkRole(Role.STUDENT);
        } catch (AuthenticationException e) {
            Messages.error(messageLabel, e.getMessage());
            profileGrid.setDisable(true);
            return;
        }
        student = (Student) Session.getCurrentUser();
        preferencesArea.setText(student.getPreferences());

        // clicking a skill puts it in the boxes so the rating can be changed
        skillList.getSelectionModel().selectedItemProperty().addListener((observable, oldSkill, newSkill) -> {
            if (newSkill != null) {
                skillBox.getEditor().setText(newSkill.getSkill().getName());
                ratingSpinner.getValueFactory().setValue(newSkill.getRating());
            }
        });

        refreshLists();
        loadSkillNames();
    }

    // puts the students current profile in all of the lists
    private void refreshLists() {
        skillList.setItems(FXCollections.observableArrayList(student.getSkills()));
        interestList.setItems(FXCollections.observableArrayList(student.getInterests()));
        qualificationList.setItems(FXCollections.observableArrayList(student.getQualifications()));
    }

    // fills the skill drop down with skills that already exist, you can still type a new one
    private void loadSkillNames() {
        try {
            skillBox.setItems(FXCollections.observableArrayList(SkillManager.getSkillNames()));
        } catch (SQLException e) {
            Messages.error(messageLabel, "Could not load skills: " + e.getMessage());
        }
    }

    // runs when save skill is pressed, adds a new skill or changes the rating of one they have
    @FXML
    public void saveSkill() {
        try {
            Session.getProfiles().saveSkill(student, skillBox.getEditor().getText(), ratingSpinner.getValue());
            Messages.success(messageLabel, "Skill saved");
            refreshLists();
            loadSkillNames();
            // empties the skill box so the next one can be typed
            skillBox.setValue(null);
            skillBox.getEditor().clear();
        } catch (ValidationException e) {
            Messages.error(messageLabel, e.getMessage());
        } catch (SQLException e) {
            Messages.error(messageLabel, "Could not save to the database: " + e.getMessage());
        }
    }

    // runs when add interest is pressed
    @FXML
    public void addInterest() {
        try {
            Session.getProfiles().addInterest(student, interestField.getText());
            Messages.success(messageLabel, "Interest added");
            interestField.clear();
            refreshLists();
        } catch (ValidationException e) {
            Messages.error(messageLabel, e.getMessage());
        } catch (SQLException e) {
            Messages.error(messageLabel, "Could not save to the database: " + e.getMessage());
        }
    }

    // runs when remove interest is pressed, removes whichever one is selected
    @FXML
    public void removeInterest() {
        try {
            Session.getProfiles().removeInterest(student, interestList.getSelectionModel().getSelectedItem());
            Messages.success(messageLabel, "Interest removed");
            refreshLists();
        } catch (ValidationException e) {
            Messages.error(messageLabel, e.getMessage());
        } catch (SQLException e) {
            Messages.error(messageLabel, "Could not save to the database: " + e.getMessage());
        }
    }

    // runs when add qualification is pressed
    @FXML
    public void addQualification() {
        try {
            Session.getProfiles().addQualification(student, qualTitleField.getText(),
                    qualInstitutionField.getText(), qualLevelField.getText());
            Messages.success(messageLabel, "Qualification added");
            qualTitleField.clear();
            qualInstitutionField.clear();
            qualLevelField.clear();
            refreshLists();
        } catch (ValidationException e) {
            Messages.error(messageLabel, e.getMessage());
        } catch (SQLException e) {
            Messages.error(messageLabel, "Could not save to the database: " + e.getMessage());
        }
    }

    // runs when remove qualification is pressed, removes whichever one is selected
    @FXML
    public void removeQualification() {
        try {
            Session.getProfiles().removeQualification(student, qualificationList.getSelectionModel().getSelectedItem());
            Messages.success(messageLabel, "Qualification removed");
            refreshLists();
        } catch (ValidationException e) {
            Messages.error(messageLabel, e.getMessage());
        } catch (SQLException e) {
            Messages.error(messageLabel, "Could not save to the database: " + e.getMessage());
        }
    }

    // runs when save preferences is pressed
    @FXML
    public void savePreferences() {
        try {
            Session.getProfiles().savePreferences(student, preferencesArea.getText());
            Messages.success(messageLabel, "Preferences saved");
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