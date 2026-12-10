// Tyler Constable 2506776

package careersystem.GUI;

import careersystem.API.ResourceAPI;
import careersystem.DataObjects.LearningResource;
import careersystem.DataObjects.Role;
import careersystem.DataObjects.Skill;
import careersystem.Exceptions.AuthenticationException;
import careersystem.Exceptions.ValidationException;
import careersystem.Managers.SkillManager;
import careersystem.Validator;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;

import java.sql.SQLException;

// lets advisers create, update and delete learning resources
// each resource is linked to a skill so it can be suggested when a student is missing that skill
public class ManageResourcesController {

    // the table of resources on the left
    @FXML private TableView<LearningResource> resourceTable;
    @FXML private TableColumn<LearningResource, String> titleColumn;
    @FXML private TableColumn<LearningResource, String> skillColumn;
    @FXML private TableColumn<LearningResource, String> linkColumn;
    @FXML private Label messageLabel;
    // the form on the right
    @FXML private VBox formBox;
    @FXML private TextField titleField;
    @FXML private TextField linkField;
    @FXML private ComboBox<String> skillBox;

    // initialize makes it run automatically when the screen loads
    @FXML
    public void initialize() {
        // title and link have getters, the skill name is inside the skill so its got by hand
        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        linkColumn.setCellValueFactory(new PropertyValueFactory<>("link"));
        skillColumn.setCellValueFactory(row -> new SimpleStringProperty(row.getValue().getSkill().getName()));

        // uses yunuses checkRole() so only advisers can change resources
        try {
            Session.getSavedAccount().checkRole(Role.CAREER_ADVISER);
        } catch (AuthenticationException e) {
            Messages.error(messageLabel, e.getMessage());
            resourceTable.setDisable(true);
            formBox.setDisable(true);
            return;
        }

        // the listener waits for a resource to be clicked so it can fill the form
        resourceTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldResource, newResource) -> showResource(newResource));

        loadResources();
        loadSkillNames();
    }

    // gets every resource from the database and puts them in the table
    private void loadResources() {
        try {
            resourceTable.setItems(FXCollections.observableArrayList(ResourceAPI.getResources()));
        } catch (SQLException e) {
            Messages.error(messageLabel, "Could not load resources: " + e.getMessage());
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

    // fills the form with the resource that was clicked
    private void showResource(LearningResource resource) {
        if (resource == null) {
            return;
        }
        titleField.setText(resource.getTitle());
        linkField.setText(resource.getLink());
        skillBox.getEditor().setText(resource.getSkill().getName());
    }

    // create part of crud
    @FXML
    public void addResource() {
        try {
            Validator.checkLink(linkField.getText().trim());
            Skill skill = SkillManager.findOrCreate(skillBox.getEditor().getText());
            ResourceAPI.addResource(titleField.getText().trim(), linkField.getText().trim(), skill.getSkillId());
            clearForm();
            loadResources();
            loadSkillNames();
            Messages.success(messageLabel, "Resource added");
        } catch (ValidationException e) {
            Messages.error(messageLabel, e.getMessage());
        } catch (SQLException e) {
            Messages.error(messageLabel, "Could not save to the database: " + e.getMessage());
        }
    }

    // update part of crud
    @FXML
    public void updateResource() {
        LearningResource resource = resourceTable.getSelectionModel().getSelectedItem();
        if (resource == null) {
            Messages.error(messageLabel, "Select a resource in the table first");
            return;
        }
        try {
            Validator.checkLink(linkField.getText().trim());
            Skill skill = SkillManager.findOrCreate(skillBox.getEditor().getText());
            ResourceAPI.updateResource(resource.getResourceId(), titleField.getText().trim(),
                    linkField.getText().trim(), skill.getSkillId());
            clearForm();
            loadResources();
            loadSkillNames();
            Messages.success(messageLabel, "Resource updated");
        } catch (ValidationException e) {
            Messages.error(messageLabel, e.getMessage());
        } catch (SQLException e) {
            Messages.error(messageLabel, "Could not save to the database: " + e.getMessage());
        }
    }

    // delete part of crud, asks first because it cant be undone
    @FXML
    public void deleteResource() {
        LearningResource resource = resourceTable.getSelectionModel().getSelectedItem();
        if (resource == null) {
            Messages.error(messageLabel, "Select a resource in the table first");
            return;
        }
        if (!Messages.confirm("Delete " + resource.getTitle() + "? This cannot be undone.")) {
            return;
        }
        try {
            ResourceAPI.deleteResource(resource.getResourceId());
            clearForm();
            loadResources();
            Messages.success(messageLabel, resource.getTitle() + " deleted");
        } catch (SQLException e) {
            Messages.error(messageLabel, "Could not delete from the database: " + e.getMessage());
        }
    }

    // empties the form so a new resource can be typed in
    @FXML
    public void clearForm() {
        resourceTable.getSelectionModel().clearSelection();
        titleField.clear();
        linkField.clear();
        skillBox.setValue(null);
        skillBox.getEditor().clear();
    }

    // when the back button is pressed changes scene back to the corresponding menu for the account
    @FXML
    public void backToDashboard() {
        SceneManager.openDashboard(Session.getCurrentUser());
    }
}