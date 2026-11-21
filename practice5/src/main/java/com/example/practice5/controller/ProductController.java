package com.example.practice5.controller;

import com.example.practice5.service.ProductService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public List<String> getProducts() {
        return productService.getProducts();
    }

    @PostMapping
    public void addProduct(@RequestBody String product) {
        productService.addProduct(product);
    }
}