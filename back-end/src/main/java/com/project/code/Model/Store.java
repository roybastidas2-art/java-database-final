package com.project.code.Model;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import java.util.ArrayList;
import java.util.List;


@Entity
public class Store {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El campo no puede estar vacío")
    private String name;

    @NotBlank(message = "El campo no puede estar vacío")
    private String address;

    @OneToMany(mappedBy = "store", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference("inventory-store")
    private List<Inventory> inventories = new ArrayList<>();

        // --- CONSTRUCTORES ---
        public Store() {
        }
    
        public Store(String name, String address) {
            this.name = name;
            this.address = address;
        }
    
        // --- GETTERS Y SETTERS ---
        public Long getId() { 
            return id; 
        }
        
        public void setId(Long id) { 
            this.id = id; 
        }
    
        public String getName() { 
            return name; 
        }
        
        public void setName(String name) { 
            this.name = name; 
        }
    
        public String getAddress() { 
            return address; 
        }
        
        public void setAddress(String address) { 
            this.address = address; 
        }
    
        public List<Inventory> getInventories() { 
            return inventories; 
        }
        
        public void setInventories(List<Inventory> inventories) { 
            this.inventories = inventories; 
        }
    

}

