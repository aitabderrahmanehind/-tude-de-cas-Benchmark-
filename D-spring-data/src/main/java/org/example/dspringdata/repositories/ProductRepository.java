package org.example.dspringdata.repositories;

import org.example.dspringdata.entities.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

/**
 * Répertoire Spring Data REST pour la gestion des produits.
 */
@RepositoryRestResource(path = "products", collectionResourceRel = "products")
public interface ProductRepository extends JpaRepository<Product, Long> {

    @Query("SELECT p FROM Product p LEFT JOIN FETCH p.department WHERE p.department.id = :deptId")
    Page<Product> findByDepartmentIdWithDepartmentJoinFetch(@Param("deptId") Long departmentId, Pageable pageable);

    @Query(value = "SELECT p FROM Product p LEFT JOIN FETCH p.department", countQuery = "SELECT count(p) FROM Product p")
    Page<Product> findAllWithDepartmentJoinFetch(Pageable pageable);

    Page<Product> findByDepartment_Id(Long departmentId, Pageable pageable);
}
