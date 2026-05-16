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
 * StaffDashboardController — Limited access dashboard for Staff role.
 */
public class StaffDashboardController implements Initializable {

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
        statusLabel.setText("Ready.");
    }

    public void initData(User user) {
        welcomeLabel.setText(user.getFullName().toUpperCase());
        roleLabel.setText("Staff");
    }

    // ── Sidebar Navigation ───────────────────────────────────

    @FXML private void showInventory() {
        statusLabel.setText("Showing inventory.");
    }

    @FXML private void focusSearch() {
        searchField.requestFocus();
    }

    @FXML private void showLowStock() {
        statusLabel.setText("Showing low stock alerts.");
    }

    @FXML private void openRecordSale() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/com/example/capstone/record-sale-view.fxml"
                    )
            );
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle("Record Sale");
            stage.setScene(new Scene(root, 1000, 680));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("Error opening Record Sale.");
        }
    }

    // ── Search ───────────────────────────────────────────────

    @FXML private void handleSearch() {
        String query = searchField.getText().trim();
        statusLabel.setText("Searching: " + query);
    }

    // ── Logout ───────────────────────────────────────────────

    @FXML private void handleLogout() {
        SessionManager.getInstance().logout();
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/com/example/capstone/login-view.fxml"
                    )
            );
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle("CoreStock");
            stage.setScene(new Scene(root, 900, 600));
            stage.show();
            Stage current = (Stage) welcomeLabel.getScene().getWindow();
            current.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}