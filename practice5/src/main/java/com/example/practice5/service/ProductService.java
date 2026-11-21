package com.example.practice5.service;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.ArrayList;

@Service
public class ProductService {

    private final List<String> products = new ArrayList<>(
            List.of("Laptop", "Phone", "Tablet")
    );

    @Cacheable("products")
    public List<String> getProducts() {
        System.out.println("Fetching products from service...");
        return new ArrayList<>(products);
    }

    @CacheEvict(value = "products", allEntries = true)
    public void addProduct(String product) {
        products.add(product);
    }
}