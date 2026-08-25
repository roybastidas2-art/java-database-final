package com.project.code.Controller;

import com.project.code.Model.Customer;
import com.project.code.Model.Review;
import com.project.code.Repo.CustomerRepository;
import com.project.code.Repo.ReviewRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Configurar la Clase Controladora
@RestController
@RequestMapping("/reviews")
public class ReviewController {

    // --- Dependencias Autowire con acceso privado ---
    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private CustomerRepository customerRepository;

    /**
     * GET /reviews/{storeId}/{productId} - Recupera las reseñas de un producto y tienda,
     * transformando los datos para incluir únicamente el comentario, la calificación 
     * y el nombre del cliente asociado.
     */
    @GetMapping("/{storeId}/{productId}")
    public Map<String, Object> getReviews(
            @PathVariable("storeId") Long storeId,
            @PathVariable("productId") Long productId) {

        Map<String, Object> response = new HashMap<>();
        List<Map<String, Object>> customReviewsList = new ArrayList<>();

        // 1. Recupera todas las reseñas de la base de datos de un producto específico de una tienda
        List<Review> rawReviews = reviewRepository.findByStoreIdAndProductId(storeId, productId);

        // 2. Itera para filtrar los datos y enriquecer la respuesta con el nombre del cliente
        for (Review review : rawReviews) {
            Map<String, Object> filteredReview = new HashMap<>();
            
            // Conserva únicamente comment y rating
            filteredReview.put("comment", review.getComment());
            filteredReview.put("rating", review.getRating());

            // Agrega el name del cliente usando el campo customerId de la reseña
            String customerName = "Desconocido"; // Valor por defecto si no se encuentra
            if (review.getCustomerId() != null) {
                // Sugerencia: Usa el método findById(review.getCustomerId()) del CustomerRepository
                Customer customer = customerRepository.findById(review.getCustomerId());
                if (customer != null) {
                    customerName = customer.getName();
                }
            }
            
            // Clave de Nombre del Cliente solicitada
            filteredReview.put("customerName", customerName);

            // Añade el objeto transformado a nuestra lista final
            customReviewsList.add(filteredReview);
        }

        // 3. Clave de Retorno: La respuesta incluye una clave llamada reviews
        response.put("reviews", customReviewsList);
        return response;
    }
}