package com.example.capstone.controller;

import com.example.capstone.database.UserDAO;
import com.example.capstone.model.User;
import com.example.capstone.util.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * LoginController — handles user authentication and role-based navigation.
 * Uses UserDAO for DB queries and SessionManager to store the logged-in user.
 *
 * Flow:
 *   1. User enters username + password + selects role (Admin/Staff)
 *   2. UserDAO.login() queries the DB
 *   3. If found, role is validated against selected radio button
 *   4. SessionManager stores the logged-in user
 *   5. Redirects to AdminDashboard or StaffDashboard
 */
public class LoginController implements Initializable {

    @FXML private TextField     usernameField;
    @FXML private PasswordField passwordField;
    @FXML private RadioButton   adminRadio;
    @FXML private RadioButton   staffRadio;
    @FXML private ToggleGroup   roleGroup;
    @FXML private Label         errorLabel;

    private final UserDAO userDAO = new UserDAO();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        errorLabel.setText("");
    }

    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        // Basic input validation
        if (username.isEmpty() || password.isEmpty()) {
            showError("Please enter both username and password.");
            return;
        }

        if (roleGroup.getSelectedToggle() == null) {
            showError("Please select a role (Admin or Staff).");
            return;
        }

        // Determine selected role from radio buttons
        String selectedRole = adminRadio.isSelected() ? "admin" : "staff";

        // Authenticate against database using UserDAO
        User user = userDAO.login(username, password);

        if (user == null) {
            // No user found with those credentials
            showError("Invalid username or password.");
            passwordField.clear();
            return;
        }

        // Validate that the selected role matches the user's actual role
        if (!user.getRole().equalsIgnoreCase(selectedRole)) {
            showError("Role mismatch. Please select the correct role.");
            passwordField.clear();
            return;
        }

        // Store logged-in user in SessionManager (Singleton)
        SessionManager.getInstance().setCurrentUser(user);

        // Navigate to the correct dashboard based on role
        openDashboard(user);
    }

    /**
     * Opens Admin or Staff dashboard depending on the user's role.
     */
    private void openDashboard(User user) {
        try {
            String fxmlPath;

            if (user.isAdmin()) {
                fxmlPath = "/com/example/capstone/admin-dashboard.fxml";
            } else {
                fxmlPath = "/com/example/capstone/staff-dashboard.fxml";
            }

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(fxmlPath)
            );
            Parent root = loader.load();

            // Pass user to dashboard controller
            if (user.isAdmin()) {
                AdminDashboardController controller = loader.getController();
                controller.initData(user);
            } else {
                StaffDashboardController controller = loader.getController();
                controller.initData(user);
            }

            Stage stage = new Stage();
            stage.setTitle("CoreStock — " +
                    (user.isAdmin() ? "Admin" : "Staff") + " Dashboard");
            stage.setScene(new Scene(root, 1100, 680));
            stage.setMaximized(true);
            stage.show();

            // Close login window
            Stage loginStage = (Stage) usernameField.getScene().getWindow();
            loginStage.close();

        } catch (Exception e) {
            e.printStackTrace();
            showError("Failed to load dashboard. Please restart the app.");
        }
    }

    @FXML
    private void handleClear() {
        usernameField.clear();
        passwordField.clear();
        errorLabel.setText("");
        adminRadio.setSelected(true);
        usernameField.requestFocus();
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setStyle("-fx-text-fill: #E74C3C;");
    }
}