package com.project.code.Service;

import com.project.code.Model.Inventory;
import com.project.code.Model.Product;
import com.project.code.Repo.InventoryRepository;
import com.project.code.Repo.ProductRepository;
import org.springframework.stereotype.Service;

// Consejo: Agrega la anotación @Service encima de la definición de la clase
@Service
public class InventoryValidationService {

    // Declara los repositorios necesarios como privados y final
    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;

    // Constructor para inyectar los repositorios requeridos
    public InventoryValidationService(ProductRepository productRepository, InventoryRepository inventoryRepository) {
        this.productRepository = productRepository;
        this.inventoryRepository = inventoryRepository;
    }

    /**
     * Verifica si existe un registro de inventario para una combinación dada de producto y tienda.
     * 
     * @param inventory El objeto de inventario que deseas validar
     * @return false si ya existe un registro de inventario, de lo contrario true
     */
    public boolean validateInventory(Inventory inventory) {
        // Validación de seguridad para prevenir NullPointerException
        if (inventory == null || inventory.getProduct() == null || inventory.getStore() == null) {
            return false;
        }

        // Consejo: Usa inventoryRepository.findByProductIdAndStoreId() para verificar registros existentes
        Inventory existingInventory = inventoryRepository.findByProductIdAndStoreId(
                inventory.getProduct().getId(), 
                inventory.getStore().getId()
        );

        // Devuelve false si el inventario ya existe, y true de lo contrario
        return existingInventory == null;
    }

    /**
     * Verifica si un producto existe por su nombre.
     * 
     * @param product El producto que deseas validar
     * @return false si ya existe un producto con el mismo nombre, de lo contrario true
     */
    public boolean validateProduct(Product product) {
        if (product == null || product.getName() == null) {
            return false;
        }

        // Consejo: Usa productRepository.findByName() para verificar si ya existe
        Product existingProduct = productRepository.findByName(product.getName());

        // Si existe, devuelve false; de lo contrario, devuelve true
        return existingProduct == null;
    }

    /**
     * Valida si un producto existe por su ID.
     * 
     * @param id El ID del producto que deseas validar
     * @return false si el producto no existe con el ID dado, de lo contrario true
     */
    public boolean validateProductId(long id) {
        // Consejo: Usa productRepository.findById() para verificar si el producto existe
        Product product = productRepository.findById(id);

        // Si el producto es null, devuelve false; de lo contrario, devuelve true
        return product != null;
    }

    /**
     * Recupera el registro de inventario para una combinación dada de producto y tienda.
     * 
     * @param inventory El objeto de inventario que se busca
     * @return El registro de inventario encontrado para la combinación dada
     */
    public Inventory getInventoryId(Inventory inventory) {
        if (inventory == null || inventory.getProduct() == null || inventory.getStore() == null) {
            return null;
        }

        // Consejo: Usa inventoryRepository.findByProductIdAndStoreId() para obtener el registro de inventario
        return inventoryRepository.findByProductIdAndStoreId(
                inventory.getProduct().getId(), 
                inventory.getStore().getId()
        );
    }
}