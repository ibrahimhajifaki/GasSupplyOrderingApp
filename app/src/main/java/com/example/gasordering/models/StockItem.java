package com.example.gasordering.models;

public class StockItem {
    private String cylinderSizeId;
    private int sizeKg;
    private int available;
    private int reserved;
    private int sold;
    private String lastUpdated;
    private double price;

    public StockItem() {}

    public StockItem(String cylinderSizeId, int sizeKg, int available, double price) {
        this.cylinderSizeId = cylinderSizeId;
        this.sizeKg = sizeKg;
        this.available = available;
        this.reserved = 0;
        this.sold = 0;
        this.price = price;
    }

    public String getCylinderSizeId() { return cylinderSizeId; }
    public void setCylinderSizeId(String cylinderSizeId) { this.cylinderSizeId = cylinderSizeId; }

    public int getSizeKg() { return sizeKg; }
    public void setSizeKg(int sizeKg) { this.sizeKg = sizeKg; }

    public int getAvailable() { return available; }
    public void setAvailable(int available) { this.available = available; }

    public int getReserved() { return reserved; }
    public void setReserved(int reserved) { this.reserved = reserved; }

    public int getSold() { return sold; }
    public void setSold(int sold) { this.sold = sold; }

    public String getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(String lastUpdated) { this.lastUpdated = lastUpdated; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getTotalStock() { return available + reserved + sold; }
    public boolean isLowStock() { return available < 10; }
    public boolean isOutOfStock() { return available <= 0; }
}


