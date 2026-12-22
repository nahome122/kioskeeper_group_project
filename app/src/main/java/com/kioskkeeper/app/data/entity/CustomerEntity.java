package com.kioskkeeper.app.data.entity;

import com.kioskkeeper.app.models.Customer;

public class CustomerEntity extends Customer {

    public CustomerEntity() {
    }

    public CustomerEntity(String name, String phone, String address, double totalDebt) {
        super(name, phone, address, totalDebt);
    }

    public CustomerEntity(long id, String name, String phone, String address) {
        super((int) id, name, phone, address, 0.0);
    }

    public CustomerEntity(long id, String name, String phone, String address, double totalDebt) {
        super((int) id, name, phone, address, totalDebt);
    }
}
