package com.example.store.controller;

import com.example.store.dto.ProductRequestDTO;
import com.example.store.dto.ProductResponseDTO;
import com.example.store.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// FIX #5: Controller now works exclusively with DTOs (ProductRequestDTO / ProductResponseDTO).
// The JPA entity (Product) never crosses the HTTP boundary.
// MISTAKE #5 was: methods returned Product entities directly.

@RestController
@RequestMapping("/api/products")
public class ProductController {

    // FIX #6: Constructor injection — field is final, no @Autowired annotation needed.
    // Spring detects the single constructor automatically.
    // MISTAKE #6 was:
    //   @Autowired
    //   private ProductService productService;
    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public List<ProductResponseDTO> getAllProducts() {
        return productService.getAllProducts();
    }

    // FIX #9: No try/catch here. If the service throws ResponseStatusException (e.g., 404),
    // GlobalExceptionHandler intercepts it and returns the correct HTTP response.
    // MISTAKE #9 was:
    //   try { ... } catch (Exception e) { return ResponseEntity.notFound().build(); }
    // That silenced all errors, mapped every exception to 404, and hid real bugs.
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponseDTO> getProductById(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getProductById(id));
    }

    @GetMapping("/category/{category}")
    public List<ProductResponseDTO> getProductsByCategory(@PathVariable String category) {
        return productService.getProductsByCategory(category);
    }

    @GetMapping("/available")
    public List<ProductResponseDTO> getAvailableProducts() {
        return productService.getAvailableProducts();
    }

    // FIX #1: @Valid activates the constraint annotations declared in ProductRequestDTO.
    // If any field is invalid, Spring returns 400 with field-level errors via
    // GlobalExceptionHandler before the service method is ever called.
    // MISTAKE #1 was: @RequestBody Product product — no @Valid, no constraints on Product,
    // so any payload was accepted without checks.
    @PostMapping
    public ProductResponseDTO createProduct(@Valid @RequestBody ProductRequestDTO dto) {
        return productService.createProduct(dto);
    }

    // FIX #1 (continued): @Valid on the update request body as well.
    // MISTAKE #1 was: @RequestBody Product product with no validation.
    @PutMapping("/{id}")
    public ProductResponseDTO updateProduct(@PathVariable Long id,
                                            @Valid @RequestBody ProductRequestDTO dto) {
        return productService.updateProduct(id, dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }
}
