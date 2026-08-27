package com.example.gasordering.models;

public class Order {
    private String id;
    private String agentId;
    private String companyId;
    private String status;
    private String createdAt;
    private String agentName;
    private String shopName;
    private String companyName;

    private double totalAmount;
    private String paymentStatus;
    private String paymentMethod;
    private String transactionId;
    private String paymentDate;

    private String scheduledDate;
    private String scheduledTime;
    private String deliveryNotes;
    private String deliveryAddress;

    private Boolean agentAccepted;
    private String acceptedAt;
    private String rejectedReason;

    private boolean revenueRecorded;
    private double revenueAmount;
    private String revenueRecordedAt;

    // NEW FIELDS FOR RESCHEDULING
    private boolean reschedulable;    // true if owner can reschedule after rejection
    private int rejectionCount;       // number of times rejected

    public Order() {}

    public Order(String agentId, String companyId) {
        this.agentId = agentId;
        this.companyId = companyId;
        this.status = "PENDING";
        this.paymentStatus = "UNPAID";
        this.agentAccepted = null;
        this.revenueRecorded = false;
        this.reschedulable = false;
        this.rejectionCount = 0;
    }

    // ========== Getters and Setters ==========

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getAgentId() { return agentId; }
    public void setAgentId(String agentId) { this.agentId = agentId; }

    public String getCompanyId() { return companyId; }
    public void setCompanyId(String companyId) { this.companyId = companyId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getAgentName() { return agentName; }
    public void setAgentName(String agentName) { this.agentName = agentName; }

    public String getShopName() { return shopName; }
    public void setShopName(String shopName) { this.shopName = shopName; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }

    public String getPaymentDate() { return paymentDate; }
    public void setPaymentDate(String paymentDate) { this.paymentDate = paymentDate; }

    public String getScheduledDate() { return scheduledDate; }
    public void setScheduledDate(String scheduledDate) { this.scheduledDate = scheduledDate; }

    public String getScheduledTime() { return scheduledTime; }
    public void setScheduledTime(String scheduledTime) { this.scheduledTime = scheduledTime; }

    public String getDeliveryNotes() { return deliveryNotes; }
    public void setDeliveryNotes(String deliveryNotes) { this.deliveryNotes = deliveryNotes; }

    public String getDeliveryAddress() { return deliveryAddress; }
    public void setDeliveryAddress(String deliveryAddress) { this.deliveryAddress = deliveryAddress; }

    public Boolean getAgentAccepted() { return agentAccepted; }
    public void setAgentAccepted(Boolean agentAccepted) { this.agentAccepted = agentAccepted; }

    public String getAcceptedAt() { return acceptedAt; }
    public void setAcceptedAt(String acceptedAt) { this.acceptedAt = acceptedAt; }

    public String getRejectedReason() { return rejectedReason; }
    public void setRejectedReason(String rejectedReason) { this.rejectedReason = rejectedReason; }

    public boolean isRevenueRecorded() { return revenueRecorded; }
    public void setRevenueRecorded(boolean revenueRecorded) { this.revenueRecorded = revenueRecorded; }

    public double getRevenueAmount() { return revenueAmount; }
    public void setRevenueAmount(double revenueAmount) { this.revenueAmount = revenueAmount; }

    public String getRevenueRecordedAt() { return revenueRecordedAt; }
    public void setRevenueRecordedAt(String revenueRecordedAt) { this.revenueRecordedAt = revenueRecordedAt; }

    // ========== NEW GETTERS AND SETTERS ==========

    public boolean isReschedulable() {
        return reschedulable;
    }

    public void setReschedulable(boolean reschedulable) {
        this.reschedulable = reschedulable;
    }

    public int getRejectionCount() {
        return rejectionCount;
    }

    public void setRejectionCount(int rejectionCount) {
        this.rejectionCount = rejectionCount;
    }

    // ========== STATUS HELPER METHODS ==========

    public boolean isAwaitingAcceptance() {
        return "AWAITING_ACCEPTANCE".equals(status);
    }

    public boolean isPending() {
        return "PENDING".equals(status);
    }

    public boolean isConfirmed() {
        return "CONFIRMED".equals(status);
    }

    public boolean isRejected() {
        return "REJECTED".equals(status);
    }

    public boolean isDelivered() {
        return "DELIVERED".equals(status);
    }

    public boolean isDispatched() {
        return "DISPATCHED".equals(status);
    }

    @Override
    public String toString() {
        return "Order{" +
                "id='" + id + '\'' +
                ", agentId='" + agentId + '\'' +
                ", companyId='" + companyId + '\'' +
                ", status='" + status + '\'' +
                ", totalAmount=" + totalAmount +
                '}';
    }

}


