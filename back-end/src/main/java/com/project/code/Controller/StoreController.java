package com.project.code.Controller;


import com.project.code.Model.Store;
import com.project.code.Repo.StoreRepository;
import com.project.code.Service.OrderService;
import com.project.code.DTO.PlaceOrderRequestDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

// Configurar la Clase Controladora
@RestController
@RequestMapping("/store")
public class StoreController {

    // --- Dependencias Autowire con acceso privado ---
    @Autowired
    private StoreRepository storeRepository;

    @Autowired
    private OrderService orderService;

    /**
     * POST /store - Agrega una nueva tienda en el sistema.
     */
    @PostMapping
    public Map<String, String> addStore(@RequestBody Store store) {
        Map<String, String> response = new HashMap<>();
        try {
            // Guarda la tienda en la base de datos para generar su ID autoincremental
            Store savedStore = storeRepository.save(store);
            
            // Clave de Retorno: Indica éxito e incluye el ID de la tienda
            response.put("message", "La tienda fue creada con éxito. ID: " + savedStore.getId());
        } catch (Exception e) {
            response.put("message", "Error al intentar crear la tienda: " + e.getMessage());
        }
        return response;
    }

    /**
     * GET /store/validate/{storeId} - Verifica si existe una tienda con el storeId dado.
     */
    @GetMapping("validate/{storeId}")
    public boolean validateStore(@PathVariable("storeId") Long storeId) {
        // Sugerencia: Usa findById(storeId) del StoreRepository
        Store store = storeRepository.findById(storeId);
        
        // Devuelve un valor booleano: true si la tienda existe; de lo contrario, false
        return store != null;
    }

    /**
     * POST /store/placeOrder - Procesa la realización de un pedido.
     */
    @PostMapping("/placeOrder")
    public Map<String, String> placeOrder(@RequestBody PlaceOrderRequestDTO placeOrderRequest) {
        Map<String, String> response = new HashMap<>();
        try {
            // Llama a la lógica de negocio implementada en OrderService
            orderService.saveOrder(placeOrderRequest);
            
            // Clave de Retorno en caso de éxito
            response.put("message", "Pedido realizado con éxito");
        } catch (Exception e) {
            // Clave de Error: Si ocurre un fallo en el procesamiento del pedido
            response.put("Error", e.getMessage());
        }
        return response;
    }
}
