package com.example.gasordering.models;

import java.util.HashMap;
import java.util.Map;

public class Inventory {
    private String companyId;
    private Map<String, StockItem> stock;
    private double totalRevenue;
    private double todayRevenue;
    private double monthlyRevenue;
    private int lowStockThreshold;
    private String lastUpdated;

    public Inventory() {
        this.stock = new HashMap<>();
        this.totalRevenue = 0;
        this.todayRevenue = 0;
        this.monthlyRevenue = 0;
        this.lowStockThreshold = 10;
    }

    public String getCompanyId() { return companyId; }
    public void setCompanyId(String companyId) { this.companyId = companyId; }

    public Map<String, StockItem> getStock() { return stock; }
    public void setStock(Map<String, StockItem> stock) { this.stock = stock; }

    public double getTotalRevenue() { return totalRevenue; }
    public void setTotalRevenue(double totalRevenue) { this.totalRevenue = totalRevenue; }

    public double getTodayRevenue() { return todayRevenue; }
    public void setTodayRevenue(double todayRevenue) { this.todayRevenue = todayRevenue; }

    public double getMonthlyRevenue() { return monthlyRevenue; }
    public void setMonthlyRevenue(double monthlyRevenue) { this.monthlyRevenue = monthlyRevenue; }

    public int getLowStockThreshold() { return lowStockThreshold; }
    public void setLowStockThreshold(int lowStockThreshold) { this.lowStockThreshold = lowStockThreshold; }

    public String getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(String lastUpdated) { this.lastUpdated = lastUpdated; }

    /**
     * Add revenue to all summaries
     */
    public void addRevenue(double amount) {
        this.totalRevenue += amount;
        this.todayRevenue += amount;
        this.monthlyRevenue += amount;
    }

    /**
     * Get a specific stock item by cylinder size ID
     */
    public StockItem getStockItem(String cylinderSizeId) {
        return stock.get(cylinderSizeId);
    }

    /**
     * Check if there is enough stock available for an order
     */
    public boolean hasStock(String cylinderSizeId, int quantity) {
        StockItem item = stock.get(cylinderSizeId);
        if (item == null) return false;
        return item.getAvailable() >= quantity;
    }

    /**
     * Reserve stock when order is confirmed by owner
     */
    public void reserveStock(String cylinderSizeId, int quantity) {
        StockItem item = stock.get(cylinderSizeId);
        if (item != null) {
            item.setAvailable(item.getAvailable() - quantity);
            item.setReserved(item.getReserved() + quantity);
            item.setLastUpdated(getCurrentTimestamp());
        }
    }

    /**
     * Release reserved stock when agent rejects delivery
     */
    public void releaseStock(String cylinderSizeId, int quantity) {
        StockItem item = stock.get(cylinderSizeId);
        if (item != null) {
            item.setAvailable(item.getAvailable() + quantity);
            item.setReserved(item.getReserved() - quantity);
            item.setLastUpdated(getCurrentTimestamp());
        }
    }

    /**
     * Confirm sale when agent accepts delivery
     */
    public void confirmSale(String cylinderSizeId, int quantity) {
        StockItem item = stock.get(cylinderSizeId);
        if (item != null) {
            item.setReserved(item.getReserved() - quantity);
            item.setSold(item.getSold() + quantity);
            item.setLastUpdated(getCurrentTimestamp());
        }
    }

    /**
     * Add stock to inventory (Owner adds new stock)
     * FIXED: Properly handles new stock items with all fields
     */
    public void addStock(String cylinderSizeId, int quantity) {
        StockItem item = stock.get(cylinderSizeId);
        if (item != null) {
            // Existing stock item - increase available
            item.setAvailable(item.getAvailable() + quantity);
            item.setLastUpdated(getCurrentTimestamp());
        } else {
            // New stock item - create with default values
            // The sizeKg and price will be set separately when we have the data
            StockItem newItem = new StockItem();
            newItem.setCylinderSizeId(cylinderSizeId);
            newItem.setAvailable(quantity);
            newItem.setReserved(0);
            newItem.setSold(0);
            newItem.setLastUpdated(getCurrentTimestamp());
            stock.put(cylinderSizeId, newItem);
        }
        this.lastUpdated = getCurrentTimestamp();
    }

    /**
     * Add stock with full details (size and price)
     * This is used when we have the cylinder size information
     */
    public void addStock(String cylinderSizeId, int quantity, int sizeKg, double price) {
        StockItem item = stock.get(cylinderSizeId);
        if (item != null) {
            // Existing stock item - update available and also update size/price if they are 0
            item.setAvailable(item.getAvailable() + quantity);
            if (item.getSizeKg() == 0) {
                item.setSizeKg(sizeKg);
            }
            if (item.getPrice() == 0) {
                item.setPrice(price);
            }
            item.setLastUpdated(getCurrentTimestamp());
        } else {
            // New stock item with all details
            StockItem newItem = new StockItem(cylinderSizeId, sizeKg, quantity, price);
            newItem.setReserved(0);
            newItem.setSold(0);
            newItem.setLastUpdated(getCurrentTimestamp());
            stock.put(cylinderSizeId, newItem);
        }
        this.lastUpdated = getCurrentTimestamp();
    }

    /**
     * Add a pre-created StockItem directly
     */
    public void addStockItem(StockItem item) {
        if (item != null && item.getCylinderSizeId() != null) {
            stock.put(item.getCylinderSizeId(), item);
            this.lastUpdated = getCurrentTimestamp();
        }
    }

    /**
     * Get total available stock count
     */
    public int getTotalAvailable() {
        int total = 0;
        for (StockItem item : stock.values()) {
            total += item.getAvailable();
        }
        return total;
    }

    /**
     * Get total reserved stock count
     */
    public int getTotalReserved() {
        int total = 0;
        for (StockItem item : stock.values()) {
            total += item.getReserved();
        }
        return total;
    }

    /**
     * Get total sold stock count
     */
    public int getTotalSold() {
        int total = 0;
        for (StockItem item : stock.values()) {
            total += item.getSold();
        }
        return total;
    }

    /**
     * Check if any stock item is low
     */
    public boolean hasLowStock() {
        for (StockItem item : stock.values()) {
            if (item.isLowStock()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Get all low stock items
     */
    public Map<String, StockItem> getLowStockItems() {
        Map<String, StockItem> lowItems = new HashMap<>();
        for (Map.Entry<String, StockItem> entry : stock.entrySet()) {
            if (entry.getValue().isLowStock()) {
                lowItems.put(entry.getKey(), entry.getValue());
            }
        }
        return lowItems;
    }

    private String getCurrentTimestamp() {
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat(
                "yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault()
        );
        return sdf.format(new java.util.Date());
    }
}


