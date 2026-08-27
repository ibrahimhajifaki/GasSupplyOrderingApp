package com.example.gasordering.models;

public class Company {
    private String id;
    private String name;
    private String address;

    public Company() {
        // Required for Firebase
    }

    public Company(String name, String address) {
        this.name = name;
        this.address = address;
    }

    public Company(String id, String name, String address) {
        this.id = id;
        this.name = name;
        this.address = address;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    @Override
    public String toString() { return name; }
}


