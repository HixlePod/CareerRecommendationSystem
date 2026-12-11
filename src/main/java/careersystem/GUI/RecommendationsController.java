// Tyler Constable 2506776

package careersystem.GUI;

import careersystem.API.UserAPI;
import careersystem.DataObjects.CareerSkill;
import careersystem.DataObjects.LearningResource;
import careersystem.DataObjects.Recommendation;
import careersystem.DataObjects.Student;
import careersystem.Exceptions.AuthenticationException;
import careersystem.Exceptions.ValidationException;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.sql.SQLException;
import java.util.List;

// one screen for both account types
// students generate their own recommendations, advisers pick a student and see theirs
public class RecommendationsController {

    // top bar
    @FXML private Label messageLabel;
    @FXML private Button generateButton;
    @FXML private Label studentLabel;
    @FXML private ComboBox<Student> studentBox;
    // the table in the middle
    @FXML private TableView<Recommendation> recommendationTable;
    @FXML private TableColumn<Recommendation, String> careerColumn;
    @FXML private TableColumn<Recommendation, String> categoryColumn;
    @FXML private TableColumn<Recommendation, Integer> scoreColumn;
    // the details bit on the right
    @FXML private Label titleLabel;
    @FXML private Label scoreLabel;
    @FXML private ListView<CareerSkill> matchedList;
    @FXML private ListView<CareerSkill> gapList;
    @FXML private ListView<LearningResource> resourceList;
    @FXML private Button shortlistButton;

    // initialize makes it run automatically when the screen loads
    @FXML
    public void initialize() {
        // the career is inside the recommendation so a normal property value factory cant reach it
        // so these get the value out of each recommendation by hand
        careerColumn.setCellValueFactory(row -> new SimpleStringProperty(row.getValue().getCareer().getTitle()));
        categoryColumn.setCellValueFactory(row -> new SimpleStringProperty(row.getValue().getCareer().getCategory()));
        scoreColumn.setCellValueFactory(row -> new SimpleIntegerProperty(row.getValue().getScore()).asObject());

        // the listener waits for a recommendation to be clicked so it can show the details
        recommendationTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldRec, newRec) -> showRecommendation(newRec));

        // students get the generate button, advisers get the student picker instead
        boolean isStudent = Session.getCurrentUser() instanceof Student;
        show(generateButton, isStudent);
        show(shortlistButton, isStudent);
        show(studentLabel, !isStudent);
        show(studentBox, !isStudent);

        if (!isStudent) {
            loadStudents();
            // when the adviser picks a student their recommendations are loaded
            studentBox.getSelectionModel().selectedItemProperty().addListener(
                    (observable, oldStudent, newStudent) -> viewStudent(newStudent));
        }
    }

    // hides a button or label and stops it taking up space
    private void show(Node node, boolean visible) {
        node.setVisible(visible);
        node.setManaged(visible);
    }

    // fills the student drop down for advisers
    private void loadStudents() {
        try {
            studentBox.setItems(FXCollections.observableArrayList(UserAPI.getAllStudents()));
        } catch (SQLException e) {
            Messages.error(messageLabel, "Could not load students: " + e.getMessage());
        }
    }

    // runs when the student presses generate, uses ashleys recommendation manager
    @FXML
    public void generateRecommendations() {
        try {
            List<Recommendation> results = Session.getRecommendations().generate((Student) Session.getCurrentUser());
            showResults(results, "No careers matched your profile yet, try adding more skills or interests");
        } catch (ValidationException e) {
            // for example if the student hasnt added any skills
            Messages.error(messageLabel, e.getMessage());
        } catch (SQLException e) {
            Messages.error(messageLabel, "Could not load from the database: " + e.getMessage());
        }
    }

    // runs when the adviser picks a student
    private void viewStudent(Student student) {
        if (student == null) {
            return;
        }
        try {
            List<Recommendation> results = Session.getRecommendations()
                    .viewStudentRecommendations(Session.getCurrentUser(), student);
            showResults(results, student.getName() + " has no recommendations yet, they need to add skills first");
        } catch (AuthenticationException | ValidationException e) {
            Messages.error(messageLabel, e.getMessage());
        } catch (SQLException e) {
            Messages.error(messageLabel, "Could not load from the database: " + e.getMessage());
        }
    }

    // puts the results in the table, highest score first, and clears the old details
    private void showResults(List<Recommendation> results, String emptyMessage) {
        recommendationTable.setItems(FXCollections.observableArrayList(results));
        showRecommendation(null);
        if (results.isEmpty()) {
            Messages.error(messageLabel, emptyMessage);
        } else {
            Messages.success(messageLabel, results.size() + " careers recommended, click one to see the details");
            recommendationTable.getSelectionModel().selectFirst();
        }
    }

    // shows the matched skills, skill gaps and resources of whatever recommendation was clicked
    private void showRecommendation(Recommendation rec) {
        // no row selected, so empty everything
        if (rec == null) {
            titleLabel.setText("");
            scoreLabel.setText("");
            matchedList.getItems().clear();
            gapList.getItems().clear();
            resourceList.getItems().clear();
            return;
        }
        titleLabel.setText(rec.getCareer().getTitle());
        scoreLabel.setText("Suitability score: " + rec.getScore() + "/100");
        matchedList.setItems(FXCollections.observableArrayList(rec.getMatchedSkills()));
        gapList.setItems(FXCollections.observableArrayList(rec.getSkillGaps()));
        resourceList.setItems(FXCollections.observableArrayList(rec.getResources()));
    }

    // adds the selected career to the students shortlist using ashleys shortlist manager
    @FXML
    public void addToShortlist() {
        Recommendation rec = recommendationTable.getSelectionModel().getSelectedItem();
        if (rec == null) {
            Messages.error(messageLabel, "Select a career first");
            return;
        }
        try {
            Session.getShortlists().addCareer((Student) Session.getCurrentUser(), rec.getCareer());
            Messages.success(messageLabel, rec.getCareer().getTitle() + " added to your shortlist");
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