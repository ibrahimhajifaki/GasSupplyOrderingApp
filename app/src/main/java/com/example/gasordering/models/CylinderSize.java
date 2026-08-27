package com.example.gasordering.models;

public class CylinderSize {
    private String id;
    private String companyId;
    private int sizeKg;
    private String description;
    private double price; // NEW: Price per cylinder
    private String companyName;

    public CylinderSize() {
        // Required for Firebase
    }

    public CylinderSize(String companyId, int sizeKg, String description, double price) {
        this.companyId = companyId;
        this.sizeKg = sizeKg;
        this.description = description;
        this.price = price;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getCompanyId() { return companyId; }
    public void setCompanyId(String companyId) { this.companyId = companyId; }

    public int getSizeKg() { return sizeKg; }
    public void setSizeKg(int sizeKg) { this.sizeKg = sizeKg; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    @Override
    public String toString() {
        return sizeKg + " kg - " + description + " (TZS " + String.format("%,.0f", price) + ")";
    }
}

