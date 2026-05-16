package com.example.capstone.controller;

import com.example.capstone.database.ProductDAO;
import com.example.capstone.database.SaleDAO;
import com.example.capstone.model.Product;
import com.example.capstone.model.Sale;
import com.example.capstone.util.SessionManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

/**
 * RecordSaleController — handles the Record Sale screen.
 * Staff and Admin can select products, enter quantities, and confirm sale.
 * The DB trigger automatically deducts stock when sale_items are inserted.
 */
public class RecordSaleController implements Initializable {

    // ── Product Selection ────────────────────────────────────
    @FXML private TableView<Product>           productTable;
    @FXML private TableColumn<Product, Integer> colProductId;
    @FXML private TableColumn<Product, String>  colProductName;
    @FXML private TableColumn<Product, String>  colCategory;
    @FXML private TableColumn<Product, Integer> colStock;
    @FXML private TableColumn<Product, Double>  colPrice;

    // ── Sale Items (cart) ────────────────────────────────────
    @FXML private TableView<Sale.SaleItem>           cartTable;
    @FXML private TableColumn<Sale.SaleItem, String>  colCartName;
    @FXML private TableColumn<Sale.SaleItem, Integer> colCartQty;
    @FXML private TableColumn<Sale.SaleItem, Double>  colCartPrice;
    @FXML private TableColumn<Sale.SaleItem, Double>  colCartSubtotal;

    // ── Form Fields ──────────────────────────────────────────
    @FXML private TextField quantityField;
    @FXML private TextArea  notesArea;

    // ── Labels ───────────────────────────────────────────────
    @FXML private Label totalLabel;
    @FXML private Label errorLabel;
    @FXML private Label statusLabel;
    @FXML private Label selectedProductLabel;

    private final ProductDAO productDAO = new ProductDAO();
    private final SaleDAO    saleDAO    = new SaleDAO();

    private ObservableList<Product>      productList = FXCollections.observableArrayList();
    private ObservableList<Sale.SaleItem> cartList   = FXCollections.observableArrayList();

    private Product selectedProduct = null;
    private double  runningTotal    = 0.0;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupProductTable();
        setupCartTable();
        loadProducts();
        updateTotal();
    }

    private void setupProductTable() {
        colProductId.setCellValueFactory(new PropertyValueFactory<>("productId"));
        colProductName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colCategory.setCellValueFactory(new PropertyValueFactory<>("categoryName"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));

        productTable.setItems(productList);

        productTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldVal, newVal) -> {
                    if (newVal != null) {
                        selectedProduct = newVal;
                        selectedProductLabel.setText(
                                "Selected: " + newVal.getName() +
                                        " (Stock: " + newVal.getQuantity() + ")"
                        );
                        errorLabel.setText("");
                    }
                }
        );
    }

    private void setupCartTable() {
        colCartName.setCellValueFactory(new PropertyValueFactory<>("productName"));
        colCartQty.setCellValueFactory(new PropertyValueFactory<>("quantitySold"));
        colCartPrice.setCellValueFactory(new PropertyValueFactory<>("unitPrice"));
        colCartSubtotal.setCellValueFactory(new PropertyValueFactory<>("subtotal"));

        cartTable.setItems(cartList);
    }

    private void loadProducts() {
        productList.clear();
        List<Product> products = productDAO.getAll();
        productList.addAll(products);
        statusLabel.setText("Products loaded: " + products.size());
    }

    @FXML
    private void handleAddToCart() {
        if (selectedProduct == null) {
            errorLabel.setText("Please select a product first.");
            return;
        }

        String qtyText = quantityField.getText().trim();
        if (qtyText.isEmpty()) {
            errorLabel.setText("Please enter a quantity.");
            return;
        }

        int qty;
        try {
            qty = Integer.parseInt(qtyText);
            if (qty <= 0) {
                errorLabel.setText("Quantity must be greater than 0.");
                return;
            }
        } catch (NumberFormatException e) {
            errorLabel.setText("Please enter a valid number.");
            return;
        }

        // Check stock availability
        if (qty > selectedProduct.getQuantity()) {
            errorLabel.setText("Not enough stock! Available: "
                    + selectedProduct.getQuantity());
            return;
        }

        // Add to cart
        Sale.SaleItem item = new Sale.SaleItem(
                selectedProduct.getProductId(),
                selectedProduct.getName(),
                qty,
                selectedProduct.getPrice()
        );

        cartList.add(item);
        runningTotal += item.getSubtotal();
        updateTotal();

        // Clear selection
        quantityField.clear();
        errorLabel.setText("");
        statusLabel.setText("Added: " + selectedProduct.getName() + " x" + qty);
    }

    @FXML
    private void handleRemoveFromCart() {
        Sale.SaleItem selected = cartTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            errorLabel.setText("Please select an item to remove.");
            return;
        }
        runningTotal -= selected.getSubtotal();
        cartList.remove(selected);
        updateTotal();
        statusLabel.setText("Removed: " + selected.getProductName());
    }

    @FXML
    private void handleConfirmSale() {
        if (cartList.isEmpty()) {
            errorLabel.setText("Cart is empty. Add products first.");
            return;
        }

        // Build sale object
        Sale sale = new Sale();
        sale.setUserId(SessionManager.getInstance().getCurrentUser().getUserId());
        sale.setNotes(notesArea.getText().trim());

        for (Sale.SaleItem item : cartList) {
            sale.addItem(item);
        }
        sale.computeTotal();

        // Record in DB
        boolean success = saleDAO.recordSale(sale);

        if (success) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Sale Recorded");
            alert.setHeaderText("Sale completed successfully!");
            alert.setContentText("Total: ₱" + String.format("%.2f", sale.getTotalAmount()));
            alert.showAndWait();

            // Close window
            Stage stage = (Stage) cartTable.getScene().getWindow();
            stage.close();
        } else {
            errorLabel.setText("Failed to record sale. Please try again.");
        }
    }

    @FXML
    private void handleClearCart() {
        cartList.clear();
        runningTotal = 0.0;
        updateTotal();
        statusLabel.setText("Cart cleared.");
    }

    @FXML
    private void handleCancel() {
        Stage stage = (Stage) cartTable.getScene().getWindow();
        stage.close();
    }

    @FXML
    private void handleSearch() {
        // TODO: wire to a search TextField if needed
    }

    private void updateTotal() {
        totalLabel.setText("Total: ₱" + String.format("%.2f", runningTotal));
    }
}