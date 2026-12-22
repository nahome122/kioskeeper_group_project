package com.kioskkeeper.app.models;

public class Customer {

    private int id;
    private String name;
    private String phone;
    private String address;
    private double totalDebt;

    public Customer() {
    }

    public Customer(String name, String phone, String address, double totalDebt) {
        setName(name);
        this.phone = phone;
        this.address = address;
        setTotalDebt(totalDebt);
    }

    public Customer(int id, String name, String phone, String address, double totalDebt) {
        this.id = id;
        setName(name);
        this.phone = phone;
        this.address = address;
        setTotalDebt(totalDebt);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setId(long id) {
        this.id = (int) id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name cannot be null or empty.");
        }
        this.name = name.trim();
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public double getTotalDebt() {
        return totalDebt;
    }

    public void setTotalDebt(double totalDebt) {
        if (totalDebt < 0) {
            throw new IllegalArgumentException("Total debt cannot be negative.");
        }
        this.totalDebt = totalDebt;
    }
}
