package com.example.store.service;

import com.example.store.dto.ProductRequestDTO;
import com.example.store.dto.ProductResponseDTO;
import com.example.store.model.Product;
import com.example.store.repository.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProductService {

    // FIX #6: Constructor injection — the dependency is explicit, the field is final
    // (immutable after construction), and unit tests can instantiate this class without
    // a Spring context by simply calling new ProductService(mockRepo).
    // MISTAKE #6 was:
    //   @Autowired
    //   private ProductRepository productRepository;
    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // FIX #5: Returns a DTO instead of the JPA entity.
    // The API contract is now independent of the database schema.
    // MISTAKE #5 was: public List<Product> getAllProducts() { return productRepository.findAll(); }
    public List<ProductResponseDTO> getAllProducts() {
        return productRepository.findAll().stream()
                .map(this::mapToDTO)
                .toList();
    }

    // FIX #5 (continued): Returns DTO.
    // FIX #7: orElseThrow() with a specific exception and HTTP status instead of .get().
    // ResponseStatusException is picked up by GlobalExceptionHandler and returned as a
    // structured 404 JSON response.
    // MISTAKE #7 was: return productRepository.findById(id).get();
    public ProductResponseDTO getProductById(Long id) {
        return productRepository.findById(id)
                .map(this::mapToDTO)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Product not found with id: " + id));
    }

    // Internal method used by OrderService to access the entity directly.
    // Keeping this package-visible avoids exposing raw entities to the controller layer.
    public Product getProductEntityById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Product not found with id: " + id));
    }

    public List<ProductResponseDTO> getProductsByCategory(String category) {
        return productRepository.findByCategory(category).stream()
                .map(this::mapToDTO)
                .toList();
    }

    public List<ProductResponseDTO> getAvailableProducts() {
        return productRepository.findByStockGreaterThan(0).stream()
                .map(this::mapToDTO)
                .toList();
    }

    // FIX #5 (continued): Accepts a DTO instead of the entity.
    // FIX #1 (continued): Validation was enforced by @Valid in the controller before
    // this method is called, so the DTO fields are guaranteed to be valid here.
    // MISTAKE #1 was: public Product createProduct(Product product) — no validation, entity exposed.
    public ProductResponseDTO createProduct(ProductRequestDTO dto) {
        Product product = new Product();
        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setStock(dto.getStock());
        product.setCategory(dto.getCategory());
        return mapToDTO(productRepository.save(product));
    }

    // FIX #8: @Transactional wraps the read + modify + write in a single atomic unit.
    // If anything fails after findById(), the transaction rolls back automatically,
    // preventing partial updates from being committed.
    // Because the entity is managed within the transaction, the explicit save() call
    // is not strictly necessary — Hibernate flushes the dirty entity on commit.
    // MISTAKE #8 was: method lacked @Transactional, so the findById and save were
    // separate, independent operations with no rollback guarantee.
    @Transactional
    public ProductResponseDTO updateProduct(Long id, ProductRequestDTO dto) {
        // FIX #7 (continued): orElseThrow instead of .get().
        // MISTAKE #7 was: Product existing = productRepository.findById(id).get();
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Product not found with id: " + id));
        existing.setName(dto.getName());
        existing.setDescription(dto.getDescription());
        existing.setPrice(dto.getPrice());
        existing.setStock(dto.getStock());
        existing.setCategory(dto.getCategory());
        return mapToDTO(existing);
    }

    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }

    // FIX #8 (continued): @Transactional makes the read-modify-write atomic.
    // FIX #7 (continued): orElseThrow gives a clean 404 if the product is missing.
    // MISTAKE #8 was: no @Transactional — two separate database operations with no rollback.
    // MISTAKE #7 was: productRepository.findById(id).get() — crashes with 500 on missing id.
    @Transactional
    public ProductResponseDTO decrementStock(Long id, int quantity) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Product not found with id: " + id));
        product.setStock(product.getStock() - quantity);
        return mapToDTO(product);
    }

    // FIX #5: Centralized entity-to-DTO mapping keeps all conversion logic in one place.
    private ProductResponseDTO mapToDTO(Product product) {
        return new ProductResponseDTO(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getStock(),
                product.getCategory()
        );
    }
}
