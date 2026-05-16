package com.example.capstone.controller;

import com.example.capstone.database.UserDAO;
import com.example.capstone.model.User;
import com.example.capstone.util.SessionManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

/**
 * ManageUsersController — Admin-only screen for managing system users.
 * Allows viewing, adding, editing, and deactivating user accounts.
 */
public class ManageUsersController implements Initializable {

    // ── Table ────────────────────────────────────────────────
    @FXML private TableView<User>           userTable;
    @FXML private TableColumn<User, Integer> colId;
    @FXML private TableColumn<User, String>  colUsername;
    @FXML private TableColumn<User, String>  colFullName;
    @FXML private TableColumn<User, String>  colRole;

    // ── Form Fields ──────────────────────────────────────────
    @FXML private TextField     usernameField;
    @FXML private PasswordField passwordField;
    @FXML private TextField     fullNameField;
    @FXML private ComboBox<String> roleCombo;

    // ── Labels ───────────────────────────────────────────────
    @FXML private Label errorLabel;
    @FXML private Label statusLabel;
    @FXML private Label formTitleLabel;

    private final UserDAO userDAO = new UserDAO();
    private ObservableList<User> userList = FXCollections.observableArrayList();
    private User selectedUser = null;
    private boolean isEditing = false;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupTable();
        setupRoleCombo();
        loadUsers();
        clearForm();
    }

    private void setupTable() {
        colId.setCellValueFactory(new PropertyValueFactory<>("userId"));
        colUsername.setCellValueFactory(new PropertyValueFactory<>("username"));
        colFullName.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        colRole.setCellValueFactory(new PropertyValueFactory<>("role"));

        userTable.setItems(userList);

        // When a row is selected, populate the form
        userTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldVal, newVal) -> {
                    if (newVal != null) {
                        selectedUser = newVal;
                        populateForm(newVal);
                    }
                }
        );
    }

    private void setupRoleCombo() {
        roleCombo.setItems(FXCollections.observableArrayList("admin", "staff"));
        roleCombo.setValue("staff");
    }

    private void loadUsers() {
        userList.clear();
        List<User> users = userDAO.getAll();
        userList.addAll(users);
        statusLabel.setText("Total users: " + users.size());
    }

    private void populateForm(User user) {
        usernameField.setText(user.getUsername());
        passwordField.setText("");
        fullNameField.setText(user.getFullName());
        roleCombo.setValue(user.getRole());
        isEditing = true;
        formTitleLabel.setText("Edit User");
        errorLabel.setText("");
    }

    @FXML
    private void handleSave() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();
        String fullName = fullNameField.getText().trim();
        String role     = roleCombo.getValue();

        // Validation
        if (username.isEmpty() || fullName.isEmpty() || role == null) {
            errorLabel.setText("Username and Full Name are required.");
            return;
        }

        if (!isEditing && password.isEmpty()) {
            errorLabel.setText("Password is required for new users.");
            return;
        }

        if (isEditing && selectedUser != null) {
            // Update existing user
            selectedUser.setUsername(username);
            selectedUser.setFullName(fullName);
            selectedUser.setRole(role);
            if (!password.isEmpty()) {
                selectedUser.setPassword(password);
            }

            boolean success = userDAO.update(selectedUser);
            if (success) {
                statusLabel.setText("User updated successfully.");
                loadUsers();
                clearForm();
            } else {
                errorLabel.setText("Failed to update user.");
            }

        } else {
            // Add new user
            User newUser = new User();
            newUser.setUsername(username);
            newUser.setPassword(password);
            newUser.setFullName(fullName);
            newUser.setRole(role);

            boolean success = userDAO.add(newUser);
            if (success) {
                statusLabel.setText("User added successfully.");
                loadUsers();
                clearForm();
            } else {
                errorLabel.setText("Failed to add user. Username may already exist.");
            }
        }
    }

    @FXML
    private void handleDeactivate() {
        if (selectedUser == null) {
            errorLabel.setText("Please select a user to deactivate.");
            return;
        }

        // Prevent deactivating yourself
        User currentUser = SessionManager.getInstance().getCurrentUser();
        if (selectedUser.getUserId() == currentUser.getUserId()) {
            errorLabel.setText("You cannot deactivate your own account.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Deactivate User");
        confirm.setHeaderText("Deactivate " + selectedUser.getFullName() + "?");
        confirm.setContentText("This user will no longer be able to log in.");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            boolean success = userDAO.delete(selectedUser.getUserId());
            if (success) {
                statusLabel.setText("User deactivated successfully.");
                loadUsers();
                clearForm();
            } else {
                errorLabel.setText("Failed to deactivate user.");
            }
        }
    }

    @FXML
    private void handleClear() {
        clearForm();
    }

    @FXML
    private void handleRefresh() {
        loadUsers();
        clearForm();
    }

    private void clearForm() {
        usernameField.clear();
        passwordField.clear();
        fullNameField.clear();
        roleCombo.setValue("staff");
        errorLabel.setText("");
        selectedUser = null;
        isEditing = false;
        formTitleLabel.setText("Add New User");
        userTable.getSelectionModel().clearSelection();
    }
}