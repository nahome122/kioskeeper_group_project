package com.kioskkeeper.app.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.kioskkeeper.app.data.entity.CategoryEntity;
import com.kioskkeeper.app.repository.KioskRepository;

import java.util.List;

public class CategoryViewModel extends AndroidViewModel {

    private final KioskRepository repository;
    private final LiveData<List<CategoryEntity>> categories;

    public CategoryViewModel(@NonNull Application application) {
        super(application);
        repository = new KioskRepository(application);
        categories = repository.getAllCategories();
    }

    public LiveData<List<CategoryEntity>> getCategories() {
        return categories;
    }

    public void addCategory(CategoryEntity category) {
        repository.insertCategory(category);
    }
}
