package com.project.code.Repo;

import com.project.code.Model.Inventory;
import com.project.code.Model.Product;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactionl;
import java.util.List;

@repository
public interface ProductRepository extends JpaRepository<Product,Lon> {

    // 1. Encuentra todos los productos.
    @Override
    List<Product> findAll();

    // 2. Encuentra productos por su categoría.
    List<Product> findByCategory(String category);

    // 3. Encuentra productos dentro de un rango de precios.
    List<Product> findByPriceBetween(Double minPrice, Double maxPrice);

    // 4. Encuentra un producto por su SKU 
    List<Product> findBySku(String sku);

    // 5. Encuentra un producto por su nombre.
    Product findByName(String name);

    // 6. Encuentra un producto por su ID 
    Product findById(Long id);

    // 7. Encuentra productos por un patrón de nombre para una tienda específica.
        @Query("SELECT i.product FROM Inventory i WHERE i.store.id = :storeId AND i.product.category = :category")
    List<Product> findByNameLike(@Param("storeId") Long storeId, @Param("category") String category);

    // 8. Encuentra productos por nombre y categoría para una tienda específica.
    @Query("SELECT i.product FROM Inventory i WHERE i.store.id = :storeId AND LOWER(i.product.name) LIKE LOWER(CONCAT('%', :pname, '%')) AND i.product.category = :category")
    List<Product> findByNameAndCategory(@Param("storeId") Long storeId, @Param("pname") String pname, @Param("category") String category);

    // 9. Encuentra productos por categoría para una tienda específica.
    @Query("SELECT i.product FROM Inventory i WHERE i.store.id = :storeId AND i.product.category = :category")
    List<Product> findByCategoryAndStoreId(@Param("storeId") Long storeId, @Param("category") String category);

    // 10. Encuentra productos por un patrón de nombre (ignorando mayúsculas).
    @Query("SELECT i FROM Product i WHERE LOWER(i.name) LIKE LOWER(CONCAT('%', :pname, '%'))")
    List<Product> findProductBySubName(@Param("pname") String pname);

    // 11. Encuentra todos los productos para una tienda específica.
    @Query("SELECT i.product FROM Inventory i WHERE i.store.id = :storeId")
    List<Product> findProductsByStoreId(@Param("storeId") Long storeId);

    // 12. Encuentra productos por categoría para una tienda específica.
    @Query("SELECT i.product FROM Inventory i WHERE i.product.category = :category and i.store.id = :storeId")
    List<Product> findProductByCategory(@Param("category") String category, @Param("storeId") Long storeId);

    // 13. Encuentra productos por un patrón de nombre y categoría.
    @Query("SELECT i FROM Product i WHERE LOWER(i.name) LIKE LOWER(CONCAT('%', :pname, '%')) AND i.category = :category")
    List<Product> findProductBySubNameAndCategory(@Param("pname") String pname, @Param("category") String category);

}
