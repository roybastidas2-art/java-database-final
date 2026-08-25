package com.project.code.Controller;
import com.project.code.Model.Product;
import com.project.code.Repo.InventoryRepository;
import com.project.code.Repo.ProductRepository;
import com.project.code.Service.InventoryValidationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Configurar la Clase Controladora
@RestController
@RequestMapping("/product")
public class ProductController {

    // --- Dependencias Autowire con acceso privado ---
    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private InventoryValidationService serviceClass; // ServiceClass para lógica de negocio

    @Autowired
    private InventoryRepository inventoryRepository;

    /**
     * POST /product - Agrega un nuevo producto validando duplicados por nombre.
     */
    @PostMapping
    public Map<String, String> addProduct(@RequestBody Product product) {
        Map<String, String> response = new HashMap<>();
        try {
            // Validación: Verifica si el producto ya existe.
            // Nota: validateProduct devuelve true si NO existe (es decir, es válido para guardar)
            boolean isNew = serviceClass.validateProduct(product);

            if (!isNew) {
                response.put("message", "Error: Ya existe un producto con ese nombre.");
            } else {
                // Guardar Producto si es válido
                productRepository.save(product);
                response.put("message", "Producto guardado con éxito");
            }
        } catch (DataIntegrityViolationException e) {
            response.put("message", "Error de integridad: El código SKU ya está en uso por otro producto.");
        } catch (Exception e) {
            response.put("message", "Error al procesar la solicitud: " + e.getMessage());
        }
        return response;
    }

    /**
     * GET /product/product/{id} - Recupera un producto por su ID.
     */
    @GetMapping("/product/{id}")
    public Map<String, Object> getProductbyId(@PathVariable("id") Long id) {
        Map<String, Object> response = new HashMap<>();
        // Devolver Producto usando findById
        Product product = productRepository.findById(id);
        response.put("products", product);
        return response;
    }

    /**
     * PUT /product - Actualiza un producto existente en la base de datos.
     */
    @PutMapping
    public Map<String, String> updateProduct(@RequestBody Product product) {
        Map<String, String> response = new HashMap<>();
        try {
            // Guardar Producto actualizado
            productRepository.save(product);
            response.put("message", "Producto actualizado con éxito");
        } catch (Exception e) {
            response.put("message", "Error al actualizar el producto: " + e.getMessage());
        }
        return response;
    }

    /**
     * GET /product/category/{name}/{category} - Filtra productos según su nombre y categoría.
     */
    @GetMapping("/category/{name}/{category}")
    public Map<String, Object> filterbyCategoryProduct(
            @PathVariable("name") String name,
            @PathVariable("category") String category) {
        
        Map<String, Object> response = new HashMap<>();
        List<Product> filteredProducts;

        boolean isNameNull = "null".equalsIgnoreCase(name);
        boolean isCategoryNull = "null".equalsIgnoreCase(category);

        if (isNameNull && !isCategoryNull) {
            // Si name es "null", filtra solo por categoría
            filteredProducts = productRepository.findByCategory(category);
        } else if (!isNameNull && isCategoryNull) {
            // Si category es "null", aplica lógica alternativa de filtrado por nombre
            filteredProducts = productRepository.findProductBySubName(name);
        } else {
            // Si ambos parámetros están proporcionados
            filteredProducts = productRepository.findProductBySubNameAndCategory(name, category);
        }

        response.put("products", filteredProducts);
        return response;
    }

    /**
     * GET /product - Recupera todos los productos registrados en el sistema.
     */
    @GetMapping
    public Map<String, Object> listProduct() {
        Map<String, Object> response = new HashMap<>();
        // Devolver Todos los Productos usando el findAll de JpaRepository
        List<Product> products = productRepository.findAll();
        response.put("products", products);
        return response;
    }

    /**
     * GET /product/filter/{category}/{storeid} - Filtra productos por categoría y storeId.
     */
    @GetMapping("filter/{category}/{storeid}")
    public Map<String, Object> getProductbyCategoryAndStoreId(
            @PathVariable("category") String category,
            @PathVariable("storeid") Long storeId) {
        
        Map<String, Object> response = new HashMap<>();
        // Obtener Productos usando el método findProductByCategory del ProductRepository
        List<Product> products = productRepository.findProductByCategory(category, storeId);
        response.put("product", products);
        return response;
    }

    /**
     * DELETE /product/{id} - Elimina un producto por su id limpiando previamente sus inventarios.
     */
    @DeleteMapping("/{id}")
    public Map<String, String> deleteProduct(@PathVariable("id") Long id) {
        Map<String, String> response = new HashMap<>();
        try {
            // Validación: Verifica si el producto existe mediante ServiceClass
            boolean exists = serviceClass.validateProductId(id);
            if (!exists) {
                response.put("message", "El producto no está presente en la base de datos");
                return response;
            }

            // Eliminar Producto: Limpia primero de la tabla Inventory y luego de Product
            inventoryRepository.deleteByProductId(id);
            productRepository.deleteById(id);

            response.put("message", "El producto fue eliminado con éxito");
        } catch (Exception e) {
            response.put("message", "Error al intentar eliminar el producto: " + e.getMessage());
        }
        return response;
    }

    /**
     * GET /product/searchProduct/{name} - Busca productos por un patrón de nombre parcial.
     */
    @GetMapping("/searchProduct/{name}")
    public Map<String, Object> searchProduct(@PathVariable("name") String name) {
        Map<String, Object> response = new HashMap<>();
        // Devolver Resultados de Búsqueda usando findProductBySubName
        List<Product> products = productRepository.findProductBySubName(name);
        response.put("products", products);
        return response;
    }
}
