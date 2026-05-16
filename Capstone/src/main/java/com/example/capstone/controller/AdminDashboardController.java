package com.example.capstone.controller;

import com.example.capstone.model.User;
import com.example.capstone.util.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * AdminDashboardController — Full access dashboard for Admin role.
 */
public class AdminDashboardController implements Initializable {

    @FXML private Label        welcomeLabel;
    @FXML private Label        roleLabel;
    @FXML private Label        totalProductsLabel;
    @FXML private Label        lowStockLabel;
    @FXML private Label        statusLabel;
    @FXML private TextField    searchField;
    @FXML private TableView<?> productTable;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // TODO: Load products from DB using ProductDAO (Sumabal's task)
        statusLabel.setText("Selected Stock: --");
    }

    public void initData(User user) {
        welcomeLabel.setText(user.getFullName().toUpperCase());
        roleLabel.setText("Admin");
    }

    // ── Sidebar Navigation ───────────────────────────────────

    @FXML private void showProducts() {
        statusLabel.setText("Showing all products.");
    }

    @FXML private void openAddProduct() {
        openWindow("/com/example/capstone/AddProductView.fxml",
                "Add Product", 600, 500);
    }

    @FXML private void showCategories() {
        statusLabel.setText("Showing categories.");
    }

    @FXML private void showSuppliers() {
        statusLabel.setText("Showing suppliers.");
    }

    @FXML private void showReports() {
        statusLabel.setText("Generating report...");
    }

    @FXML private void showUsers() {
        openWindow("/com/example/capstone/manage-users-view.fxml",
                "Manage Users", 900, 620);
    }

    // ── Table Actions ────────────────────────────────────────

    @FXML private void handleEdit() {
        statusLabel.setText("Edit selected product.");
    }

    @FXML private void handleDelete() {
        statusLabel.setText("Delete selected product.");
    }

    // ── Search ───────────────────────────────────────────────

    @FXML private void handleSearch() {
        String query = searchField.getText().trim();
        statusLabel.setText("Searching: " + query);
    }

    // ── Logout ───────────────────────────────────────────────

    @FXML private void handleLogout() {
        SessionManager.getInstance().logout();
        openWindow("/com/example/capstone/login-view.fxml",
                "CoreStock", 900, 600);
        Stage current = (Stage) welcomeLabel.getScene().getWindow();
        current.close();
    }

    // ── Helper ───────────────────────────────────────────────

    private void openWindow(String fxmlPath, String title,
                            int width, int height) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(fxmlPath)
            );
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle(title);
            stage.setScene(new Scene(root, width, height));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("Error opening: " + title);
        }
    }
}