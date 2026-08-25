package com.project.code.Service;

import com.project.code.Model.*;
import com.project.code.Repo.*;
import com.project.code.DTO.PlaceOrderRequestDTO;
import com.project.code.DTO.PurchaseProductDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

// Consejo: Agrega la anotación @Service encima de la definición de la clase
@Service
public class OrderService {

    // --- Autowire los repositorios necesarios manteniendo el especificador de acceso como privado ---
    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private StoreRepository storeRepository;

    @Autowired
    private OrderDetailsRepository orderDetailsRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    /**
     * Procesa el pedido de un cliente, incluyendo el guardado de los detalles del pedido 
     * y los artículos asociados, descontando el stock correspondiente de cada inventario.
     * 
     * @param placeOrderRequest Datos de solicitud para realizar un pedido.
     */
    @Transactional // Recomendado: revierte los cambios si algún producto se queda sin stock a mitad del proceso
    public void saveOrder(PlaceOrderRequestDTO placeOrderRequest) {

        // 1. Recuperar o Crear el Cliente
        // Consejo: Usa customerRepository.findByEmail() para verificar si hay un cliente existente
        Customer customer = customerRepository.findByEmail(placeOrderRequest.getEmail());
        
        if (customer == null) {
            // Si el cliente no se encuentra, se crea un nuevo objeto Customer
            customer = new Customer();
            customer.setName(placeOrderRequest.getCustomerName());
            customer.setEmail(placeOrderRequest.getEmail());
            customer.setPhone(placeOrderRequest.getPhone());
            // Y se guarda en el repositorio
            customer = customerRepository.save(customer);
        }

        // 2. Recuperar la Tienda
        // Consejo: Usa storeRepository.findById() para recuperar la tienda. Siempre verifica si está presente.
        Store store = storeRepository.findById(placeOrderRequest.getStoreId());
        if (store == null) {
            // Si no existe, lanza una excepción en tiempo de ejecución para manejar el error
            throw new RuntimeException("Error: La tienda con ID " + placeOrderRequest.getStoreId() + " no existe en la base de datos.");
        }

        // 3. Crear OrderDetails
        OrderDetails orderDetails = new OrderDetails();
        orderDetails.setCustomer(customer);
        orderDetails.setStore(store);
        // Detalles del Pedido: Asegúrate de que el totalPrice se pase correctamente desde los datos de la solicitud
        orderDetails.setTotalPrice(placeOrderRequest.getTotalPrice());
        // Consejo: Establece la fecha del pedido con java.time.LocalDateTime.now()
        orderDetails.setDateTime(LocalDateTime.now());
        
        // Guarda el pedido principal en el repositorio
        orderDetails = orderDetailsRepository.save(orderDetails);

        // 4. Crear y Guardar OrderItems (Manejo de Múltiples Artículos)
        // Itera a través de cada producto en la lista purchaseProduct
        for (PurchaseProductDTO purchaseProduct : placeOrderRequest.getPurchaseProducts()) {
            
            // Validar la existencia del producto
            Product product = productRepository.findById(purchaseProduct.getProductId());
            if (product == null) {
                throw new RuntimeException("Error: El producto con ID " + purchaseProduct.getProductId() + " no existe.");
            }

            // Consejo: Usa inventoryRepository.findByProductIdandStoreId() para obtener el inventario de la tienda
            Inventory inventory = inventoryRepository.findByProductIdAndStoreId(purchaseProduct.getProductId(), store.getId());
            if (inventory == null) {
                throw new RuntimeException("Error: No se encontró registro de inventario para el producto '" 
                        + product.getName() + "' en la tienda '" + store.getName() + "'.");
            }

            // Gestión del Nivel de Stock: Disminuye el nivel de stock del producto en el inventario de la tienda
            int updatedStock = inventory.getStockLevel() - purchaseProduct.getQuantity();
            if (updatedStock < 0) {
                throw new RuntimeException("Error: Stock insuficiente para el producto '" + product.getName() 
                        + "'. Stock disponible: " + inventory.getStockLevel());
            }
            
            inventory.setStockLevel(updatedStock);
            // Recuerda guardar el objeto Inventory modificado de nuevo en el repositorio
            inventoryRepository.save(inventory);

            // Crea OrderItem para cada producto y asócialo con los OrderDetails
            OrderItem orderItem = new OrderItem();
            orderItem.setOrderDetails(orderDetails);
            orderItem.setProduct(product);
            orderItem.setQuantity(purchaseProduct.getQuantity());
            orderItem.setPrice(purchaseProduct.getPrice()); // Pasa el precio asignado al momento de la compra

            // Consejo: Usa orderItemRepository.save() para guardar cada artículo de pedido
            orderItemRepository.save(orderItem);
        }
    }
}
