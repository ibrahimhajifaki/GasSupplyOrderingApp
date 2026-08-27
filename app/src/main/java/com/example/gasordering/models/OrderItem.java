package com.example.gasordering.models;

public class OrderItem {
    private String id;
    private String orderId;
    private String cylinderSizeId;
    private int quantity;
    private int sizeKg;
    private String description;

    public OrderItem() {
        // Required for Firebase
    }

    public OrderItem(String orderId, String cylinderSizeId, int quantity) {
        this.orderId = orderId;
        this.cylinderSizeId = cylinderSizeId;
        this.quantity = quantity;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }

    public String getCylinderSizeId() { return cylinderSizeId; }
    public void setCylinderSizeId(String cylinderSizeId) { this.cylinderSizeId = cylinderSizeId; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public int getSizeKg() { return sizeKg; }
    public void setSizeKg(int sizeKg) { this.sizeKg = sizeKg; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}


