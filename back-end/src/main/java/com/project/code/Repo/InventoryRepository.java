package com.project.code.Repo;

import com.project.code.Model.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

// Extiende JpaRepository para heredar las operaciones CRUD básicas.
// Se marca con @Repository para indicar que es un componente de persistencia de Spring.
@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    //  Buscar un registro de inventario por el ID del producto y el ID de la tienda.
    Inventory findByProductIdAndStoreId(Long productId, Long storeId);

    // Buscar una lista de registros de inventario para una tienda específica.
    List<Inventory> findByStore_Id(Long storeId);

    // Eliminar todos los registros de inventario relacionados con un ID de producto específico.
    @Modifying
    @Transactional
    void deleteByProductId(Long productId);
}
