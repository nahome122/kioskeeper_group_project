package com.kioskkeeper.app.viewmodels;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.kioskkeeper.app.database.DatabaseHelper;
import com.kioskkeeper.app.models.Category;
import com.kioskkeeper.app.repositories.CategoryRepository;

import java.util.List;

public class CategoryViewModel extends AndroidViewModel {
    private final CategoryRepository repository;
    private final LiveData<List<Category>> categories;
    private final MutableLiveData<String> errorState = new MutableLiveData<>();
    private final MutableLiveData<String> successState = new MutableLiveData<>();

    public CategoryViewModel(@NonNull Application application) {
        super(application);
        DatabaseHelper dbHelper = DatabaseHelper.getInstance(application);
        repository = new CategoryRepository(dbHelper.getCategoryDAO());
        categories = repository.getAll();
    }

    public LiveData<List<Category>> getCategories() {
        return categories;
    }

    public LiveData<String> getErrorState() {
        return errorState;
    }

    public LiveData<String> getSuccessState() {
        return successState;
    }

    public void addCategory(Category category) {
        repository.insert(category, new CategoryRepository.OnResultListener<Long>() {
            @Override
            public void onSuccess(Long result) {
                successState.postValue("Category added successfully");
            }

            @Override
            public void onError(String error) {
                errorState.postValue(error);
            }
        });
    }

    public void updateCategory(Category category) {
        repository.update(category, new CategoryRepository.OnResultListener<Boolean>() {
            @Override
            public void onSuccess(Boolean result) {
                successState.postValue("Category updated successfully");
            }

            @Override
            public void onError(String error) {
                errorState.postValue(error);
            }
        });
    }

    public void deleteCategory(long id) {
        repository.delete(id, new CategoryRepository.OnResultListener<Boolean>() {
            @Override
            public void onSuccess(Boolean result) {
                successState.postValue("Category deleted successfully");
            }

            @Override
            public void onError(String error) {
                errorState.postValue(error);
            }
        });
    }
}
