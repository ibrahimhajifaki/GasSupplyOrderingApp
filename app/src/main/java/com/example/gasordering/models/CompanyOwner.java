package com.example.gasordering.models;

public class CompanyOwner {
    private String id;
    private String userId;
    private String companyId;
    private String userName;
    private String userEmail;
    private String companyName;

    public CompanyOwner() {
        // Required for Firebase
    }

    public CompanyOwner(String userId, String companyId) {
        this.userId = userId;
        this.companyId = companyId;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getCompanyId() { return companyId; }
    public void setCompanyId(String companyId) { this.companyId = companyId; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getUserEmail() { return userEmail; }
    public void setUserEmail(String userEmail) { this.userEmail = userEmail; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
}

