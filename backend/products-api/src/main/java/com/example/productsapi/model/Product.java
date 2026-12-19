package com.example.productsapi.model;

import jakarta.validation.constraints.NotBlank;

public class Product {

    private Long id;

    @NotBlank
    private String name;

    public Product() {}

    public Product(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
