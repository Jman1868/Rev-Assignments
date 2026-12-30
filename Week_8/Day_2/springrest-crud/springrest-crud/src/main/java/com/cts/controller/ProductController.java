package com.cts.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.cts.entity.Product;
import com.cts.controller.service.IProductService;
import com.cts.exception.ResourcesNotFoundException;
import org.springframework.web.bind.annotation.RequestMapping;


@RestController
@RequestMapping("/api")
public class ProductController {

    private final IProductService productService;

    @Autowired
    public ProductController(IProductService productService) {
        this.productService = productService;
    }

    // GET requests to '/api/hello' will be handled
    @GetMapping("hello")
    public String printHello() {
        return "Hello, Spring!";
    }

    @GetMapping("products")
    public List<Product> printProducts() {
        return productService.getAllProducts();
    }

    @PostMapping("/products")
    public Product addProduct(@RequestBody Product product) {
        return productService.createProduct(product);
    }

    @GetMapping("products/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable int id)
            throws ResourcesNotFoundException {
        Optional<Product> product = productService.getProductById(id);
        return ResponseEntity.ok(product.orElseThrow(
                () -> new ResourcesNotFoundException("Product not found with id: " + id)));
    }

}