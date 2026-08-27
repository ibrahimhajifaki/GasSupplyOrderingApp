package com.example.gasordering.models;

public class DeliveryInfo {
    private String scheduledDate;      // "2026-07-14"
    private String scheduledTime;      // "14:00"
    private String notes;              // "Deliver to shop"
    private String deliveryAddress;

    public DeliveryInfo() {}

    public DeliveryInfo(String scheduledDate, String scheduledTime, String notes) {
        this.scheduledDate = scheduledDate;
        this.scheduledTime = scheduledTime;
        this.notes = notes;
    }

    public String getScheduledDate() { return scheduledDate; }
    public void setScheduledDate(String scheduledDate) { this.scheduledDate = scheduledDate; }

    public String getScheduledTime() { return scheduledTime; }
    public void setScheduledTime(String scheduledTime) { this.scheduledTime = scheduledTime; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getDeliveryAddress() { return deliveryAddress; }
    public void setDeliveryAddress(String deliveryAddress) { this.deliveryAddress = deliveryAddress; }
}


