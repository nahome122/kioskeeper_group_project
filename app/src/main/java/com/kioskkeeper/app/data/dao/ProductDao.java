package com.kioskkeeper.app.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.kioskkeeper.app.data.entity.ProductEntity;

import java.util.List;

@Dao
public interface ProductDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(ProductEntity product);

    @Update
    void update(ProductEntity product);

    @Delete
    void delete(ProductEntity product);

    @Query("SELECT * FROM products ORDER BY name ASC")
    LiveData<List<ProductEntity>> getAllProducts();

    @Query("SELECT * FROM products WHERE name LIKE '%' || :query || '%' ORDER BY name ASC")
    LiveData<List<ProductEntity>> searchProducts(String query);

    @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
    ProductEntity getProductById(long id);

    @Query("SELECT SUM(quantity) FROM products")
    LiveData<Integer> getTotalStockCount();

    @Query("UPDATE products SET quantity = quantity - :quantitySold WHERE id = :productId AND quantity >= :quantitySold")
    int deductStock(long productId, int quantitySold);

    @Query("UPDATE products SET quantity = quantity + :addedQuantity WHERE id = :productId")
    void addStock(long productId, int addedQuantity);
}
