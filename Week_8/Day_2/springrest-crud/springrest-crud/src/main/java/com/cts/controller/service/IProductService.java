package com.cts.controller.service;

import java.util.List;
import java.util.Optional;

import com.cts.entity.Product;

public interface IProductService {
    List<Product> getAllProducts();
    Optional<Product> getProductById(int id);
    Product createProduct(Product product);
}
