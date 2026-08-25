package com.project.code.Controller;
import com.project.code.Model.Inventory;
import com.project.code.Model.Product;
import com.project.code.Repo.InventoryRepository;
import com.project.code.Repo.ProductRepository;
import com.project.code.Service.InventoryValidationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/inventory")
public class InventoryController {

    // --- Dependencias Autowire con acceso privado ---
    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private InventoryValidationService serviceClass; // ServiceClass para validaciones

    /**
     * PUT /inventory - Actualiza el producto y su registro de inventario asociado.
     */
    @PutMapping
    public Map<String, String> updateInventory(@RequestBody CombinedRequest combinedRequest) {
        Map<String, String> response = new HashMap<>();
        try {
            Product product = combinedRequest.getProduct();
            Inventory inventory = combinedRequest.getInventory();

            // Valida el ID del producto usando ServiceClass
            boolean isProductValid = serviceClass.validateProductId(product.getId());
            if (!isProductValid) {
                response.put("message", "Error: El producto especificado no existe.");
                return response;
            }

            // Busca el inventario existente para este producto en la tienda indicada
            Inventory existingInventory = inventoryRepository.findByProductIdAndStoreId(
                    product.getId(), 
                    inventory.getStore().getId()
            );

            if (existingInventory != null) {
                // Actualiza el Product y el Inventory si el ID del producto es válido
                existingInventory.setStockLevel(inventory.getStockLevel());
                productRepository.save(product); 
                inventoryRepository.save(existingInventory); 
                response.put("message", "Producto actualizado con éxito");
            } else {
                response.put("message", "No hay datos disponibles");
            }
        } catch (DataIntegrityViolationException e) {
            response.put("message", "Error de integridad de datos: " + e.getMessage());
        } catch (Exception e) {
            response.put("message", "Error al actualizar el inventario: " + e.getMessage());
        }
        return response;
    }

    /**
     * POST /inventory - Guarda un nuevo registro de inventario.
     */
    @PostMapping
    public Map<String, String> saveInventory(@RequestBody Inventory inventory) {
        Map<String, String> response = new HashMap<>();
        try {
            // Verifica si el inventario ya existe. 
            // Nota: validateInventory devuelve true si NO existe (es decir, si es válido para guardarse)
            boolean isNew = serviceClass.validateInventory(inventory);

            if (!isNew) {
                response.put("message", "Los datos ya están presentes");
            } else {
                inventoryRepository.save(inventory);
                response.put("message", "datos guardados con éxito");
            }
        } catch (Exception e) {
            response.put("message", "Error al procesar la solicitud: " + e.getMessage());
        }
        return response;
    }

    /**
     * GET /inventory/{storeid} - Recupera productos para una tienda específica.
     */
    @GetMapping("/{storeid}")
    public Map<String, Object> getAllProducts(@PathVariable("storeid") Long storeId) {
        Map<String, Object> response = new HashMap<>();
        // Llama al método findProductsByStoreId en el ProductRepository
        List<Product> products = productRepository.findProductsByStoreId(storeId);
        response.put("products", products);
        return response;
    }

    /**
     * GET /inventory/filter/{category}/{name}/{storeid} - Filtra productos por categoría y/o nombre.
     */
    @GetMapping("filter/{category}/{name}/{storeid}")
    public Map<String, Object> getProductName(
            @PathVariable("category") String category,
            @PathVariable("name") String name,
            @PathVariable("storeid") Long storeId) {
        
        Map<String, Object> response = new HashMap<>();
        List<Product> filteredProducts;

        boolean isCategoryNull = "null".equalsIgnoreCase(category);
        boolean isNameNull = "null".equalsIgnoreCase(name);

        if (isCategoryNull && !isNameNull) {
            // Si category es "null", filtra solo por el nombre del producto
            filteredProducts = productRepository.findByNameLike(storeId, name);
        } else if (!isCategoryNull && isNameNull) {
            // Si name es "null", filtra solo por categoría
            filteredProducts = productRepository.findByCategoryAndStoreId(storeId, category);
        } else {
            // Si ambos están proporcionados, filtra productos por ambos parámetros
            filteredProducts = productRepository.findByNameAndCategory(storeId, name, category);
        }

        response.put("product", filteredProducts);
        return response;
    }

    /**
     * GET /inventory/search/{name}/{storeId} - Busca productos por nombre dentro de una tienda específica.
     */
    @GetMapping("search/{name}/{storeId}")
    public Map<String, Object> searchProduct(
            @PathVariable("name") String name,
            @PathVariable("storeId") Long storeId) {
        Map<String, Object> response = new HashMap<>();
        // Llama al método findByNameLike en el ProductRepository
        List<Product> products = productRepository.findByNameLike(storeId, name);
        response.put("product", products);
        return response;
    }

    /**
     * DELETE /inventory/{id} - Elimina un producto por su ID y su inventario correspondiente.
     */
    @DeleteMapping("/{id}")
    public Map<String, String> removeProduct(@PathVariable("id") Long id) {
        Map<String, String> response = new HashMap<>();
        
        // Verifica si el producto existe mediante ServiceClass
        boolean exists = serviceClass.validateProductId(id);
        if (!exists) {
            response.put("message", "El producto no está presente en la base de datos");
            return response;
        }

        // Si el producto existe, elimina la entrada de Inventory correspondiente
        inventoryRepository.deleteByProductId(id);
        // Opcional: Remueve también el producto de la tabla maestro
        productRepository.deleteById(id);

        response.put("message", "El producto fue eliminado con éxito");
        return response;
    }

    /**
     * GET /inventory/validate/{quantity}/{storeId}/{productId} - Valida disponibilidad de stock.
     */
    @GetMapping("validate/{quantity}/{storeId}/{productId}")
    public boolean validateQuantity(
            @PathVariable("quantity") Integer quantity,
            @PathVariable("storeId") Long storeId,
            @PathVariable("productId") Long productId) {
        
        // Recupera el inventario para el producto y la tienda
        Inventory inventory = inventoryRepository.findByProductIdAndStoreId(productId, storeId);
        
        if (inventory != null && inventory.getStockLevel() != null) {
            // Si el nivel de stock es mayor o igual a la cantidad solicitada, devuelve true
            return inventory.getStockLevel() >= quantity;
        }
        
        return false;
    }

    // --- CLASE AUXILIAR DTO PARA MANEJAR EL CUERPO COMBINADO DEL PUT ---
    public static class CombinedRequest {
        private Product product;
        private Inventory inventory;

        public Product getProduct() { return product; }
        public void setProduct(Product product) { this.product = product; }
        public Inventory getInventory() { return inventory; }
        public void setInventory(Inventory inventory) { this.inventory = inventory; }
    }
}
