package com.project.code.Model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonBackReference;


@Entity
public class Inventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id")
    @JsonBackReference("inventory-product")
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id")
    @JsonBackReference("inventory-Store")
    private Store store;

    private Integer stockLevel;

    public Inventory(){
        
    }

    public Inventory(Product product, Store store, Integer stockLevel){
        this.product = product;
        this.store = store;
        this.stockLevel = stockLevel;
    }
    
    public Long getId(){ return id; }
    public void setId(Long id){ this.id = id;}

    public Product getProduct(){ return product; }
    public void setProduct(Product product){
        this.product = product;
    }

    public Store getStore(){ return store; }
    public void setStore(Store store){
        this.store= store;
    }

    public Integer getStockLevel(){return stockLevel;}
    public void setStockLevel(Integer stockLevel){
        this.stockLevel = stockLevel;
    }


}

