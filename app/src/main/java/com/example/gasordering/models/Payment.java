package com.example.gasordering.models;

public class Payment {
    private String id;
    private String orderId;
    private String agentId;
    private String companyId;
    private double amount;
    private String paymentMethod; // MIX_BY_YAS, HALOPESA, MPESA, CLICKPESA
    private String transactionId;
    private String status; // INITIATED, COMPLETED, FAILED
    private String phoneNumber;
    private String createdAt;
    private String completedAt;

    public Payment() {
        // Required for Firebase
    }

    public Payment(String orderId, String agentId, String companyId, double amount,
                   String paymentMethod, String phoneNumber) {
        this.orderId = orderId;
        this.agentId = agentId;
        this.companyId = companyId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.phoneNumber = phoneNumber;
        this.status = "INITIATED";
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }

    public String getAgentId() { return agentId; }
    public void setAgentId(String agentId) { this.agentId = agentId; }

    public String getCompanyId() { return companyId; }
    public void setCompanyId(String companyId) { this.companyId = companyId; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getCompletedAt() { return completedAt; }
    public void setCompletedAt(String completedAt) { this.completedAt = completedAt; }
}


