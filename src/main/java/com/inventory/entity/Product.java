package com.inventory.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "products")
public class Product {    
    @Id    
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Updated strategy [cite: 193]
    private Long id; // Changed to Long [cite: 193]

    private String name;    
    private Double price; // Changed to Double [cite: 194]   
    private Integer quantity; // Changed to Integer [cite: 194]   
    private String description;

    public Product() {}        

    public Product(String name, Double price, Integer quantity, String description) {        
        this.name = name;
        this.price = price;        
        this.quantity = quantity;        
        this.description = description;    
    }        

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }        
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }        
    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }        
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }        
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }        

    @Override    
    public String toString() {        
        return "Product [id=" + id + ", name=" + name + ", price=" + price +                
               ", quantity=" + quantity + ", description=" + description + "]";
    }
}