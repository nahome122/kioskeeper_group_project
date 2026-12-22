package com.kioskkeeper.app.models;

public class Category {

    private int id;
    private String name;
    private String description;

    public Category() {
    }

    public Category(String name, String description) {
        setName(name);
        this.description = description;
    }

    public Category(int id, String name, String description) {
        this.id = id;
        setName(name);
        this.description = description;
    }

    public Category(long id, String name, String description) {
        this.id = (int) id;
        setName(name);
        this.description = description;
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
            throw new IllegalArgumentException("Category name cannot be null or empty.");
        }
        this.name = name.trim();
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
