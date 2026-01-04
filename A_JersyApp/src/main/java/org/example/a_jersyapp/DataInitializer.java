package org.example.a_jersyapp;

import jakarta.transaction.Transactional;
import org.example.a_jersyapp.entities.Department;
import org.example.a_jersyapp.entities.Product;
import org.example.a_jersyapp.repositories.DepartmentRepository;
import org.example.a_jersyapp.repositories.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Initialiseur de données pour le benchmark Jersey.
 * Génère un grand volume de produits et départements.
 */
@Component
@Profile("init-data")
public class DataInitializer implements CommandLineRunner {

    private static final Logger logger = org.slf4j.LoggerFactory.getLogger(DataInitializer.class);

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private ProductRepository productRepository;

    private static final int NB_DEPARTMENTS = 2000;
    private static final int NB_PRODUCTS = 100000;
    private static final int BATCH_SIZE = 500;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        if (departmentRepository.count() > 0) {
            logger.info("⚡ [DataInitializer] BDD déjà peuplée. Annulation.");
            return;
        }

        logger.info("⚡ [DataInitializer] Démarrage de la génération (Mode: Jersey)...");

        List<Department> deptsToSave = new ArrayList<>();
        for (int i = 1; i <= NB_DEPARTMENTS; i++) {
            Department dept = new Department();
            dept.setDisplayName("Département " + i);
            dept.setIdentifier(String.format("DEPT-%04d", i));
            deptsToSave.add(dept);
        }
        List<Department> savedDepts = departmentRepository.saveAll(deptsToSave);

        List<Product> productsBatch = new ArrayList<>(BATCH_SIZE);
        Random random = new Random();

        for (int i = 1; i <= NB_PRODUCTS; i++) {
            Product product = new Product();
            product.setLabel("Produit " + i);
            product.setSku(String.format("SKU-%06d", i));

            double price = ThreadLocalRandom.current().nextDouble(5.0, 1500.0);
            product.setUnitPrice(BigDecimal.valueOf(price).setScale(2, RoundingMode.HALF_UP));
            product.setAvailQuantity(ThreadLocalRandom.current().nextInt(0, 501));

            product.setDepartment(savedDepts.get(random.nextInt(savedDepts.size())));
            productsBatch.add(product);

            if (i % BATCH_SIZE == 0 || i == NB_PRODUCTS) {
                productRepository.saveAll(productsBatch);
                productsBatch.clear();
                if (i % (BATCH_SIZE * 10) == 0) {
                    logger.info("📦 [DataInitializer] {} produits insérés...", i);
                }
            }
        }
        logger.info("⚡ [DataInitializer] Données générées avec succès !");
    }
}