package com.cts.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.cts.entity.Product;

@Repository
public class ProductRepository {

    private List<Product> products = new ArrayList<>();

    public ProductRepository() {
        loadProducts();
    }

    public void loadProducts() {
        products.clear();
        products.add(new Product(1, "Laptop", 75000.0));
        products.add(new Product(2, "Smartphone", 35000.0));
        products.add(new Product(3, "Chips", 50.0));
    }

    public List<Product> getAllProducts() {
        return new ArrayList<>(products);
    }

    public Optional<Product> getProductById(int id) {
        return products.stream()
                .filter(product -> product.getId() == id)
                .findFirst();
    }

    public Product createProduct(Product product) {
        products.add(product);
        return product;
    }
}