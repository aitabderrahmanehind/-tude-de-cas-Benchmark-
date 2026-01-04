package org.example.c_springboot.controllers;

import jakarta.validation.Valid;
import org.example.c_springboot.entities.Product;
import org.example.c_springboot.repositories.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

/**
 * Contrôleur REST pour la gestion des produits (Spring Boot).
 */
@RestController
@RequestMapping("/products")
public class ProductController {

    private static final Logger logger = LoggerFactory.getLogger(ProductController.class);

    @Autowired
    private ProductRepository productRepository;

    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        return productRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<Page<Product>> getProducts(
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) String mode,
            Pageable pageable) {

        logger.info("🚀 [SpringBoot] GET /products - mode: {}, dept: {}", mode, departmentId);
        Page<Product> productPage;
        if (departmentId != null) {
            if ("join-filter".equalsIgnoreCase(mode) || "join-fetch".equalsIgnoreCase(mode)) {
                productPage = productRepository.findByDepartmentIdWithDepartmentJoinFetch(departmentId, pageable);
            } else {
                productPage = productRepository.findByDepartment_Id(departmentId, pageable);
            }
        } else {
            productPage = productRepository.findAll(pageable);
        }
        return ResponseEntity.ok(productPage);
    }

    @PostMapping
    public ResponseEntity<Product> createProduct(@Valid @RequestBody Product product) {
        Product savedProduct = productRepository.save(product);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedProduct);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable Long id, @Valid @RequestBody Product productDetails) {
        Optional<Product> optionalProduct = productRepository.findById(id);

        if (optionalProduct.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Product existingProduct = optionalProduct.get();
        existingProduct.setLabel(productDetails.getLabel());
        existingProduct.setSku(productDetails.getSku());
        existingProduct.setUnitPrice(productDetails.getUnitPrice());
        existingProduct.setDepartment(productDetails.getDepartment());

        Product updatedProduct = productRepository.save(existingProduct);
        return ResponseEntity.ok(updatedProduct);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        if (!productRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        productRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}