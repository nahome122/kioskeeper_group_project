package com.kioskkeeper.app.data.entity;

import com.kioskkeeper.app.models.Category;

public class CategoryEntity extends Category {

    public CategoryEntity() {
    }

    public CategoryEntity(String name, String description) {
        super(name, description);
    }

    public CategoryEntity(int id, String name, String description) {
        super(id, name, description);
    }

    public CategoryEntity(long id, String name, String description) {
        super((int) id, name, description);
    }
}
