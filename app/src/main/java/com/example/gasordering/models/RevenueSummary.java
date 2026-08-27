package com.example.gasordering.models;

public class RevenueSummary {
    private double total;
    private double today;
    private double thisMonth;
    private String lastUpdated;

    public RevenueSummary() {
        this.total = 0;
        this.today = 0;
        this.thisMonth = 0;
    }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }

    public double getToday() { return today; }
    public void setToday(double today) { this.today = today; }

    public double getThisMonth() { return thisMonth; }
    public void setThisMonth(double thisMonth) { this.thisMonth = thisMonth; }

    public String getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(String lastUpdated) { this.lastUpdated = lastUpdated; }

    public void addRevenue(double amount) {
        this.total += amount;
        this.today += amount;
        this.thisMonth += amount;
    }
}


