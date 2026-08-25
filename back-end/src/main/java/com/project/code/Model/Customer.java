package com.project.code.Model;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import java.util.ArrayList;
import java.util.List;


@Entity
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message="Nombre no puede estar vacío")
    private String name;
    
    @Email
    @NotNull(message="Email no puede estar vacío")
    private String email;

    @NotNull(message="Telefono no puede estar vacío")
    private String phone;

    @OneToMany(mappedBy="OrderDetails", fetch = FetchType.EAGER,cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<OrderDetails>orders= new ArrayList<>();

//Getter and Setters
    public Long getId(){
        return id;
    }
    public void setId(Long id){
        this.id = id;
    }

    public String getName(){
        return name;
    }
    public void setName(String name){
        this.name = name;
    }

    public String getEmail(){
        return email;
    }
    public void setEmail(String email){
        this.email = email;
    }

    public String getPhone(){
        return phone;
    }
    public String setPhone(String phone){
        this.phone = phone;
    }

    public List <OrderDetail> getOrders(){
        return orders;
    }

    public void setOrders(List<OrderDetails>orders){
        this.orders = orders;
    }


}

