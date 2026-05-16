package com.example.capstone.database;

import com.example.capstone.model.Sale;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * SaleDAO — handles inserting sales and sale_items into the database.
 * The DB trigger trg_deduct_stock automatically deducts stock
 * from products when a sale_item is inserted.
 */
public class SaleDAO implements GenericDAO<Sale> {

    private Connection getConnection() {
        return DBConnection.getInstance().getConnection();
    }

    /**
     * Records a complete sale with all its line items.
     * The DB trigger handles stock deduction automatically.
     */
    public boolean recordSale(Sale sale) {
        String saleSql = "INSERT INTO sales (user_id, total_amount, notes) VALUES (?, ?, ?)";
        String itemSql = "INSERT INTO sale_items (sale_id, product_id, quantity_sold, unit_price, subtotal) "
                + "VALUES (?, ?, ?, ?, ?)";

        try {
            // Disable auto-commit for transaction
            getConnection().setAutoCommit(false);

            // Insert into sales table
            PreparedStatement saleStmt = getConnection()
                    .prepareStatement(saleSql, Statement.RETURN_GENERATED_KEYS);
            saleStmt.setInt(1, sale.getUserId());
            saleStmt.setDouble(2, sale.getTotalAmount());
            saleStmt.setString(3, sale.getNotes());
            saleStmt.executeUpdate();

            // Get generated sale_id
            ResultSet keys = saleStmt.getGeneratedKeys();
            if (!keys.next()) {
                getConnection().rollback();
                return false;
            }
            int saleId = keys.getInt(1);

            // Insert each sale item
            for (Sale.SaleItem item : sale.getItems()) {
                PreparedStatement itemStmt = getConnection().prepareStatement(itemSql);
                itemStmt.setInt(1, saleId);
                itemStmt.setInt(2, item.getProductId());
                itemStmt.setInt(3, item.getQuantitySold());
                itemStmt.setDouble(4, item.getUnitPrice());
                itemStmt.setDouble(5, item.getSubtotal());
                itemStmt.executeUpdate();
                // DB trigger trg_deduct_stock fires here automatically!
            }

            getConnection().commit();
            getConnection().setAutoCommit(true);
            return true;

        } catch (Exception e) {
            System.out.println("Error recording sale: " + e.getMessage());
            try {
                getConnection().rollback();
                getConnection().setAutoCommit(true);
            } catch (SQLException ex) {
                System.out.println("Rollback failed: " + ex.getMessage());
            }
            return false;
        }
    }

    @Override
    public boolean add(Sale sale) {
        return recordSale(sale);
    }

    @Override
    public boolean update(Sale sale) {
        // Sales are immutable once recorded
        return false;
    }

    @Override
    public boolean delete(int id) {
        // Sales are immutable once recorded
        return false;
    }

    @Override
    public List<Sale> getAll() {
        // TODO: implement if needed for reports
        return new ArrayList<>();
    }

    @Override
    public Sale getById(int id) {
        // TODO: implement if needed for reports
        return null;
    }
}