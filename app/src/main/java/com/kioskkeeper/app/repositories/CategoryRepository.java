package com.kioskkeeper.app.repositories;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.kioskkeeper.app.dao.CategoryDAO;
import com.kioskkeeper.app.models.Category;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CategoryRepository {
    private final CategoryDAO categoryDAO;
    private final ExecutorService executor;

    public CategoryRepository(CategoryDAO categoryDAO) {
        if (categoryDAO == null) {
            throw new IllegalArgumentException("CategoryDAO cannot be null");
        }
        this.categoryDAO = categoryDAO;
        this.executor = Executors.newSingleThreadExecutor();
    }

    public void insert(Category category, OnResultListener<Long> listener) {
        executor.execute(() -> {
            try {
                if (category == null || category.getName() == null || category.getName().trim().isEmpty()) {
                    if (listener != null) listener.onError("Category name cannot be empty");
                    return;
                }
                long id = categoryDAO.insert(category);
                if (id != -1) {
                    if (listener != null) listener.onSuccess(id);
                } else {
                    if (listener != null) listener.onError("Failed to insert category or category already exists");
                }
            } catch (Exception e) {
                if (listener != null) listener.onError(e.getMessage());
            }
        });
    }

    public void update(Category category, OnResultListener<Boolean> listener) {
        executor.execute(() -> {
            try {
                if (category == null || category.getId() <= 0) {
                    if (listener != null) listener.onError("Invalid category for update");
                    return;
                }
                int rows = categoryDAO.update(category);
                if (rows > 0) {
                    if (listener != null) listener.onSuccess(true);
                } else {
                    if (listener != null) listener.onError("Failed to update category");
                }
            } catch (Exception e) {
                if (listener != null) listener.onError(e.getMessage());
            }
        });
    }

    public void delete(long id, OnResultListener<Boolean> listener) {
        executor.execute(() -> {
            try {
                if (id <= 0) {
                    if (listener != null) listener.onError("Invalid category ID");
                    return;
                }
                int rows = categoryDAO.delete(id);
                if (rows > 0) {
                    if (listener != null) listener.onSuccess(true);
                } else {
                    if (listener != null) listener.onError("Category not found or failed to delete");
                }
            } catch (Exception e) {
                if (listener != null) listener.onError(e.getMessage());
            }
        });
    }

    public void getById(long id, OnResultListener<Category> listener) {
        executor.execute(() -> {
            try {
                Category cat = categoryDAO.getById(id);
                if (cat != null) {
                    if (listener != null) listener.onSuccess(cat);
                } else {
                    if (listener != null) listener.onError("Category not found");
                }
            } catch (Exception e) {
                if (listener != null) listener.onError(e.getMessage());
            }
        });
    }

    public LiveData<List<Category>> getAll() {
        MutableLiveData<List<Category>> data = new MutableLiveData<>();
        executor.execute(() -> data.postValue(categoryDAO.getAll()));
        return data;
    }

    public LiveData<List<Category>> search(String query) {
        MutableLiveData<List<Category>> data = new MutableLiveData<>();
        executor.execute(() -> data.postValue(categoryDAO.search(query)));
        return data;
    }

    public interface OnResultListener<T> {
        void onSuccess(T result);
        void onError(String error);
    }
}
