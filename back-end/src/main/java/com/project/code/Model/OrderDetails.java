package com.project.code.Model;
import java.time.LocalDateTime;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.JsonBackReference;
import java.util.ArrayList;
import java.util.List;

@Entity
public class OrderDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name="customer_id")
    @JsonBackReference
    private Customer customer;

    //Se añade la relación a la tienda que procesa la orden
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id")
    private Store store;

    private Double totalPrice;
    private LocalDateTime dateTime;

    @OneToMany(mappedBy = "order", fetch = FetchType.EAGER)
    @JsonManagedReference("order-item")
    private List <OrderItem> orderItems = new ArrayList<>();

public OrderDetails() {
    }

    public OrderDetails(Customer customer, Store store, Double totalPrice, LocalDateTime dateTime) {
        this.customer = customer;
        this.store = store;
        this.totalPrice = totalPrice;
        this.dateTime = dateTime;
    }

    // --- GETTERS Y SETTERS ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }

    public Store getStore() { return store; }
    public void setStore(Store store) { this.store = store; }

    public Double getTotalPrice() { return totalPrice; }
    public void setTotalPrice(Double totalPrice) { this.totalPrice = totalPrice; }

    public LocalDateTime getDateTime() { return dateTime; }
    public void setDateTime(LocalDateTime dateTime) { this.dateTime = dateTime; }

    public List<OrderItem> getOrderItems() { return orderItems; }
    public void setOrderItems(List<OrderItem> orderItems) { this.orderItems = orderItems; }

   /**
    * 
    // --- MÉTODOS HELPER ---
    public void addOrderItem(OrderItem item) {
        orderItems.add(item);
        item.setOrderDetails(this); // Asegúrate de que OrderItem tenga este atributo
    }

    public void removeOrderItem(OrderItem item) {
        orderItems.remove(item);
        item.setOrderDetails(null);
    }  
    */  
}
