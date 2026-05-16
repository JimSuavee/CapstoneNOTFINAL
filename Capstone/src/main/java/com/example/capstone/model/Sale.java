package com.example.capstone.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Sale model — maps to the 'sales' table in inventory_db.
 * Supports Record Sale use case.
 */
public class Sale extends BaseEntity {

    private int userId;
    private LocalDateTime saleDate;
    private double totalAmount;
    private String notes;
    private List<SaleItem> items;

    // Inner class for sale line items
    public static class SaleItem {
        private int productId;
        private String productName;
        private int quantitySold;
        private double unitPrice;
        private double subtotal;

        public SaleItem(int productId, String productName,
                        int quantitySold, double unitPrice) {
            this.productId    = productId;
            this.productName  = productName;
            this.quantitySold = quantitySold;
            this.unitPrice    = unitPrice;
            this.subtotal     = quantitySold * unitPrice;
        }

        public int    getProductId()    { return productId; }
        public String getProductName()  { return productName; }
        public int    getQuantitySold() { return quantitySold; }
        public double getUnitPrice()    { return unitPrice; }
        public double getSubtotal()     { return subtotal; }
    }

    public Sale() {
        this.items = new ArrayList<>();
    }

    public int getUserId()              { return userId; }
    public void setUserId(int userId)   { this.userId = userId; }

    public LocalDateTime getSaleDate()                  { return saleDate; }
    public void setSaleDate(LocalDateTime saleDate)     { this.saleDate = saleDate; }

    public double getTotalAmount()                      { return totalAmount; }
    public void setTotalAmount(double totalAmount)      { this.totalAmount = totalAmount; }

    public String getNotes()                            { return notes; }
    public void setNotes(String notes)                  { this.notes = notes; }

    public List<SaleItem> getItems()                    { return items; }
    public void addItem(SaleItem item)                  { items.add(item); }

    public void computeTotal() {
        totalAmount = items.stream()
                .mapToDouble(SaleItem::getSubtotal)
                .sum();
    }

    @Override
    public String getDisplayLabel() {
        return "Sale #" + id;
    }
}