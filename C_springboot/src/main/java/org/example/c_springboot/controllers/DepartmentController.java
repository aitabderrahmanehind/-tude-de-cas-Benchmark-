package org.example.c_springboot.controllers;

import jakarta.validation.Valid;
import org.example.c_springboot.entities.Department;
import org.example.c_springboot.entities.Product;
import org.example.c_springboot.repositories.DepartmentRepository;
import org.example.c_springboot.repositories.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

/**
 * Contrôleur REST pour la gestion des départements (Spring Boot).
 */
@RestController
@RequestMapping("/departments")
public class DepartmentController {

    private static final Logger logger = LoggerFactory.getLogger(DepartmentController.class);

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private ProductRepository productRepository;

    @GetMapping
    public ResponseEntity<List<Department>> getAllDepartments() {
        logger.info("📦 [SpringBoot] Fetching all departments");
        List<Department> departments = departmentRepository.findAll();
        return ResponseEntity.ok(departments);
    }

    @GetMapping("/{id}/products")
    public ResponseEntity<Page<Product>> getProductsForDepartment(
            @PathVariable Long id,
            @PageableDefault(page = 0, size = 20) Pageable pageable,
            @RequestParam(required = false) String mode) {

        if (!departmentRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        logger.info("🔍 [SpringBoot] Filtering products for department ID: {} (Mode: {})", id, mode);
        Page<Product> products;
        if ("join-filter".equalsIgnoreCase(mode) || "join-fetch".equalsIgnoreCase(mode)) {
            products = productRepository.findByDepartmentIdWithDepartmentJoinFetch(id, pageable);
        } else {
            products = productRepository.findByDepartment_Id(id, pageable);
        }

        return ResponseEntity.ok(products);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Department> getDepartmentById(@PathVariable Long id) {
        return departmentRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Department> createDepartment(@Valid @RequestBody Department department) {
        department.setId(null);
        Department savedDepartment = departmentRepository.save(department);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedDepartment);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Department> updateDepartment(@PathVariable Long id,
            @Valid @RequestBody Department departmentDetails) {
        Optional<Department> optionalDepartment = departmentRepository.findById(id);

        if (optionalDepartment.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Department existingDepartment = optionalDepartment.get();
        existingDepartment.setDisplayName(departmentDetails.getDisplayName());
        existingDepartment.setIdentifier(departmentDetails.getIdentifier());

        Department updatedDepartment = departmentRepository.save(existingDepartment);
        return ResponseEntity.ok(updatedDepartment);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDepartment(@PathVariable Long id) {
        if (!departmentRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        departmentRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}