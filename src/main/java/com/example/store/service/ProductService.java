package com.example.store.service;

import com.example.store.model.Product;
import com.example.store.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    // MISTAKE #6: Field injection with @Autowired instead of constructor injection.
    // Constructor injection is preferred: it makes dependencies explicit, supports
    // immutability (final fields), and makes unit testing easier (no Spring context needed).
    @Autowired
    private ProductRepository productRepository;

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Product getProductById(Long id) {
        // MISTAKE #7: Calling Optional.get() without checking isPresent() first.
        // If no product exists with the given id, this throws NoSuchElementException
        // with no meaningful HTTP error response. Should use orElseThrow() with a
        // custom exception and a proper @ControllerAdvice handler.
        return productRepository.findById(id).get();
    }

    public List<Product> getProductsByCategory(String category) {
        return productRepository.findByCategory(category);
    }

    public List<Product> getAvailableProducts() {
        return productRepository.findByStockGreaterThan(0);
    }

    public Product createProduct(Product product) {
        return productRepository.save(product);
    }

    // MISTAKE #8: Missing @Transactional on a write operation.
    // If productRepository.save() succeeds but a subsequent operation fails,
    // the data will be partially updated with no rollback. For simple single-save
    // methods Spring Data provides implicit transactions, but any multi-step
    // write operation requires an explicit @Transactional annotation.
    public Product updateProduct(Long id, Product updatedProduct) {
        Product existing = productRepository.findById(id).get();
        existing.setName(updatedProduct.getName());
        existing.setDescription(updatedProduct.getDescription());
        existing.setPrice(updatedProduct.getPrice());
        existing.setStock(updatedProduct.getStock());
        existing.setCategory(updatedProduct.getCategory());
        return productRepository.save(existing);
    }

    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }

    // MISTAKE #8 (demonstrated): Two repository calls without @Transactional.
    // If the save() succeeds but a hypothetical second operation fails, stock
    // is decremented without any rollback guarantee.
    public Product decrementStock(Long id, int quantity) {
        Product product = productRepository.findById(id).get();
        product.setStock(product.getStock() - quantity);
        return productRepository.save(product);
    }
}
