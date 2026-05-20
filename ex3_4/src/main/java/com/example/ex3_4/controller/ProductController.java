package com.example.ex3_4.controller;

import com.example.ex3_4.entity.Product;
import com.example.ex3_4.repository.ProductRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/products")
public class ProductController {
    private final ProductRepository productRepository;

    public ProductController(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {
        return ResponseEntity.ok(productRepository.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getProductById(@PathVariable Long id) {
        Product product = productRepository.findById(id).orElse(null);

        if (product == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Không tìm thấy product với id = " + id);
        }
        return ResponseEntity.ok(product);
    }

    @PostMapping
    public ResponseEntity<Product> createProduct(@Valid @RequestBody Product product) {
        product.setId(null);
        Product savedProduct = productRepository.save(product);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedProduct);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateFullProduct(@PathVariable Long id, @Valid @RequestBody Product product) {

        if (!productRepository.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Không tìm thấy product với id = " + id);
        }
        product.setId(id);
        Product updatedProduct = productRepository.save(product);
        return ResponseEntity.ok(updatedProduct);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<?> updatePartialProduct(@PathVariable Long id, @RequestBody Map<String, Object> updates) {
        Product product = productRepository.findById(id).orElse(null);

        if (product == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Không tìm thấy product với id = " + id);
        }

        if (updates.containsKey("name")) {
            String name = updates.get("name").toString();

            if (name.isBlank()) {
                return ResponseEntity.badRequest().body("Tên sản phẩm không được để trống");
            }
            product.setName(name);
        }

        if (updates.containsKey("price")) {
            Object priceValue = updates.get("price");

            if (!(priceValue instanceof Number)) {
                return ResponseEntity.badRequest().body("Price phải là số");
            }
            double price = ((Number) priceValue).doubleValue();
            if (price <= 0) {
                return ResponseEntity.badRequest().body("Giá sản phẩm phải lớn hơn 0");
            }
            product.setPrice(price);
        }
        Product updatedProduct = productRepository.save(product);
        return ResponseEntity.ok(updatedProduct);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable Long id) {
        if (!productRepository.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Không tìm thấy product với id = " + id);
        }
        productRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}