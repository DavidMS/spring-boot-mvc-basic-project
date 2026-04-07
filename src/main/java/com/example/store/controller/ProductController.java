package com.example.store.controller;

import com.example.store.model.Product;
import com.example.store.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// MISTAKE #5: The controller returns JPA entities directly instead of DTOs.
// This exposes the internal database structure, makes API and DB schema tightly
// coupled, and can leak sensitive or irrelevant fields to API consumers.
// The correct approach is to use separate DTO (Data Transfer Object) classes.

@RestController
@RequestMapping("/api/products")
public class ProductController {

    // MISTAKE #6 (continued): Field injection instead of constructor injection.
    @Autowired
    private ProductService productService;

    @GetMapping
    public List<Product> getAllProducts() {
        return productService.getAllProducts();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        // MISTAKE #9: No exception handling. When ProductService throws
        // NoSuchElementException (due to MISTAKE #7), this method propagates
        // a 500 Internal Server Error instead of a clean 404 Not Found.
        // A @ControllerAdvice with proper exception mapping should be added.
        try {
            Product product = productService.getProductById(id);
            return ResponseEntity.ok(product);
        } catch (Exception e) {
            // MISTAKE #9 (continued): Catching generic Exception hides all
            // error details. Specific exceptions should be caught and mapped
            // to meaningful HTTP status codes.
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/category/{category}")
    public List<Product> getProductsByCategory(@PathVariable String category) {
        return productService.getProductsByCategory(category);
    }

    @GetMapping("/available")
    public List<Product> getAvailableProducts() {
        return productService.getAvailableProducts();
    }

    // MISTAKE #1 (continued): No @Valid annotation on @RequestBody.
    // Without it, constraint annotations on Product fields (if they existed)
    // would be ignored entirely. Any payload, including nulls and negatives,
    // is accepted and passed to the service.
    @PostMapping
    public Product createProduct(@RequestBody Product product) {
        return productService.createProduct(product);
    }

    @PutMapping("/{id}")
    public Product updateProduct(@PathVariable Long id, @RequestBody Product product) {
        return productService.updateProduct(id, product);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }
}
